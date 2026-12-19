package com.portfolio.grcportfolio.service;

import com.portfolio.grcportfolio.model.site.*;
import com.portfolio.grcportfolio.store.MediaLibraryStore;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

/**
 * Media Library upload pipeline and reference-aware deletion.
 * Never trusts the browser MIME type: the real type is read from magic bytes,
 * must match the extension family, and the image dimensions are read without
 * decoding pixels (bounded to prevent malformed/decompression-bomb inputs).
 */
@Service
public class MediaService {

    private static final int MAX_DIMENSION = 8000;
    private static final long MAX_PIXELS = 40_000_000L;
    private static final int MAX_ALT = 200;

    private final MediaLibraryStore store;
    private final SiteContentService siteService;
    private final long maxBytes;

    public MediaService(
            MediaLibraryStore store,
            SiteContentService siteService,
            @Value("${app.media.max-upload-bytes:8388608}") long maxBytes) {
        this.store = store;
        this.siteService = siteService;
        this.maxBytes = maxBytes;
    }

    public MediaItem upload(MultipartFile file, String alt) {
        if (file == null || file.isEmpty()) {
            throw new MediaValidationException("Choose an image file to upload.");
        }
        if (file.getSize() > maxBytes) {
            throw new MediaValidationException("Image is larger than the allowed upload limit.");
        }
        String original = file.getOriginalFilename() == null ? "" : file.getOriginalFilename();
        String ext = extensionOf(original);
        if (ext.isEmpty()) {
            throw new MediaValidationException("Only JPG, PNG and WebP images are allowed.");
        }
        String expected = ext.equals("jpeg") ? "jpg" : ext;
        byte[] bytes;
        try {
            bytes = file.getBytes();
        } catch (IOException e) {
            throw new MediaValidationException("The upload could not be read.");
        }
        if (bytes.length > maxBytes) {
            throw new MediaValidationException("Image is larger than the allowed upload limit.");
        }
        String detected = ImageInspector.detectType(bytes);
        if (detected == null) {
            throw new MediaValidationException("File is not a valid JPG, PNG or WebP image.");
        }
        if (!detected.equals(expected)) {
            throw new MediaValidationException("File contents do not match its extension.");
        }
        int[] dims = ImageInspector.readDimensions(bytes, detected);
        if (dims == null || dims[0] <= 0 || dims[1] <= 0) {
            throw new MediaValidationException("Image could not be read or is malformed.");
        }
        if (dims[0] > MAX_DIMENSION || dims[1] > MAX_DIMENSION || (long) dims[0] * dims[1] > MAX_PIXELS) {
            throw new MediaValidationException("Image dimensions are too large (max 8000 x 8000).");
        }
        String id = "m" + SiteSectionFactory.shortId();
        String fileName = "img-" + Long.toString(System.currentTimeMillis(), 36)
                + "-" + SiteSectionFactory.shortId() + "." + detected;
        MediaItem item = new MediaItem();
        item.setId(id);
        item.setFileName(fileName);
        item.setOriginalName(sanitizeOriginalName(original));
        item.setContentType("image/" + ("jpg".equals(detected) ? "jpeg" : detected));
        item.setExtension(detected);
        item.setWidth(dims[0]);
        item.setHeight(dims[1]);
        item.setSizeBytes(bytes.length);
        item.setUploadedAt(LocalDateTime.now().toString());
        item.setAlt(alt == null ? "" : cap(alt.trim(), MAX_ALT));
        return store.add(item, bytes);
    }

    public MediaItem updateAlt(String id, String alt) {
        String value = alt == null ? "" : cap(alt.trim(), MAX_ALT);
        return store.updateAlt(id, value)
                .orElseThrow(() -> new MediaValidationException("Image not found."));
    }

    public void delete(String id) {
        store.findById(id).orElseThrow(() -> new MediaValidationException("Image not found."));
        List<String> refs = findReferences(id);
        if (!refs.isEmpty()) {
            throw new MediaInUseException(refs);
        }
        store.delete(id);
    }

    /** Human-readable list of where an image is referenced (draft + published). */
    public List<String> findReferences(String assetId) {
        List<String> refs = new ArrayList<>();
        collect("Draft", siteService.getDraft(), assetId, refs);
        collect("Published", siteService.getPublished(), assetId, refs);
        return refs;
    }

    private void collect(String scope, SiteContent content, String assetId, List<String> refs) {
        if (content == null || assetId == null) return;
        if (content.getSeo() != null && assetId.equals(content.getSeo().getImageAssetId())) {
            refs.add(scope + " · SEO image");
        }
        if (content.getHeader() != null && assetId.equals(content.getHeader().getLogoAssetId())) {
            refs.add(scope + " · Header logo");
        }
        if (content.getSections() == null) return;
        for (SiteSection s : content.getSections()) {
            if (s == null) continue;
            String label = s.getLabel() == null ? s.getId() : s.getLabel();
            if (assetId.equals(s.getImageAssetId())) {
                refs.add(scope + " · Section '" + label + "' image");
            }
            if (s.getHero() != null) {
                if (assetId.equals(s.getHero().getProfileAssetId())) {
                    refs.add(scope + " · Hero profile image");
                }
                if (assetId.equals(s.getHero().getBackgroundImageAssetId())) {
                    refs.add(scope + " · Hero background image");
                }
            }
            if (s.getAbout() != null && assetId.equals(s.getAbout().getImageAssetId())) {
                refs.add(scope + " · About image");
            }
            if (s.getBlocks() != null) {
                for (ContentBlock b : s.getBlocks()) {
                    if (b != null && assetId.equals(b.getAssetId())) {
                        refs.add(scope + " · Section '" + label + "' block image");
                    }
                }
            }
            if (s.getGallery() != null) {
                for (GalleryItem g : s.getGallery()) {
                    if (g != null && assetId.equals(g.getAssetId())) {
                        refs.add(scope + " · Section '" + label + "' gallery image");
                    }
                }
            }
        }
    }

    private String extensionOf(String name) {
        int dot = name.lastIndexOf('.');
        if (dot < 0) return "";
        String ext = name.substring(dot + 1).toLowerCase(Locale.ROOT);
        return switch (ext) {
            case "jpg", "jpeg", "png", "webp" -> ext;
            default -> "";
        };
    }

    private String sanitizeOriginalName(String name) {
        String base = name.replace('\\', '/');
        int slash = base.lastIndexOf('/');
        if (slash >= 0) base = base.substring(slash + 1);
        base = base.replaceAll("[\\p{Cntrl}]", "").trim();
        return base.length() > 120 ? base.substring(0, 120) : base;
    }

    private String cap(String value, int max) {
        return value.length() > max ? value.substring(0, max) : value;
    }

    public static class MediaValidationException extends RuntimeException {
        public MediaValidationException(String message) {
            super(message);
        }
    }

    public static class MediaInUseException extends RuntimeException {
        private final List<String> references;

        public MediaInUseException(List<String> references) {
            super("Image is still in use.");
            this.references = references;
        }

        public List<String> getReferences() {
            return references;
        }
    }
}
