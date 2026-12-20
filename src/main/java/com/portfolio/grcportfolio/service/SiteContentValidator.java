package com.portfolio.grcportfolio.service;

import com.portfolio.grcportfolio.model.site.*;
import com.portfolio.grcportfolio.store.MediaLibraryStore;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

/**
 * Server-side validation for all editable website content. Every value that
 * reaches templates or theme.css is allowlisted here: anchors, HTTPS/mailto
 * links, hex colors, approved font families, bounded numbers and known enum
 * values. Nothing is ever rendered as raw HTML/CSS/JS.
 */
@Component
public class SiteContentValidator {

    private static final Pattern HEX_COLOR = Pattern.compile("^#[0-9a-fA-F]{6}$");
    private static final Pattern ANCHOR_ID = Pattern.compile("^[a-z0-9][a-z0-9-]{0,39}$");
    private static final Pattern HTTPS_URL = Pattern.compile("^https://[^\\s\"'<>]+$");
    private static final Pattern MAILTO_URL = Pattern.compile("^mailto:[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    private static final Pattern EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    private static final Set<String> FONTS = Set.of("Anton", "Inter", "Source Code Pro");
    private static final Set<String> LEVELS = Set.of("", "APPLIED", "FAMILIAR", "LEARNING", "PLANNED");
    private static final Set<String> ALIGNS = Set.of("left", "center", "right");
    private static final Set<String> TOKENS = Set.of("background", "alternate");
    private static final Set<String> LAYOUTS = Set.of("default", "editorial", "centered", "split", "compact");
    private static final Set<String> PRESETS = Set.of("editorial", "minimal", "spacious", "compact", "custom");

    private final MediaLibraryStore mediaStore;

    public SiteContentValidator(MediaLibraryStore mediaStore) {
        this.mediaStore = mediaStore;
    }

    public List<String> validate(SiteContent content) {
        List<String> errors = new ArrayList<>();
        if (content == null) {
            errors.add("Site content is missing.");
            return errors;
        }
        validateSeo(content, errors);
        validateHeader(content, errors);
        validateSections(content, errors);
        validateFooter(content, errors);
        validateDesign(content.getDesign(), errors);
        return errors;
    }

    private void validateSeo(SiteContent content, List<String> errors) {
        if (content.getSeo() == null) return;
        maxLen(errors, "SEO title", content.getSeo().getTitle(), 120);
        maxLen(errors, "SEO description", content.getSeo().getDescription(), 300);
        assetExists(errors, "SEO image", content.getSeo().getImageAssetId());
    }

    private void validateHeader(SiteContent content, List<String> errors) {
        HeaderSettings header = content.getHeader();
        if (header == null) return;
        maxLen(errors, "Header brand text", header.getBrandText(), 60);
        maxLen(errors, "Header tagline", header.getTagline(), 120);
        assetExists(errors, "Header logo", header.getLogoAssetId());
        Set<String> anchors = anchorSet(content);
        if (header.getNav() != null) {
            int i = 0;
            for (NavItem item : header.getNav()) {
                i++;
                if (item == null) continue;
                String name = "Navigation item " + i;
                maxLen(errors, name + " label", item.getLabel(), 40);
                String href = trim(item.getHref());
                if (!href.isEmpty() && !isSafeHref(href, anchors, false)) {
                    errors.add(name + ": link must be an #anchor or an https:// URL.");
                }
            }
        }
    }

    private void validateFooter(SiteContent content, List<String> errors) {
        FooterSettings footer = content.getFooter();
        if (footer == null) return;
        maxLen(errors, "Footer brand text", footer.getBrandText(), 120);
        maxLen(errors, "Footer copyright text", footer.getCopyrightText(), 200);
        maxLen(errors, "Footer tagline", footer.getTagline(), 120);
        if (footer.getBackgroundToken() != null && !TOKENS.contains(footer.getBackgroundToken())) {
            errors.add("Footer background must be 'background' or 'alternate'.");
        }
        Set<String> anchors = anchorSet(content);
        if (footer.getLinks() != null) {
            int i = 0;
            for (LinkItem link : footer.getLinks()) {
                i++;
                if (link == null) continue;
                maxLen(errors, "Footer link " + i + " label", link.getLabel(), 60);
                String href = trim(link.getHref());
                if (!href.isEmpty() && !isSafeHref(href, anchors, true)) {
                    errors.add("Footer link " + i + ": link must be an #anchor, https:// or mailto: URL.");
                }
            }
        }
    }

    private void validateDesign(DesignTokens design, List<String> errors) {
        if (design == null) return;
        if (design.getPreset() != null && !PRESETS.contains(design.getPreset())) {
            errors.add("Unknown design preset.");
        }
        DesignTokens.Colors c = design.getColors();
        if (c == null) {
            errors.add("Design colors are missing.");
        } else {
            hex(errors, "Primary color", c.getPrimary());
            hex(errors, "Secondary color", c.getSecondary());
            hex(errors, "Accent color", c.getAccent());
            hex(errors, "Background color", c.getBackground());
            hex(errors, "Alternate background color", c.getAlternateBackground());
            hex(errors, "Text color", c.getText());
            hex(errors, "Muted text color", c.getMutedText());
            hex(errors, "Border color", c.getBorder());
            hex(errors, "Button background color", c.getButtonBackground());
            hex(errors, "Button text color", c.getButtonText());
        }
        DesignTokens.Typography t = design.getTypography();
        if (t == null) {
            errors.add("Design typography is missing.");
        } else {
            if (!FONTS.contains(t.getHeadingFont())) errors.add("Heading font is not an approved font.");
            if (!FONTS.contains(t.getBodyFont())) errors.add("Body font is not an approved font.");
            if (!FONTS.contains(t.getMonoFont())) errors.add("Monospace font is not an approved font.");
            if (t.getHeadingScale() < 0.8 || t.getHeadingScale() > 1.4) {
                errors.add("Heading scale must be between 0.8 and 1.4.");
            }
            if (t.getBodySizePx() < 12 || t.getBodySizePx() > 20) {
                errors.add("Body font size must be between 12 and 20 px.");
            }
            if (t.getLineHeight() < 1.2 || t.getLineHeight() > 2.0) {
                errors.add("Line height must be between 1.2 and 2.0.");
            }
            if (t.getHeadingWeight() != 400 && t.getHeadingWeight() != 600 && t.getHeadingWeight() != 700) {
                errors.add("Heading weight must be 400, 600 or 700.");
            }
        }
        DesignTokens.Layout l = design.getLayout();
        if (l == null) {
            errors.add("Design layout is missing.");
        } else {
            range(errors, "Maximum content width", l.getMaxWidthPx(), 960, 1600);
            range(errors, "Section spacing", l.getSectionSpacingPx(), 0, 200);
            range(errors, "Inner padding", l.getInnerPaddingPx(), 0, 120);
            range(errors, "Card gap", l.getCardGapPx(), 0, 64);
            range(errors, "Card radius", l.getCardRadiusPx(), 0, 48);
            range(errors, "Button radius", l.getButtonRadiusPx(), 0, 48);
            range(errors, "Image radius", l.getImageRadiusPx(), 0, 48);
            range(errors, "Border width", l.getBorderWidthPx(), 0, 4);
            if (l.getAlign() != null && !Set.of("left", "center").contains(l.getAlign())) {
                errors.add("Container alignment must be left or center.");
            }
        }
    }

    /** #anchor (existing section), https://…, optionally mailto:… */
    protected boolean isSafeHref(String href, Set<String> anchors, boolean allowMailto) {
        if (href.startsWith("#")) {
            return anchors.contains(href.substring(1));
        }
        if (HTTPS_URL.matcher(href).matches()) return true;
        return allowMailto && MAILTO_URL.matcher(href).matches();
    }

    protected Set<String> anchorSet(SiteContent content) {
        Set<String> anchors = new HashSet<>();
        if (content.getSections() != null) {
            for (SiteSection s : content.getSections()) {
                if (s != null && s.getId() != null) anchors.add(s.getId());
            }
        }
        return anchors;
    }

    protected void assetExists(List<String> errors, String label, String assetId) {
        String id = trim(assetId);
        if (id.isEmpty()) return;
        if (mediaStore.findById(id).isEmpty()) {
            errors.add(label + ": referenced image was not found in the Media Library.");
        }
    }

    protected void hex(List<String> errors, String label, String value) {
        if (value == null || !HEX_COLOR.matcher(value).matches()) {
            errors.add(label + " must be a hex color like #FF4D0A.");
        }
    }

    protected void range(List<String> errors, String label, int value, int min, int max) {
        if (value < min || value > max) {
            errors.add(label + " must be between " + min + " and " + max + ".");
        }
    }

    protected void maxLen(List<String> errors, String label, String value, int max) {
        if (value != null && value.length() > max) {
            errors.add(label + " must be " + max + " characters or fewer.");
        }
    }

    protected String trim(String s) {
        return s == null ? "" : s.trim();
    }

    private void validateSections(SiteContent content, List<String> errors) {
        if (content.getSections() == null) return;
        Set<String> anchors = anchorSet(content);
        Set<String> seen = new HashSet<>();
        List<SiteSection> sections = content.getSections();
        for (int idx = 0; idx < sections.size(); idx++) {
            SiteSection s = sections.get(idx);
            String pfx = "Section " + (idx + 1);
            if (s == null) { errors.add(pfx + " is empty."); continue; }
            String id = trim(s.getId());
            if (!ANCHOR_ID.matcher(id).matches()) {
                errors.add(pfx + ": id must be lowercase letters, digits and hyphens (max 40).");
            } else if (!seen.add(id)) {
                errors.add(pfx + ": duplicate section id '" + id + "'.");
            }
            if (s.getType() == null) { errors.add(pfx + ": section type is missing."); continue; }
            if (!trim(s.getLabel()).isEmpty()) pfx = "Section '" + s.getLabel().trim() + "'";
            if (trim(s.getLabel()).isEmpty()) errors.add(pfx + ": name is required.");
            maxLen(errors, pfx + " name", s.getLabel(), 60);
            maxLen(errors, pfx + " heading", s.getHeading(), 150);
            maxLen(errors, pfx + " description", s.getDescription(), 2000);
            maxLen(errors, pfx + " quote", s.getQuoteText(), 1000);
            maxLen(errors, pfx + " quote attribution", s.getQuoteAttribution(), 120);
            maxLen(errors, pfx + " image alt", s.getImageAlt(), 200);
            if (s.getLayout() != null && !s.getLayout().isBlank() && !LAYOUTS.contains(s.getLayout())) {
                errors.add(pfx + ": unknown layout preset.");
            }
            if (s.getBackgroundToken() != null && !TOKENS.contains(s.getBackgroundToken())) {
                errors.add(pfx + ": background must be 'background' or 'alternate'.");
            }
            if (s.getTextAlign() != null && !s.getTextAlign().isBlank() && !ALIGNS.contains(s.getTextAlign())) {
                errors.add(pfx + ": alignment must be left, center or right.");
            }
            assetExists(errors, pfx + " image", s.getImageAssetId());
            validateButton(errors, pfx, s.getButton(), anchors, false);
            switch (s.getType()) {
                case HERO -> validateHero(errors, pfx, s, anchors);
                case ABOUT -> validateAbout(errors, pfx, s, anchors);
                case PROJECTS -> validateProjects(errors, pfx, s);
                case SKILLS, CATEGORY_LIST -> validateSkills(errors, pfx, s);
                case BACKGROUND -> validateBackground(errors, pfx, s);
                case CONTACT -> validateContact(errors, pfx, s, anchors);
                default -> { }
            }
        }
    }

    private void validateButton(List<String> errors, String pfx, ButtonSpec b, Set<String> anchors, boolean allowMailto) {
        if (b == null || !b.hasContent()) return;
        maxLen(errors, pfx + " button label", b.getLabel(), 60);
        String href = trim(b.getHref());
        if (href.isEmpty()) {
            errors.add(pfx + ": button needs a link (#anchor or https:// URL).");
        } else if (!isSafeHref(href, anchors, allowMailto)) {
            errors.add(pfx + ": button link must be an #anchor or https:// URL.");
        }
    }

    private void validateHero(List<String> errors, String pfx, SiteSection s, Set<String> anchors) {
        HeroContent h = s.getHero();
        if (h == null) return;
        maxLen(errors, pfx + " doc id", h.getDocId(), 60);
        maxLen(errors, pfx + " eyebrow", h.getEyebrow(), 80);
        maxLen(errors, pfx + " display line 1", h.getDisplayLine1(), 60);
        maxLen(errors, pfx + " display line 2", h.getDisplayLine2(), 60);
        maxLen(errors, pfx + " intro", h.getIntro(), 1000);
        maxLen(errors, pfx + " presented by", h.getPresentedBy(), 120);
        maxLen(errors, pfx + " image alt", h.getImageAlt(), 200);
        range(errors, pfx + " focal X", h.getFocalX(), 0, 100);
        range(errors, pfx + " focal Y", h.getFocalY(), 0, 100);
        if (h.getImageFit() != null && !Set.of("cover", "contain").contains(h.getImageFit())) {
            errors.add(pfx + ": image fit must be cover or contain.");
        }
        if (h.getImagePosition() != null
                && !Set.of("center", "top", "bottom", "left", "right").contains(h.getImagePosition())) {
            errors.add(pfx + ": image position is not allowed.");
        }
        assetExists(errors, pfx + " profile image", h.getProfileAssetId());
        assetExists(errors, pfx + " background image", h.getBackgroundImageAssetId());
        validateButton(errors, pfx + " primary button", h.getPrimaryButton(), anchors, false);
        validateButton(errors, pfx + " secondary button", h.getSecondaryButton(), anchors, false);
    }

    private void validateAbout(List<String> errors, String pfx, SiteSection s, Set<String> anchors) {
        AboutContent a = s.getAbout();
        if (a == null) return;
        maxLen(errors, pfx + " eyebrow", a.getEyebrow(), 80);
        maxLen(errors, pfx + " title", a.getTitle(), 150);
        maxLen(errors, pfx + " description", a.getDescription(), 2000);
        if (a.getParagraphs() != null) {
            if (a.getParagraphs().size() > 12) errors.add(pfx + ": too many paragraphs (max 12).");
            for (String p : a.getParagraphs()) maxLen(errors, pfx + " paragraph", p, 800);
        }
        if (a.getHighlights() != null) {
            if (a.getHighlights().size() > 12) errors.add(pfx + ": too many highlights (max 12).");
            for (String h : a.getHighlights()) maxLen(errors, pfx + " highlight", h, 80);
        }
        if (a.getImagePosition() != null && !Set.of("left", "right").contains(a.getImagePosition())) {
            errors.add(pfx + ": image position must be left or right.");
        }
        assetExists(errors, pfx + " image", a.getImageAssetId());
        validateButton(errors, pfx + " button", a.getCta(), anchors, false);
    }

    private void validateProjects(List<String> errors, String pfx, SiteSection s) {
        ProjectsSection p = s.getProjects();
        if (p == null) return;
        maxLen(errors, pfx + " eyebrow", p.getEyebrow(), 80);
        maxLen(errors, pfx + " heading", p.getHeading(), 150);
        maxLen(errors, pfx + " description", p.getDescription(), 1000);
        maxLen(errors, pfx + " note heading", p.getNoteHeading(), 80);
        maxLen(errors, pfx + " note text", p.getNoteText(), 2000);
        maxLen(errors, pfx + " empty text", p.getEmptyText(), 200);
        range(errors, pfx + " columns", p.getColumns(), 1, 3);
        if (p.getImageAspect() != null && !Set.of("wide", "tall").contains(p.getImageAspect())) {
            errors.add(pfx + ": image aspect must be wide or tall.");
        }
        if (p.getProjectOrder() != null) {
            if (p.getProjectOrder().size() > 200) {
                errors.add(pfx + ": too many project cards in the order list (max 200).");
            }
            for (String pid : p.getProjectOrder()) {
                if (pid != null && pid.length() > 40) {
                    errors.add(pfx + ": invalid project card id in the order list.");
                    break;
                }
            }
        }
    }

    private void validateSkills(List<String> errors, String pfx, SiteSection s) {
        SkillsContent k = s.getSkills();
        if (k == null) return;
        maxLen(errors, pfx + " eyebrow", k.getEyebrow(), 80);
        maxLen(errors, pfx + " title", k.getTitle(), 150);
        maxLen(errors, pfx + " intro", k.getIntro(), 1000);
        if (k.getGroups() == null) return;
        if (k.getGroups().size() > 12) errors.add(pfx + ": too many groups (max 12).");
        for (SkillsContent.SkillGroup g : k.getGroups()) {
            if (g == null) continue;
            maxLen(errors, pfx + " group name", g.getName(), 80);
            maxLen(errors, pfx + " group code", g.getCode(), 4);
            maxLen(errors, pfx + " group icon", g.getIcon(), 40);
            if (g.getDisplay() != null && !g.getDisplay().isBlank()
                    && !Set.of("rows", "chips").contains(g.getDisplay())) {
                errors.add(pfx + ": group display must be rows or chips.");
            }
            if (g.getItems() == null) continue;
            if (g.getItems().size() > 30) errors.add(pfx + ": too many items in a group (max 30).");
            for (SkillsContent.SkillItem item : g.getItems()) {
                if (item == null) continue;
                maxLen(errors, pfx + " skill label", item.getLabel(), 120);
                if (item.getLevel() != null && !LEVELS.contains(item.getLevel())) {
                    errors.add(pfx + ": skill level must be APPLIED, FAMILIAR, LEARNING, PLANNED or blank.");
                }
            }
        }
    }

    private void validateBackground(List<String> errors, String pfx, SiteSection s) {
        BackgroundContent b = s.getBackground();
        if (b == null) return;
        maxLen(errors, pfx + " eyebrow", b.getEyebrow(), 80);
        maxLen(errors, pfx + " title", b.getTitle(), 150);
        if (b.getCards() == null) return;
        if (b.getCards().size() > 12) errors.add(pfx + ": too many cards (max 12).");
        for (BackgroundContent.BackgroundCard c : b.getCards()) {
            if (c == null) continue;
            maxLen(errors, pfx + " card badge", c.getBadge(), 8);
            maxLen(errors, pfx + " card title", c.getTitle(), 120);
            maxLen(errors, pfx + " card icon", c.getIcon(), 40);
            if (c.getStyle() != null && !c.getStyle().isBlank()
                    && !Set.of("list", "stacked").contains(c.getStyle())) {
                errors.add(pfx + ": card style must be list or stacked.");
            }
            if (c.getEntries() == null) continue;
            if (c.getEntries().size() > 20) errors.add(pfx + ": too many entries in a card (max 20).");
            for (BackgroundContent.BackgroundEntry e : c.getEntries()) {
                if (e == null) continue;
                maxLen(errors, pfx + " entry label", e.getLabel(), 80);
                maxLen(errors, pfx + " entry heading", e.getHeading(), 150);
                maxLen(errors, pfx + " entry text", e.getBody(), 2000);
                maxLen(errors, pfx + " entry badge", e.getBadge(), 60);
            }
        }
    }

    private void validateContact(List<String> errors, String pfx, SiteSection s, Set<String> anchors) {
        ContactContent c = s.getContact();
        if (c == null) return;
        maxLen(errors, pfx + " eyebrow", c.getEyebrow(), 80);
        maxLen(errors, pfx + " title", c.getTitle(), 150);
        maxLen(errors, pfx + " intro", c.getIntro(), 1000);
        String email = trim(c.getEmail());
        if (!email.isEmpty() && !EMAIL.matcher(email).matches()) {
            errors.add(pfx + ": contact email is not a valid email address.");
        }
        String gh = trim(c.getGithubUrl());
        if (!gh.isEmpty() && !HTTPS_URL.matcher(gh).matches()) {
            errors.add(pfx + ": GitHub URL must start with https://.");
        }
        if (c.getLinks() != null) {
            if (c.getLinks().size() > 10) errors.add(pfx + ": too many contact links (max 10).");
            for (LinkItem link : c.getLinks()) {
                if (link == null) continue;
                maxLen(errors, pfx + " link label", link.getLabel(), 60);
                String href = trim(link.getHref());
                if (!href.isEmpty() && !isSafeHref(href, anchors, true)) {
                    errors.add(pfx + ": contact link must be an #anchor, https:// or mailto: URL.");
                }
            }
        }
        maxLen(errors, pfx + " form title", c.getFormTitle(), 80);
        maxLen(errors, pfx + " form subtitle", c.getFormSubtitle(), 200);
        maxLen(errors, pfx + " form button label", c.getFormButtonLabel(), 40);
    }

    private void validateBlocks(List<String> errors, String pfx, SiteSection s, Set<String> anchors) {
        if (s.getBlocks() == null) return;
        if (s.getBlocks().size() > 30) errors.add(pfx + ": too many content blocks (max 30).");
        for (ContentBlock b : s.getBlocks()) {
            if (b == null) continue;
            if (b.getType() == null) { errors.add(pfx + ": a content block is missing its type."); continue; }
            maxLen(errors, pfx + " block text", b.getText(), 2000);
            maxLen(errors, pfx + " block caption", b.getCaption(), 200);
            maxLen(errors, pfx + " block alt text", b.getAlt(), 200);
            maxLen(errors, pfx + " block button label", b.getLabel(), 60);
            if (b.getLevel() != null && (b.getLevel() < 1 || b.getLevel() > 3)) {
                errors.add(pfx + ": heading level must be 1, 2 or 3.");
            }
            if (b.getWidthPercent() != null && (b.getWidthPercent() < 30 || b.getWidthPercent() > 100)) {
                errors.add(pfx + ": image width must be between 30 and 100 percent.");
            }
            if (b.getStyle() != null && !b.getStyle().isBlank()
                    && !Set.of("primary", "secondary").contains(b.getStyle())) {
                errors.add(pfx + ": button style must be primary or secondary.");
            }
            if (b.getItems() != null) {
                if (b.getItems().size() > 30) errors.add(pfx + ": too many list items (max 30).");
                for (String item : b.getItems()) maxLen(errors, pfx + " list item", item, 300);
            }
            if (b.getType() == BlockType.IMAGE) {
                if (trim(b.getAssetId()).isEmpty()) errors.add(pfx + ": image block needs an image.");
                else assetExists(errors, pfx + " block image", b.getAssetId());
            }
            if (b.getType() == BlockType.BUTTON) {
                String href = trim(b.getHref());
                if (href.isEmpty()) errors.add(pfx + ": button block needs a link.");
                else if (!isSafeHref(href, anchors, false)) {
                    errors.add(pfx + ": button link must be an #anchor or https:// URL.");
                }
            }
        }
    }

    private void validateStats(List<String> errors, String pfx, SiteSection s) {
        if (s.getStats() == null) return;
        if (s.getStats().size() > 12) errors.add(pfx + ": too many highlight items (max 12).");
        for (StatItem st : s.getStats()) {
            if (st == null) continue;
            maxLen(errors, pfx + " highlight value", st.getValue(), 40);
            maxLen(errors, pfx + " highlight label", st.getLabel(), 80);
            maxLen(errors, pfx + " highlight description", st.getDescription(), 300);
        }
    }

    private void validateGallery(List<String> errors, String pfx, SiteSection s) {
        if (s.getGallery() == null) return;
        if (s.getGallery().size() > 20) errors.add(pfx + ": too many gallery images (max 20).");
        for (GalleryItem g : s.getGallery()) {
            if (g == null) continue;
            maxLen(errors, pfx + " gallery alt text", g.getAlt(), 200);
            maxLen(errors, pfx + " gallery caption", g.getCaption(), 200);
            String id = trim(g.getAssetId());
            if (!id.isEmpty()) assetExists(errors, pfx + " gallery image", id);
        }
    }
}
