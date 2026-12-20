package com.portfolio.grcportfolio.service;

import com.portfolio.grcportfolio.model.site.*;
import com.portfolio.grcportfolio.store.SiteContentStore;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

/**
 * Orchestrates draft editing, validation, publishing and revisions.
 * The public site only ever reads the PUBLISHED snapshot; all editing
 * operations work on the DRAFT until an explicit publish() is requested.
 */
@Service
public class SiteContentService {

    private final SiteContentStore store;
    private final SiteContentValidator validator;
    private final SiteSectionFactory factory;
    private final ObjectMapper objectMapper;

    public SiteContentService(SiteContentStore store, SiteContentValidator validator, SiteSectionFactory factory) {
        this.store = store;
        this.validator = validator;
        this.factory = factory;
        this.objectMapper = JsonMapper.builder().build();
    }

    public SiteContent getDraft() {
        return normalize(store.readDraft().orElseGet(SiteDefaults::createDefault));
    }

    public SiteContent getPublished() {
        return normalize(store.readPublished().orElseGet(SiteDefaults::createDefault));
    }

    public void saveDraft(SiteContent content) {
        content.getMeta().setUpdatedAt(LocalDateTime.now().toString());
        store.writeDraft(content);
    }

    public boolean isDirty() {
        return !canonical(getDraft()).equals(canonical(getPublished()));
    }

    public Optional<SiteSection> findSection(SiteContent content, String id) {
        if (content == null || id == null) return Optional.empty();
        return content.getSections().stream().filter(s -> s != null && id.equals(s.getId())).findFirst();
    }

    // ---- section operations (draft only) --------------------------------

    public String addSection(SiteSectionType type) {
        SiteContent draft = getDraft();
        SiteSection section = factory.newSection(type, type.getDisplayName());
        String base = SiteSectionFactory.slugify(section.getLabel());
        if (base.isEmpty()) base = "section";
        String id = uniqueId(draft, base);
        section.setId(id);
        draft.getSections().add(section);
        saveDraft(draft);
        return id;
    }

    public Optional<String> duplicateSection(String id) {
        SiteContent draft = getDraft();
        int idx = indexOf(draft, id);
        if (idx < 0) return Optional.empty();
        SiteSection copy = deepCopy(draft.getSections().get(idx), SiteSection.class);
        copy.setId(uniqueId(draft, copy.getId() + "-copy"));
        String label = copy.getLabel() == null ? "Copy" : copy.getLabel();
        copy.setLabel(label.length() > 52 ? label.substring(0, 52) + " (copy)" : label + " (copy)");
        draft.getSections().add(idx + 1, copy);
        saveDraft(draft);
        return Optional.of(copy.getId());
    }

    public boolean removeSection(String id) {
        SiteContent draft = getDraft();
        int idx = indexOf(draft, id);
        if (idx < 0) return false;
        draft.getSections().remove(idx);
        if (draft.getHeader() != null && draft.getHeader().getNav() != null) {
            draft.getHeader().getNav().removeIf(n -> n != null && ("#" + id).equals(n.getHref() == null ? "" : n.getHref().trim()));
        }
        saveDraft(draft);
        return true;
    }

    public boolean toggleVisibility(String id) {
        SiteContent draft = getDraft();
        Optional<SiteSection> found = findSection(draft, id);
        if (found.isEmpty()) return false;
        found.get().setVisible(!found.get().isVisible());
        saveDraft(draft);
        return true;
    }

    public boolean moveSection(String id, int direction) {
        SiteContent draft = getDraft();
        int idx = indexOf(draft, id);
        if (idx < 0) return false;
        int target = idx + direction;
        if (target < 0 || target >= draft.getSections().size()) return false;
        SiteSection s = draft.getSections().remove(idx);
        draft.getSections().add(target, s);
        saveDraft(draft);
        return true;
    }

    public boolean moveSectionTo(String id, int targetIndex) {
        SiteContent draft = getDraft();
        int idx = indexOf(draft, id);
        if (idx < 0) return false;
        int clamped = Math.max(0, Math.min(targetIndex, draft.getSections().size() - 1));
        if (clamped == idx) return true;
        SiteSection s = draft.getSections().remove(idx);
        draft.getSections().add(clamped, s);
        saveDraft(draft);
        return true;
    }

