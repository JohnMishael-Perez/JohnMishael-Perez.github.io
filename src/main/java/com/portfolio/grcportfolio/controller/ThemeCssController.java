package com.portfolio.grcportfolio.controller;

import com.portfolio.grcportfolio.service.SiteContentService;
import com.portfolio.grcportfolio.service.ThemeCssRenderer;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * Serves the design tokens as a same-origin stylesheet of CSS custom
 * properties. Public = published tokens; /admin/preview/theme.css = draft
 * tokens for the authenticated preview iframe. This keeps the strict CSP
 * (style-src 'self') intact — no inline style blocks are ever emitted.
 */
@Controller
public class ThemeCssController {

    private final SiteContentService siteContentService;
    private final ThemeCssRenderer renderer;

    public ThemeCssController(SiteContentService siteContentService, ThemeCssRenderer renderer) {
        this.siteContentService = siteContentService;
        this.renderer = renderer;
    }

    @GetMapping(value = "/css/theme.css", produces = "text/css")
    @ResponseBody
    public ResponseEntity<String> publicTheme() {
        return cssResponse(renderer.render(siteContentService.getPublished().getDesign()));
    }

    @GetMapping(value = "/admin/preview/theme.css", produces = "text/css")
    @ResponseBody
    public ResponseEntity<String> previewTheme() {
        return cssResponse(renderer.render(siteContentService.getDraft().getDesign()));
    }

    private ResponseEntity<String> cssResponse(String css) {
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("text/css;charset=UTF-8"))
                .cacheControl(CacheControl.noStore())
                .body(css);
    }
}
