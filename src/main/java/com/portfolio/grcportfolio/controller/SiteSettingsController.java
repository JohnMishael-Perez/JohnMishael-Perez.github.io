package com.portfolio.grcportfolio.controller;

import com.portfolio.grcportfolio.model.site.DesignTokens;
import com.portfolio.grcportfolio.model.site.HeaderSettings;
import com.portfolio.grcportfolio.model.site.SiteSeo;
import com.portfolio.grcportfolio.service.AccessibilityWarnings;
import com.portfolio.grcportfolio.service.SiteContentService;
import com.portfolio.grcportfolio.store.MediaLibraryStore;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Global design settings, navigation editor and SEO settings (draft only). */
@Controller
@RequestMapping("/admin")
public class SiteSettingsController {

    private static final List<String> PRESETS = List.of("editorial", "minimal", "spacious", "compact");

    private final SiteContentService service;
    private final MediaLibraryStore mediaStore;
    private final AccessibilityWarnings warnings;

    public SiteSettingsController(SiteContentService service, MediaLibraryStore mediaStore,
                                  AccessibilityWarnings warnings) {
        this.service = service;
        this.mediaStore = mediaStore;
        this.warnings = warnings;
    }

    @GetMapping("/design")
    public String design(Model model) {
        model.addAttribute("design", service.getDraft().getDesign());
        model.addAttribute("warnings", warnings.warnings(service.getDraft()));
        model.addAttribute("presets", PRESETS);
        model.addAttribute("fonts", List.of("Anton", "Inter", "Source Code Pro"));
        return "admin/design";
    }

    @PostMapping("/design")
    public String saveDesign(@ModelAttribute("design") DesignTokens design,
                             Model model, RedirectAttributes ra) {
        List<String> errors = service.saveDesign(design);
        if (!errors.isEmpty()) {
            model.addAttribute("design", design);
            model.addAttribute("errors", errors);
            model.addAttribute("warnings", warnings.warnings(service.getDraft()));
            model.addAttribute("presets", PRESETS);
            model.addAttribute("fonts", List.of("Anton", "Inter", "Source Code Pro"));
            return "admin/design";
        }
        ra.addFlashAttribute("success", "Design settings saved to draft.");
        return "redirect:/admin/design";
    }

    @PostMapping("/design/preset")
    public String applyPreset(@RequestParam String preset, RedirectAttributes ra) {
        String name = PRESETS.contains(preset) ? preset : "editorial";
        service.applyPreset(name);
        ra.addFlashAttribute("success", "Preset applied to draft: " + name);
        return "redirect:/admin/design";
    }

    @PostMapping("/design/reset")
    public String resetDesign(RedirectAttributes ra) {
        service.applyPreset("editorial");
        ra.addFlashAttribute("success", "Design reset to the default tokens.");
        return "redirect:/admin/design";
    }

    @GetMapping("/navigation")
    public String navigation(Model model) {
        model.addAttribute("headerForm", service.getDraft().getHeader());
        model.addAttribute("sections", service.getDraft().getSections());
        model.addAttribute("mediaItems", mediaStore.list());
        return "admin/navigation";
    }

    @PostMapping("/navigation")
    public String saveNavigation(@ModelAttribute("headerForm") HeaderSettings header,
                                 Model model, RedirectAttributes ra) {
        List<String> errors = service.saveHeader(header);
        if (!errors.isEmpty()) {
            model.addAttribute("headerForm", header);
            model.addAttribute("errors", errors);
            model.addAttribute("sections", service.getDraft().getSections());
            model.addAttribute("mediaItems", mediaStore.list());
            return "admin/navigation";
        }
        ra.addFlashAttribute("success", "Header and navigation saved to draft.");
        return "redirect:/admin/navigation";
    }

    @GetMapping("/seo")
    public String seo(Model model) {
        model.addAttribute("seoForm", service.getDraft().getSeo());
        model.addAttribute("mediaItems", mediaStore.list());
        return "admin/seo";
    }

    @PostMapping("/seo")
    public String saveSeo(@ModelAttribute("seoForm") SiteSeo seo,
                          Model model, RedirectAttributes ra) {
        List<String> errors = service.saveSeo(seo);
        if (!errors.isEmpty()) {
            model.addAttribute("seoForm", seo);
            model.addAttribute("errors", errors);
            model.addAttribute("mediaItems", mediaStore.list());
            return "admin/seo";
        }
        ra.addFlashAttribute("success", "SEO settings saved to draft.");
        return "redirect:/admin/seo";
    }
}
