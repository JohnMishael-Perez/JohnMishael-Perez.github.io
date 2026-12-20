package com.portfolio.grcportfolio.service;

import com.portfolio.grcportfolio.dto.CaseStudyView;
import com.portfolio.grcportfolio.model.site.MediaItem;
import com.portfolio.grcportfolio.model.site.SiteContent;
import com.portfolio.grcportfolio.model.site.SiteSectionType;
import com.portfolio.grcportfolio.store.MediaLibraryStore;
import java.time.Year;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;

/**
 * Builds the model for the shared public homepage template. Used by the
 * public "/" controller (published content) and the authenticated draft
 * preview controller (/admin/preview).
 */
@Service
public class SitePageService {

    private final CaseStudyService caseStudyService;
    private final MediaLibraryStore mediaStore;
    private final TextFormatter textFormatter;

    public SitePageService(CaseStudyService caseStudyService, MediaLibraryStore mediaStore,
                           TextFormatter textFormatter) {
        this.caseStudyService = caseStudyService;
        this.mediaStore = mediaStore;
        this.textFormatter = textFormatter;
    }

    public void populate(Model model, SiteContent site, String themeHref, boolean localAdminLink) {
        List<CaseStudyView> projects = orderedProjects(site);

        Map<String, String> mediaUrls = new HashMap<>();
        for (MediaItem item : mediaStore.list()) {
            mediaUrls.put(item.getId(), "/media/" + item.getFileName());
        }

        model.addAttribute("site", site);
        model.addAttribute("projects", projects);
        // Body-text formatter: preserves line breaks, "- " bullets and "1. " numbered lists.
        model.addAttribute("fmt", textFormatter);
        model.addAttribute("themeHref", themeHref);
        model.addAttribute("localAdminLink", localAdminLink);
        model.addAttribute("mediaUrls", mediaUrls);
        model.addAttribute("currentYear", String.valueOf(Year.now().getValue()));

        String title = site.getSeo() == null ? null : site.getSeo().getTitle();
        model.addAttribute("pageTitle",
                title == null || title.isBlank() ? "GRC Analyst Portfolio" : title);
        String description = site.getSeo() == null ? null : site.getSeo().getDescription();
        model.addAttribute("seoDescription", description == null ? "" : description);
        String imageAssetId = site.getSeo() == null ? null : site.getSeo().getImageAssetId();
        model.addAttribute("seoImageUrl", imageAssetId == null ? "" : mediaUrls.getOrDefault(imageAssetId, ""));
    }

    /**
     * Published project cards in homepage order: the Projects section's
     * owner-chosen order first, then any remaining cards in CMS order.
     */
    public List<CaseStudyView> orderedProjects(SiteContent site) {
        List<CaseStudyView> featured = caseStudyService.findPublishedFeatured();
        List<CaseStudyView> projects = featured.isEmpty()
                ? caseStudyService.findPublishedAll()
                : featured;
        return applyProjectOrder(site, projects);
    }

    private List<CaseStudyView> applyProjectOrder(SiteContent site, List<CaseStudyView> projects) {
        if (site == null || site.getSections() == null) return projects;
        List<String> order = site.getSections().stream()
                .filter(s -> s != null && s.getType() == SiteSectionType.PROJECTS && s.getProjects() != null)
                .findFirst()
                .map(s -> s.getProjects().getProjectOrder())
                .orElse(null);
        if (order == null || order.isEmpty()) return projects;
        List<CaseStudyView> ordered = new ArrayList<>();
        for (String id : order) {
            if (id == null) continue;
            for (CaseStudyView v : projects) {
                if (v.id() != null && id.equals(String.valueOf(v.id())) && !ordered.contains(v)) {
                    ordered.add(v);
                }
            }
        }
        for (CaseStudyView v : projects) {
            if (!ordered.contains(v)) ordered.add(v);
        }
        return ordered;
    }
}
