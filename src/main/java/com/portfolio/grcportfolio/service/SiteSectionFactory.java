package com.portfolio.grcportfolio.service;

import com.portfolio.grcportfolio.model.site.AboutContent;
import com.portfolio.grcportfolio.model.site.BackgroundContent;
import com.portfolio.grcportfolio.model.site.BlockType;
import com.portfolio.grcportfolio.model.site.ButtonSpec;
import com.portfolio.grcportfolio.model.site.ContactContent;
import com.portfolio.grcportfolio.model.site.ContentBlock;
import com.portfolio.grcportfolio.model.site.HeroContent;
import com.portfolio.grcportfolio.model.site.ProjectsSection;
import com.portfolio.grcportfolio.model.site.SiteSection;
import com.portfolio.grcportfolio.model.site.SiteSectionType;
import com.portfolio.grcportfolio.model.site.SkillsContent;
import java.util.Locale;
import java.util.UUID;
import org.springframework.stereotype.Component;

/**
 * Creates empty section/block payloads for newly added sections and fills in
 * missing payload objects when reading older content (normalize). No GRC
 * content is ever generated here — only empty structures.
 */
@Component
public class SiteSectionFactory {

    public SiteSection newSection(SiteSectionType type, String label) {
        SiteSection s = new SiteSection();
        s.setType(type);
        s.setLabel(label == null || label.isBlank() ? type.getDisplayName() : label.trim());
        ensurePayload(s);
        if (type == SiteSectionType.TEXT || type == SiteSectionType.CUSTOM_BLOCKS) {
            s.getBlocks().add(newBlock(type == SiteSectionType.TEXT ? BlockType.PARAGRAPH : BlockType.HEADING));
        }
        if (type == SiteSectionType.CTA) {
            s.setButton(new ButtonSpec("", ""));
        }
        if (type == SiteSectionType.QUOTE) {
            s.setQuoteText("");
        }
        return s;
    }

    public ContentBlock newBlock(BlockType type) {
        ContentBlock b = new ContentBlock();
        b.setId("blk-" + shortId());
        b.setType(type);
        if (type == BlockType.HEADING) b.setLevel(2);
        if (type == BlockType.IMAGE) b.setWidthPercent(100);
        if (type == BlockType.BUTTON) b.setStyle("primary");
        return b;
    }

    /** Ensures type-specific payloads/lists are non-null so templates and panels are simple. */
    public void ensurePayload(SiteSection s) {
        if (s.getType() == null) s.setType(SiteSectionType.TEXT);
        switch (s.getType()) {
            case HERO -> { if (s.getHero() == null) s.setHero(new HeroContent()); }
            case ABOUT -> { if (s.getAbout() == null) s.setAbout(new AboutContent()); }
            case PROJECTS -> { if (s.getProjects() == null) s.setProjects(new ProjectsSection()); }
            case SKILLS, CATEGORY_LIST -> { if (s.getSkills() == null) s.setSkills(new SkillsContent()); }
            case BACKGROUND -> { if (s.getBackground() == null) s.setBackground(new BackgroundContent()); }
            case CONTACT -> { if (s.getContact() == null) s.setContact(new ContactContent()); }
            default -> { }
        }
        if (s.getBlocks() == null) s.setBlocks(new java.util.ArrayList<>());
        if (s.getStats() == null) s.setStats(new java.util.ArrayList<>());
        if (s.getGallery() == null) s.setGallery(new java.util.ArrayList<>());
    }

    public static String shortId() {
        return UUID.randomUUID().toString().substring(0, 8);
    }

    /** Anchor-safe slug: lowercase letters, digits and single hyphens, max 40 chars. */
    public static String slugify(String input) {
        if (input == null) return "";
        String s = input.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-+", "")
                .replaceAll("-+$", "")
                .replaceAll("-{2,}", "-");
        if (s.length() > 40) {
            s = s.substring(0, 40).replaceAll("-+$", "");
        }
        if (!s.matches("^[a-z0-9].*$")) {
            s = ("sec-" + s).replaceAll("-+$", "");
        }
        return s;
    }
}
