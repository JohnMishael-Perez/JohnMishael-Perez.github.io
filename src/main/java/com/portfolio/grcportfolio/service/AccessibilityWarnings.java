package com.portfolio.grcportfolio.service;

import com.portfolio.grcportfolio.model.site.*;
import com.portfolio.grcportfolio.store.MediaLibraryStore;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Component;

/**
 * Practical, advisory accessibility warnings (contrast, missing alt text,
 * empty link labels, small text, missing headings). These are helpers for a
 * readable site — they do not claim full accessibility compliance.
 */
@Component
public class AccessibilityWarnings {

    private final MediaLibraryStore mediaStore;

    public AccessibilityWarnings(MediaLibraryStore mediaStore) {
        this.mediaStore = mediaStore;
    }

    public List<String> warnings(SiteContent content) {
        List<String> out = new ArrayList<>();
        if (content == null) return out;

        DesignTokens d = content.getDesign();
        if (d != null && d.getColors() != null) {
            contrast(out, "Main text on background", d.getColors().getText(), d.getColors().getBackground());
            contrast(out, "Muted text on background", d.getColors().getMutedText(), d.getColors().getBackground());
            contrast(out, "Button text on button background",
                    d.getColors().getButtonText(), d.getColors().getButtonBackground());
        }
        if (d != null && d.getTypography() != null && d.getTypography().getBodySizePx() < 12) {
            out.add("Body text is very small (" + d.getTypography().getBodySizePx() + "px). Consider 12px or larger.");
        }
        if (content.getHeader() != null && content.getHeader().getNav() != null) {
            for (NavItem n : content.getHeader().getNav()) {
                if (n != null && n.isVisible() && blank(n.getLabel()) && !blank(n.getHref())) {
                    out.add("A navigation item has a link but no label.");
                }
            }
        }
        if (content.getFooter() != null && content.getFooter().getLinks() != null) {
            for (LinkItem l : content.getFooter().getLinks()) {
                if (l != null && l.isVisible() && blank(l.getLabel()) && !blank(l.getHref())) {
                    out.add("A footer link has a link but no label.");
                }
            }
        }
        for (String id : referencedAssetIds(content)) {
            mediaStore.findById(id).ifPresent(item -> {
                if (blank(item.getAlt())) {
                    out.add("Image '" + item.getOriginalName() + "' has no alt text in the Media Library.");
                }
            });
        }
        if (content.getSections() != null) {
            for (SiteSection s : content.getSections()) {
                if (s == null || !s.isVisible()) continue;
                String name = s.getLabel() == null ? s.getId() : s.getLabel();
                if (!hasHeading(s)) {
                    out.add("Section '" + name + "' has no heading.");
                }
            }
        }
        return out;
    }

    private boolean hasHeading(SiteSection s) {
        return switch (s.getType()) {
            case PROJECTS -> s.getProjects() != null && !blank(s.getProjects().getHeading());
            case SKILLS, CATEGORY_LIST -> s.getSkills() != null && !blank(s.getSkills().getTitle());
            case BACKGROUND -> s.getBackground() != null && !blank(s.getBackground().getTitle());
            case ABOUT -> s.getAbout() != null
                    && (!blank(s.getAbout().getTitle()) || !blank(s.getAbout().getEyebrow()));
            case CONTACT -> s.getContact() != null && !blank(s.getContact().getTitle());
            case HERO -> s.getHero() != null
                    && (!blank(s.getHero().getDisplayLine1()) || !blank(s.getHero().getSrHeading()));
            case QUOTE -> !blank(s.getQuoteText());
            default -> !blank(s.getHeading());
        };
    }

    private void contrast(List<String> out, String label, String fg, String bg) {
        Double ratio = contrastRatio(fg, bg);
        if (ratio != null && ratio < 4.5) {
            out.add("Low contrast: " + label + " (ratio " + String.format("%.2f", ratio)
                    + ", aim for 4.5 or higher).");
        }
    }

    private Double contrastRatio(String fg, String bg) {
        Double lf = luminance(fg);
        Double lb = luminance(bg);
        if (lf == null || lb == null) return null;
        double lighter = Math.max(lf, lb);
        double darker = Math.min(lf, lb);
        return (lighter + 0.05) / (darker + 0.05);
    }

    private Double luminance(String hex) {
        if (hex == null || !hex.matches("^#[0-9a-fA-F]{6}$")) return null;
        double[] rgb = new double[3];
        for (int i = 0; i < 3; i++) {
            int v = Integer.parseInt(hex.substring(1 + i * 2, 3 + i * 2), 16);
            double c = v / 255.0;
            rgb[i] = c <= 0.03928 ? c / 12.92 : Math.pow((c + 0.055) / 1.055, 2.4);
        }
        return 0.2126 * rgb[0] + 0.7152 * rgb[1] + 0.0722 * rgb[2];
    }

    private Set<String> referencedAssetIds(SiteContent content) {
        Set<String> ids = new LinkedHashSet<>();
        if (content.getSeo() != null) add(ids, content.getSeo().getImageAssetId());
        if (content.getHeader() != null) add(ids, content.getHeader().getLogoAssetId());
        if (content.getSections() != null) {
            for (SiteSection s : content.getSections()) {
                if (s == null) continue;
                add(ids, s.getImageAssetId());
                if (s.getHero() != null) {
                    add(ids, s.getHero().getProfileAssetId());
                    add(ids, s.getHero().getBackgroundImageAssetId());
                }
                if (s.getAbout() != null) add(ids, s.getAbout().getImageAssetId());
                if (s.getBlocks() != null) {
                    for (ContentBlock b : s.getBlocks()) {
                        if (b != null) add(ids, b.getAssetId());
                    }
                }
                if (s.getGallery() != null) {
                    for (GalleryItem g : s.getGallery()) {
                        if (g != null) add(ids, g.getAssetId());
                    }
                }
            }
        }
        return ids;
    }

    private void add(Set<String> ids, String id) {
        if (!blank(id)) ids.add(id);
    }

    private boolean blank(String s) {
        return s == null || s.isBlank();
    }
}
