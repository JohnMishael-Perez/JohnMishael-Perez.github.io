package com.portfolio.grcportfolio.service;

import com.portfolio.grcportfolio.dto.CaseStudyView;
import com.portfolio.grcportfolio.model.site.MediaItem;
import com.portfolio.grcportfolio.model.site.SiteContent;
import com.portfolio.grcportfolio.store.MediaLibraryStore;
import java.time.Year;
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

    public SitePageService(CaseStudyService caseStudyService, MediaLibraryStore mediaStore) {
        this.caseStudyService = caseStudyService;
        this.mediaStore = mediaStore;
    }

    public void populate(Model model, SiteContent site, String themeHref, boolean localAdminLink) {
        List<CaseStudyView> featured = caseStudyService.findPublishedFeatured();
        List<CaseStudyView> projects = featured.isEmpty()
                ? caseStudyService.findPublishedAll()
                : featured;

        Map<String, String> mediaUrls = new HashMap<>();
        for (MediaItem item : mediaStore.list()) {
            mediaUrls.put(item.getId(), "/media/" + item.getFileName());
        }

        model.addAttribute("site", site);
        model.addAttribute("projects", projects);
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
}
