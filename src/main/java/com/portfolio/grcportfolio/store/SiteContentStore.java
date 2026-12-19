package com.portfolio.grcportfolio.store;

import com.portfolio.grcportfolio.model.site.RevisionInfo;
import com.portfolio.grcportfolio.model.site.SiteContent;
import com.portfolio.grcportfolio.service.SiteDefaults;
import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

/**
 * File-based storage for the website content (draft + published versions and
 * published revision snapshots). Mirrors FileCaseStudyStore: synchronized
 * access, atomic temp-file writes, fail-fast corrupt-file handling.
 */
@Component
public class SiteContentStore {

    private static final String DRAFT_FILE = "draft.json";
    private static final String PUBLISHED_FILE = "published.json";
    private static final String REVISIONS_DIR = "revisions";
    private static final Pattern REVISION_NAME =
            Pattern.compile("^published-\\d{8}-\\d{6}-\\d{3}(-\\d+)?\\.json$");
    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss-SSS");

    private final Path dataDir;
    private final Path revisionsDir;
    private final int maxRevisions;
    private final ObjectMapper objectMapper;
    private final Object lock = new Object();

    public SiteContentStore(
            @Value("${app.site.data-dir:./data/site-content}") String dataDir,
            @Value("${app.site.max-revisions:20}") int maxRevisions) {
        this.dataDir = Path.of(dataDir).toAbsolutePath().normalize();
        this.revisionsDir = this.dataDir.resolve(REVISIONS_DIR);
        this.maxRevisions = Math.max(1, maxRevisions);
        this.objectMapper = JsonMapper.builder().build();
    }

    @PostConstruct
    public void init() {
        synchronized (lock) {
            try {
                Files.createDirectories(dataDir);
                Files.createDirectories(revisionsDir);
                if (!Files.exists(dataDir.resolve(DRAFT_FILE)) && !Files.exists(dataDir.resolve(PUBLISHED_FILE))) {
                    SiteContent defaults = SiteDefaults.createDefault();
                    String now = LocalDateTime.now().toString();
                    defaults.getMeta().setUpdatedAt(now);
                    defaults.getMeta().setPublishedAt(now);
                    writeAtomic(dataDir.resolve(PUBLISHED_FILE), defaults);
                    writeAtomic(dataDir.resolve(DRAFT_FILE), defaults);
                }
            } catch (IOException e) {
                throw new IllegalStateException("Cannot initialize site content directory " + dataDir, e);
            }
        }
    }

    public Optional<SiteContent> readDraft() {
        return readFile(dataDir.resolve(DRAFT_FILE));
    }

    public Optional<SiteContent> readPublished() {
        return readFile(dataDir.resolve(PUBLISHED_FILE));
    }

    public void writeDraft(SiteContent content) {
        synchronized (lock) {
            writeAtomic(dataDir.resolve(DRAFT_FILE), content);
        }
    }

    public void writePublished(SiteContent content) {
        synchronized (lock) {
            writeAtomic(dataDir.resolve(PUBLISHED_FILE), content);
        }
    }

    public String writeRevision(SiteContent content) {
        synchronized (lock) {
            String base = "published-" + LocalDateTime.now().format(STAMP);
            String name = base + ".json";
            int suffix = 2;
            while (Files.exists(revisionsDir.resolve(name))) {
                name = base + "-" + suffix + ".json";
                suffix++;
            }
            writeAtomic(revisionsDir.resolve(name), content);
            pruneRevisions();
            return name;
        }
    }

    public List<RevisionInfo> listRevisions() {
        synchronized (lock) {
            List<RevisionInfo> out = new ArrayList<>();
            if (!Files.isDirectory(revisionsDir)) return out;
            try (Stream<Path> s = Files.list(revisionsDir)) {
                List<Path> files = s.filter(p -> REVISION_NAME.matcher(p.getFileName().toString()).matches())
                        .sorted(Comparator.comparing((Path p) -> p.getFileName().toString()).reversed())
                        .toList();
                for (Path p : files) {
                    Optional<SiteContent> parsed = readFile(p);
                    if (parsed.isPresent()) {
                        SiteContent c = parsed.get();
                        out.add(new RevisionInfo(
                                p.getFileName().toString(),
                                c.getMeta() == null ? null : c.getMeta().getPublishedAt(),
                                c.getSections() == null ? 0 : c.getSections().size(),
                                c.getDesign() == null ? null : c.getDesign().getPreset()));
                    }
                }
            } catch (IOException e) {
                throw new IllegalStateException("Could not list revisions", e);
            }
            return out;
        }
    }

    public Optional<SiteContent> readRevision(String fileName) {
        if (fileName == null || !REVISION_NAME.matcher(fileName).matches()) {
            throw new IllegalArgumentException("Invalid revision name");
        }
        return readFile(revisionsDir.resolve(fileName));
    }

    private void pruneRevisions() {
        try (Stream<Path> s = Files.list(revisionsDir)) {
            List<Path> files = s.filter(p -> REVISION_NAME.matcher(p.getFileName().toString()).matches())
                    .sorted(Comparator.comparing((Path p) -> p.getFileName().toString()).reversed())
                    .toList();
            for (int i = maxRevisions; i < files.size(); i++) {
                Files.deleteIfExists(files.get(i));
            }
        } catch (IOException e) {
            throw new IllegalStateException("Could not prune revisions", e);
        }
    }

    private Optional<SiteContent> readFile(Path p) {
        if (!Files.exists(p)) return Optional.empty();
        try {
            return Optional.of(objectMapper.readValue(Files.readString(p), SiteContent.class));
        } catch (Exception e) {
            throw new IllegalStateException("Could not read site content file " + p, e);
        }
    }

    private void writeAtomic(Path target, SiteContent content) {
        try {
            Files.createDirectories(target.getParent());
            String json = objectMapper.writeValueAsString(content);
            Path tmp = Files.createTempFile(target.getParent(), "site-content-", ".tmp");
            Files.writeString(tmp, json);
            try {
                Files.move(tmp, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Could not write site content file " + target, e);
        }
    }
}