    public boolean renameSection(String id, String label) {
        String trimmed = label == null ? "" : label.trim();
        if (trimmed.isEmpty()) return false;
        if (trimmed.length() > 60) trimmed = trimmed.substring(0, 60);
        SiteContent draft = getDraft();
        Optional<SiteSection> found = findSection(draft, id);
        if (found.isEmpty()) return false;
        found.get().setLabel(trimmed);
        saveDraft(draft);
        return true;
    }

    private String uniqueId(SiteContent draft, String base) {
        String candidate = base;
        int n = 2;
        while (indexOf(draft, candidate) >= 0) {
            String stem = base.length() > 34 ? base.substring(0, 34) : base;
            candidate = stem + "-" + n;
            n++;
        }
        return candidate;
    }

    private int indexOf(SiteContent draft, String id) {
        if (draft == null || id == null) return -1;
        for (int i = 0; i < draft.getSections().size(); i++) {
            SiteSection s = draft.getSections().get(i);
            if (s != null && id.equals(s.getId())) return i;
        }
        return -1;
    }

    public List<String> updateSection(String originalId, SiteSection form) {
        SiteContent draft = getDraft();
        int idx = indexOf(draft, originalId);
        if (idx < 0) return List.of("Section not found.");
        SiteSection existing = draft.getSections().get(idx);
        form.setId(originalId);
        form.setType(existing.getType());
        // A missing "label" param (e.g. an older cached builder page) keeps the
        // existing section name; an explicitly blank name still fails validation.
        if (form.getLabel() == null) {
            form.setLabel(existing.getLabel());
        }
        cleanSection(form);
        factory.ensurePayload(form);
        draft.getSections().set(idx, form);
        List<String> errors = validator.validate(draft);
        if (errors.isEmpty()) saveDraft(draft);
        return errors;
    }

    public List<String> saveHeader(HeaderSettings header) {
        SiteContent draft = getDraft();
        cleanHeader(header);
        draft.setHeader(header);
        List<String> errors = validator.validate(draft);
        if (errors.isEmpty()) saveDraft(draft);
        return errors;
    }

    public List<String> saveFooter(FooterSettings footer) {
        SiteContent draft = getDraft();
        if (footer.getLinks() == null) footer.setLinks(new ArrayList<>());
        footer.getLinks().removeIf(l -> l == null || (isBlank(l.getLabel()) && isBlank(l.getHref())));
        for (LinkItem l : footer.getLinks()) {
            if (isBlank(l.getId())) l.setId("fl-" + SiteSectionFactory.shortId());
        }
        draft.setFooter(footer);
        List<String> errors = validator.validate(draft);
        if (errors.isEmpty()) saveDraft(draft);
        return errors;
    }

    public List<String> saveSeo(SiteSeo seo) {
        SiteContent draft = getDraft();
        draft.setSeo(seo == null ? new SiteSeo() : seo);
        List<String> errors = validator.validate(draft);
        if (errors.isEmpty()) saveDraft(draft);
        return errors;
    }

    /** Saves manually-edited design tokens (marks the preset as "custom"). */
    public List<String> saveDesign(DesignTokens design) {
        SiteContent draft = getDraft();
        design.setPreset("custom");
        draft.setDesign(design);
        List<String> errors = validator.validate(draft);
        if (errors.isEmpty()) saveDraft(draft);
        return errors;
    }

    private void cleanHeader(HeaderSettings header) {
        if (header == null) return;
        if (header.getNav() == null) header.setNav(new ArrayList<>());
        header.getNav().removeIf(n -> n == null || (isBlank(n.getLabel()) && isBlank(n.getHref())));
        for (NavItem n : header.getNav()) {
            if (isBlank(n.getId())) n.setId("nav-" + SiteSectionFactory.shortId());
        }
    }

