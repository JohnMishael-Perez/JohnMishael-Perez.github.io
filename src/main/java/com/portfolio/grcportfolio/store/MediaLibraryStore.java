package com.portfolio.grcportfolio.store;

import com.portfolio.grcportfolio.model.site.MediaIndex;
import com.portfolio.grcportfolio.model.site.MediaItem;
import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

/**
 * Storage for uploaded Media Library images (data/site-assets/) and their
 * metadata index (media.json). File names are generated server-side and
 * re-validated on every access to prevent path traversal.
 */
@Component
public class MediaLibraryStore {

    private static final String INDEX_FILE = "media.json";
    private static final Pattern SAFE_FILE_NAME =
            Pattern.compile("^img-[a-z0-9-]{4,80}\\.(jpg|png|webp)$");

    private final Path mediaDir;
    private final Path indexFile;
    private final ObjectMapper objectMapper;
    private final Object lock = new Object();

    public MediaLibraryStore(@Value("${app.media.dir:./data/site-assets}") String mediaDir) {
        this.mediaDir = Path.of(mediaDir).toAbsolutePath().normalize();
        this.indexFile = this.mediaDir.resolve(INDEX_FILE);
        this.objectMapper = JsonMapper.builder().build();
    }

    @PostConstruct
    public void init() {
        synchronized (lock) {
            try {
                Files.createDirectories(mediaDir);
                if (!Files.exists(indexFile)) {
                    writeIndex(new MediaIndex());
                }
            } catch (IOException e) {
                throw new IllegalStateException("Cannot initialize media directory " + mediaDir, e);
            }
        }
    }

    public Path getMediaDir() {
        return mediaDir;
    }

    public List<MediaItem> list() {
        synchronized (lock) {
            List<MediaItem> items = new ArrayList<>(readIndex().getItems());
            items.sort(Comparator.comparing((MediaItem m) ->
                    m.getUploadedAt() == null ? "" : m.getUploadedAt()).reversed());
            return items;
        }
    }

    public Optional<MediaItem> findById(String id) {
        if (id == null || id.isBlank()) return Optional.empty();
        synchronized (lock) {
            return readIndex().getItems().stream()
                    .filter(m -> id.equals(m.getId()))
                    .findFirst();
        }
    }

    public byte[] readBytes(String fileName) {
        try {
            return Files.readAllBytes(safeResolve(fileName));
        } catch (IOException e) {
            throw new IllegalStateException("Could not read media file " + fileName, e);
        }
    }

    public MediaItem add(MediaItem item, byte[] bytes) {
        synchronized (lock) {
            Path target = safeResolve(item.getFileName());
            MediaIndex index = readIndex();
            boolean duplicateId = index.getItems().stream().anyMatch(m -> m.getId().equals(item.getId()));
            if (duplicateId) {
                throw new IllegalStateException("Duplicate media id");
            }
            try {
                Files.createDirectories(mediaDir);
                Path tmp = Files.createTempFile(mediaDir, "media-", ".tmp");
                Files.write(tmp, bytes);
                try {
                    Files.move(tmp, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
                } catch (AtomicMoveNotSupportedException e) {
                    Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING);
                }
            } catch (IOException e) {
                throw new IllegalStateException("Could not store media file " + item.getFileName(), e);
            }
            index.getItems().add(item);
            try {
                writeIndex(index);
            } catch (IOException e) {
                throw new IllegalStateException("Could not update media index", e);
            }
            return item;
        }
    }

    public Optional<MediaItem> updateAlt(String id, String alt) {
        synchronized (lock) {
            MediaIndex index = readIndex();
            for (MediaItem item : index.getItems()) {
                if (id != null && id.equals(item.getId())) {
                    item.setAlt(alt == null ? "" : alt.trim());
                    try {
                        writeIndex(index);
                    } catch (IOException e) {
                        throw new IllegalStateException("Could not update media index", e);
                    }
                    return Optional.of(item);
                }
            }
            return Optional.empty();
        }
    }

    public boolean delete(String id) {
        synchronized (lock) {
            MediaIndex index = readIndex();
            Optional<MediaItem> found = index.getItems().stream()
                    .filter(m -> id != null && id.equals(m.getId()))
                    .findFirst();
            if (found.isEmpty()) return false;
            MediaItem item = found.get();
            try {
                Files.deleteIfExists(safeResolve(item.getFileName()));
            } catch (IOException e) {
                throw new IllegalStateException("Could not delete media file " + item.getFileName(), e);
            }
            index.getItems().removeIf(m -> id.equals(m.getId()));
            try {
                writeIndex(index);
            } catch (IOException e) {
                throw new IllegalStateException("Could not update media index", e);
            }
            return true;
        }
    }

    private Path safeResolve(String fileName) {
        if (fileName == null || !SAFE_FILE_NAME.matcher(fileName).matches()) {
            throw new IllegalArgumentException("Invalid media file name");
        }
        Path resolved = mediaDir.resolve(fileName).normalize();
        if (!resolved.startsWith(mediaDir)) {
            throw new IllegalArgumentException("Invalid media file path");
        }
        return resolved;
    }

    private MediaIndex readIndex() {
        try {
            if (!Files.exists(indexFile)) return new MediaIndex();
            return objectMapper.readValue(Files.readString(indexFile), MediaIndex.class);
        } catch (Exception e) {
            throw new IllegalStateException("Could not read media index", e);
        }
    }

    private void writeIndex(MediaIndex index) throws IOException {
        Files.createDirectories(mediaDir);
        String json = objectMapper.writeValueAsString(index);
        Path tmp = Files.createTempFile(mediaDir, "media-index-", ".tmp");
        Files.writeString(tmp, json);
        try {
            Files.move(tmp, indexFile, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(tmp, indexFile, StandardCopyOption.REPLACE_EXISTING);
        }
    }
}
