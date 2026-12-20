package com.portfolio.grcportfolio.controller;

import com.portfolio.grcportfolio.model.site.SiteContent;
import com.portfolio.grcportfolio.model.site.SiteSection;
import com.portfolio.grcportfolio.model.site.SiteSectionType;
import com.portfolio.grcportfolio.service.SiteContentService;
import com.portfolio.grcportfolio.service.SitePageService;
import com.portfolio.grcportfolio.store.MediaLibraryStore;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Visual Website Builder: left structure list + center live preview iframe
 * (/admin/preview) + right properties panel. Every editing action works on
 * the DRAFT only; the public site changes only after an explicit publish.
 */
@Controller
@RequestMapping("/admin/builder")
public class SiteBuilderController {

    private static final String HEADER_KEY = "__header";
    private static final String FOOTER_KEY = "__footer";

    private final SiteContentService service;
    private final MediaLibraryStore mediaStore;
    private final SitePageService sitePageService;

    public SiteBuilderController(SiteContentService service, MediaLibraryStore mediaStore,
                                 SitePageService sitePageService) {
        this.service = service;
        this.mediaStore = mediaStore;
        this.sitePageService = sitePageService;
    }

    @GetMapping
    public String builder(@RequestParam(required = false) String section, Model model) {
        SiteContent draft = service.getDraft();
        boolean headerSelected = HEADER_KEY.equals(section);
        boolean footerSelected = FOOTER_KEY.equals(section);
        SiteSection selected = service.findSection(draft, section).orElse(null);
        if (!headerSelected && !footerSelected && selected == null && !draft.getSections().isEmpty()) {
            selected = draft.getSections().get(0);
        }
        populate(model, draft, selected, headerSelected, footerSelected);
        return "admin/builder";
    }

    private void populate(Model model, SiteContent draft, SiteSection selected,
                          boolean headerSelected, boolean footerSelected) {
        model.addAttribute("site", draft);
        model.addAttribute("selected", selected);
        model.addAttribute("selectedId", selected == null ? null : selected.getId());
        model.addAttribute("headerSelected", headerSelected);
        model.addAttribute("footerSelected", footerSelected);
        if (!model.containsAttribute("headerForm")) {
            model.addAttribute("headerForm", draft.getHeader());
        }
        if (!model.containsAttribute("footerForm")) {
            model.addAttribute("footerForm", draft.getFooter());
        }
        model.addAttribute("mediaItems", mediaStore.list());
        // Published project cards in the draft's effective order (Projects panel).
        model.addAttribute("orderedProjects", sitePageService.orderedProjects(draft));
        model.addAttribute("addableTypes", Arrays.stream(SiteSectionType.values())
                .filter(SiteSectionType::isAddable).toList());
        model.addAttribute("dirty", service.isDirty());
    }

    private String renderWithErrors(Model model, String id, SiteSection form, List<String> errors) {
        SiteContent draft = service.getDraft();
        populate(model, draft, form, false, false);
        model.addAttribute("selectedId", id);
        model.addAttribute("errors", errors);
        return "admin/builder";
    }

    @PostMapping("/sections/add")
    public String add(@RequestParam SiteSectionType type) {
        String id = service.addSection(type);
        return "redirect:/admin/builder?section=" + id;
    }

    @PostMapping("/sections/{id}/duplicate")
    public String duplicate(@PathVariable String id, RedirectAttributes ra) {
        return service.duplicateSection(id)
                .map(newId -> {
                    ra.addFlashAttribute("success", "Section duplicated. You are editing the copy.");
                    return "redirect:/admin/builder?section=" + newId;
                })
                .orElse("redirect:/admin/builder");
    }

    @PostMapping("/sections/{id}/delete")
    public String delete(@PathVariable String id, RedirectAttributes ra) {
        service.removeSection(id);
        ra.addFlashAttribute("success", "Section removed (its navigation links were cleaned up).");
        return "redirect:/admin/builder";
    }

    @PostMapping("/sections/{id}/toggle")
    public String toggle(@PathVariable String id) {
        service.toggleVisibility(id);
        return "redirect:/admin/builder?section=" + id;
    }

    @PostMapping("/sections/{id}/move")
    public String move(@PathVariable String id, @RequestParam(defaultValue = "up") String dir) {
        service.moveSection(id, "up".equals(dir) ? -1 : 1);
        return "redirect:/admin/builder?section=" + id;
    }

    @PostMapping("/sections/{id}/reorder")
    public String reorder(@PathVariable String id, @RequestParam int index) {
        service.moveSectionTo(id, index);
        return "redirect:/admin/builder?section=" + id;
    }

    @PostMapping("/sections/{id}/rename")
    public String rename(@PathVariable String id, @RequestParam String label, RedirectAttributes ra) {
        if (!service.renameSection(id, label)) {
            ra.addFlashAttribute("error", "Section name cannot be blank.");
        }
        return "redirect:/admin/builder?section=" + id;
    }

    @PostMapping("/sections/{id}")
    public String saveSection(@PathVariable String id,
                              @ModelAttribute("selected") SiteSection form,
                              Model model, RedirectAttributes ra) {
        List<String> errors = service.updateSection(id, form);
        if (!errors.isEmpty()) {
            return renderWithErrors(model, id, form, errors);
        }
        ra.addFlashAttribute("success", "Draft saved.");
        return "redirect:/admin/builder?section=" + id;
    }

    /** Debounced auto-save from builder.js — returns JSON, never publishes. */
    @PostMapping("/sections/{id}/autosave")
    @ResponseBody
    public Map<String, Object> autosave(@PathVariable String id,
                                        @ModelAttribute("selected") SiteSection form) {
        List<String> errors = service.updateSection(id, form);
        Map<String, Object> out = new HashMap<>();
        out.put("ok", errors.isEmpty());
        out.put("errors", errors);
        return out;
    }

    @PostMapping("/header")
    public String saveHeader(@ModelAttribute("headerForm")
                             com.portfolio.grcportfolio.model.site.HeaderSettings header,
                             Model model, RedirectAttributes ra) {
        List<String> errors = service.saveHeader(header);
        if (!errors.isEmpty()) {
            SiteContent draft = service.getDraft();
            populate(model, draft, null, true, false);
            model.addAttribute("headerForm", header);
            model.addAttribute("errors", errors);
            return "admin/builder";
        }
        ra.addFlashAttribute("success", "Header and navigation saved to draft.");
        return "redirect:/admin/builder?section=" + HEADER_KEY;
    }

    @PostMapping("/footer")
    public String saveFooter(@ModelAttribute("footerForm")
                             com.portfolio.grcportfolio.model.site.FooterSettings footer,
                             Model model, RedirectAttributes ra) {
        List<String> errors = service.saveFooter(footer);
        if (!errors.isEmpty()) {
            SiteContent draft = service.getDraft();
            populate(model, draft, null, false, true);
            model.addAttribute("footerForm", footer);
            model.addAttribute("errors", errors);
            return "admin/builder";
        }
        ra.addFlashAttribute("success", "Footer saved to draft.");
        return "redirect:/admin/builder?section=" + FOOTER_KEY;
    }
}