    private void cleanSection(SiteSection s) {
        if (s.getBlocks() == null) s.setBlocks(new ArrayList<>());
        s.getBlocks().removeIf(b -> b == null);
        for (ContentBlock b : s.getBlocks()) {
            if (isBlank(b.getId())) b.setId("blk-" + SiteSectionFactory.shortId());
            if (b.getItems() == null) b.setItems(new ArrayList<>());
            b.getItems().removeIf(x -> x == null || x.isBlank());
        }
        if (s.getStats() == null) s.setStats(new ArrayList<>());
        s.getStats().removeIf(x -> x == null);
        for (StatItem st : s.getStats()) {
            if (isBlank(st.getId())) st.setId("stat-" + SiteSectionFactory.shortId());
        }
        if (s.getGallery() == null) s.setGallery(new ArrayList<>());
        s.getGallery().removeIf(x -> x == null
                || (isBlank(x.getAssetId()) && isBlank(x.getAlt()) && isBlank(x.getCaption())));
        for (GalleryItem g : s.getGallery()) {
            if (isBlank(g.getId())) g.setId("gal-" + SiteSectionFactory.shortId());
        }
        if (s.getAbout() != null) {
            if (s.getAbout().getParagraphs() == null) s.getAbout().setParagraphs(new ArrayList<>());
            if (s.getAbout().getHighlights() == null) s.getAbout().setHighlights(new ArrayList<>());
            s.getAbout().getParagraphs().removeIf(p -> p == null || p.isBlank());
            s.getAbout().getHighlights().removeIf(p -> p == null || p.isBlank());
        }
        if (s.getSkills() != null) {
            if (s.getSkills().getGroups() == null) s.getSkills().setGroups(new ArrayList<>());
            s.getSkills().getGroups().removeIf(g -> g == null
                    || (isBlank(g.getName()) && isBlank(g.getCode())
                        && (g.getItems() == null || g.getItems().isEmpty())));
            for (SkillsContent.SkillGroup g : s.getSkills().getGroups()) {
                if (isBlank(g.getId())) g.setId("grp-" + SiteSectionFactory.shortId());
                if (g.getItems() == null) g.setItems(new ArrayList<>());
                g.getItems().removeIf(i -> i == null || isBlank(i.getLabel()));
            }
        }
        if (s.getBackground() != null) {
            if (s.getBackground().getCards() == null) s.getBackground().setCards(new ArrayList<>());
            s.getBackground().getCards().removeIf(c -> c == null
                    || (isBlank(c.getTitle()) && (c.getEntries() == null || c.getEntries().isEmpty())));
            for (BackgroundContent.BackgroundCard c : s.getBackground().getCards()) {
                if (isBlank(c.getId())) c.setId("bg-" + SiteSectionFactory.shortId());
                if (c.getEntries() == null) c.setEntries(new ArrayList<>());
                c.getEntries().removeIf(e -> e == null
                        || (isBlank(e.getLabel()) && isBlank(e.getHeading())
                            && isBlank(e.getBody()) && isBlank(e.getBadge())));
            }
        }
        if (s.getProjects() != null) {
            if (s.getProjects().getProjectOrder() == null) s.getProjects().setProjectOrder(new ArrayList<>());
            List<String> order = new ArrayList<>();
            for (String pid : s.getProjects().getProjectOrder()) {
                String t = pid == null ? "" : pid.trim();
                if (!t.isEmpty() && !order.contains(t)) order.add(t);
            }
            s.getProjects().setProjectOrder(order);
        }
        if (s.getContact() != null) {
            if (s.getContact().getLinks() == null) s.getContact().setLinks(new ArrayList<>());
            s.getContact().getLinks().removeIf(l -> l == null || (isBlank(l.getLabel()) && isBlank(l.getHref())));
            for (LinkItem l : s.getContact().getLinks()) {
                if (isBlank(l.getId())) l.setId("cl-" + SiteSectionFactory.shortId());
            }
        }
    }

    private boolean isBlank(String s) {
        return s == null || s.isBlank();
    }

    // ---- design presets --------------------------------------------------

