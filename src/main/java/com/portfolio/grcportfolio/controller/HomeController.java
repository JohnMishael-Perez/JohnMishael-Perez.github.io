package com.portfolio.grcportfolio.controller;

import com.portfolio.grcportfolio.model.site.SiteContent;
import com.portfolio.grcportfolio.service.SiteContentService;
import com.portfolio.grcportfolio.service.SitePageService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final SiteContentService siteContentService;
    private final SitePageService sitePageService;

    public HomeController(SiteContentService siteContentService, SitePageService sitePageService) {
        this.siteContentService = siteContentService;
        this.sitePageService = sitePageService;
    }

    /** Public homepage: always renders the PUBLISHED website content only. */
    @GetMapping("/")
    public String home(Model model) {
        SiteContent published = siteContentService.getPublished();
        sitePageService.populate(model, published, "/css/theme.css", true);
        return "index";
    }
}