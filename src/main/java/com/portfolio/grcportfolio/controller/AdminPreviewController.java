package com.portfolio.grcportfolio.controller;

import com.portfolio.grcportfolio.model.site.SiteContent;
import com.portfolio.grcportfolio.service.SiteContentService;
import com.portfolio.grcportfolio.service.SitePageService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Authenticated live preview of the DRAFT website content. Rendered inside
 * the Website Builder iframe and from the "Live Preview" navigation entry.
 * Draft content is never exposed publicly — this route sits under /admin/**.
 */
@Controller
public class AdminPreviewController {

    private final SiteContentService siteContentService;
    private final SitePageService sitePageService;

    public AdminPreviewController(SiteContentService siteContentService, SitePageService sitePageService) {
        this.siteContentService = siteContentService;
        this.sitePageService = sitePageService;
    }

    @GetMapping("/admin/preview")
    public String preview(Model model) {
        SiteContent draft = siteContentService.getDraft();
        sitePageService.populate(model, draft, "/admin/preview/theme.css", false);
        return "index";
    }
}