    /** Approved layout presets. Only token bundles change — content is untouched. */
    public static DesignTokens presetTokens(String preset) {
        DesignTokens d = new DesignTokens();
        String name = preset == null ? "editorial" : preset;
        switch (name) {
            case "minimal" -> {
                d.setPreset("minimal");
                d.getColors().setBackground("#101010");
                d.getColors().setAlternateBackground("#181818");
                d.getColors().setBorder("#262626");
                d.getLayout().setCardRadiusPx(0);
                d.getLayout().setButtonRadiusPx(0);
                d.getLayout().setImageRadiusPx(0);
                d.getLayout().setSectionSpacingPx(64);
                d.getLayout().setInnerPaddingPx(40);
                d.getLayout().setCardGapPx(20);
            }
            case "spacious" -> {
                d.setPreset("spacious");
                d.getLayout().setSectionSpacingPx(120);
                d.getLayout().setInnerPaddingPx(64);
                d.getLayout().setCardGapPx(32);
                d.getLayout().setMaxWidthPx(1440);
            }
            case "compact" -> {
                d.setPreset("compact");
                d.getLayout().setSectionSpacingPx(48);
                d.getLayout().setInnerPaddingPx(32);
                d.getLayout().setCardGapPx(16);
            }
            default -> d.setPreset("editorial");
        }
        return d;
    }

    public void applyPreset(String preset) {
        SiteContent draft = getDraft();
        draft.setDesign(presetTokens(preset));
        saveDraft(draft);
    }

    // ---- publishing & revisions -----------------------------------------

    /** Promotes the draft to the published snapshot and writes a revision. */
    public List<String> publish() {
        SiteContent draft = getDraft();
        List<String> errors = validator.validate(draft);
        if (!errors.isEmpty()) return errors;
        SiteContent published = deepCopy(draft, SiteContent.class);
        String now = LocalDateTime.now().toString();
        published.getMeta().setPublishedAt(now);
        published.getMeta().setUpdatedAt(now);
        store.writePublished(published);
        store.writeRevision(published);
        return List.of();
    }

    /** Discards draft edits by copying the published snapshot back into the draft. */
    public void revertDraftToPublished() {
        SiteContent draft = deepCopy(getPublished(), SiteContent.class);
        saveDraft(draft);
        // keep the original published timestamps on the copy
    }

    public List<RevisionInfo> revisions() {
        return store.listRevisions();
    }

    /** Restores a published revision into the DRAFT (owner previews, then publishes). */
    public List<String> restoreRevision(String fileName) {
        Optional<SiteContent> revision = store.readRevision(fileName);
        if (revision.isEmpty()) return List.of("Revision not found.");
        SiteContent draft = deepCopy(revision.get(), SiteContent.class);
        saveDraft(draft);
        return List.of();
    }

    // ---- internals -------------------------------------------------------

    private String canonical(SiteContent content) {
        SiteContent copy = deepCopy(content, SiteContent.class);
        copy.getMeta().setUpdatedAt(null);
        copy.getMeta().setPublishedAt(null);
        return objectMapper.writeValueAsString(copy);
    }

    private SiteContent normalize(SiteContent content) {
        if (content == null) content = SiteDefaults.createDefault();
        if (content.getMeta() == null) content.setMeta(new SiteMeta());
        if (content.getSeo() == null) content.setSeo(new SiteSeo());
        if (content.getHeader() == null) content.setHeader(new HeaderSettings());
        if (content.getHeader().getNav() == null) content.getHeader().setNav(new ArrayList<>());
        if (content.getFooter() == null) content.setFooter(new FooterSettings());
        if (content.getFooter().getLinks() == null) content.getFooter().setLinks(new ArrayList<>());
        if (content.getDesign() == null) content.setDesign(new DesignTokens());
        if (content.getDesign().getColors() == null) content.getDesign().setColors(new DesignTokens.Colors());
        if (content.getDesign().getTypography() == null) content.getDesign().setTypography(new DesignTokens.Typography());
        if (content.getDesign().getLayout() == null) content.getDesign().setLayout(new DesignTokens.Layout());
        if (content.getSections() == null) content.setSections(new ArrayList<>());
        content.getSections().removeIf(s -> s == null);
        for (SiteSection s : content.getSections()) {
            factory.ensurePayload(s);
        }
        return content;
    }

    private <T> T deepCopy(T value, Class<T> type) {
        String json = objectMapper.writeValueAsString(value);
        return objectMapper.readValue(json, type);
    }
}
