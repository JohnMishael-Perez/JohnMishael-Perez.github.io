package com.portfolio.grcportfolio.controller;

import com.portfolio.grcportfolio.dto.CaseStudyForm;
import com.portfolio.grcportfolio.dto.CaseStudyView;
import com.portfolio.grcportfolio.exception.ProjectNotFoundException;
import com.portfolio.grcportfolio.model.CaseStudyStatus;
import com.portfolio.grcportfolio.service.AdminCredentialService;
import com.portfolio.grcportfolio.service.CaseStudyService;
import com.portfolio.grcportfolio.service.SiteContentService;
import jakarta.validation.Valid;
import java.io.IOException;
import java.security.Principal;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import org.springframework.beans.propertyeditors.StringTrimmerEditor;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final CaseStudyService caseStudyService;
    private final SiteContentService siteContentService;
    private final AdminCredentialService adminCredentials;

    public AdminController(CaseStudyService caseStudyService, SiteContentService siteContentService,
                           AdminCredentialService adminCredentials) {
        this.caseStudyService = caseStudyService;
        this.siteContentService = siteContentService;
        this.adminCredentials = adminCredentials;
    }

    /**
     * Trims leading/trailing whitespace on pasted values before validation.
     * Blank strings become null, so required-field constraints still trigger.
     */
    @InitBinder("caseStudyForm")
    public void trimFormStrings(WebDataBinder binder) {
        binder.registerCustomEditor(String.class, new StringTrimmerEditor(true));
    }

    /**
     * Lists bundled static images so the editor can offer a picker (datalist).
     * Purely informational; the server-side @Pattern on coverImage remains
     * the source of truth for what is accepted.
     */
    private List<String> availableImages() {
        try {
            Resource[] resources = new PathMatchingResourcePatternResolver()
                    .getResources("classpath*:static/images/*");
            return Arrays.stream(resources)
                    .map(Resource::getFilename)
                    .filter(Objects::nonNull)
                    .sorted()
                    .map(name -> "/images/" + name)
                    .toList();
        } catch (IOException e) {
            return List.of();
        }
    }

    @GetMapping("/login")
    public String login(Principal principal, Model model) {
        if (principal != null) return "redirect:/admin/dashboard";
        if (!adminCredentials.isConfigured()) return "redirect:/admin/setup";
        model.addAttribute("setupAvailable", adminCredentials.isSetupAvailable());
        return "admin/login";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("stats", caseStudyService.stats());
        model.addAttribute("recentProjects", caseStudyService.findRecent(5));
        model.addAttribute("siteDraftMeta", siteContentService.getDraft().getMeta());
        model.addAttribute("sitePublishedMeta", siteContentService.getPublished().getMeta());
        model.addAttribute("siteDirty", siteContentService.isDirty());
        return "admin/dashboard";
    }

    @GetMapping("/content")
    public String content(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String q,
            Model model
    ) {
        model.addAttribute("projects", caseStudyService.findAllForAdmin(status, q));
        model.addAttribute("statusFilter", status == null ? "" : status);
        model.addAttribute("queryFilter", q == null ? "" : q);
        return "admin/content";
    }

    @GetMapping("/project-editor")
    public String newEditor(Model model) {
        model.addAttribute("caseStudyForm", new CaseStudyForm());
        model.addAttribute("availableImages", availableImages());
        return "admin/project-editor";
    }

    @GetMapping("/project-editor/{id}")
    public String edit(@PathVariable Long id, Model model) {
        CaseStudyForm form = caseStudyService.findFormById(id)
                .orElseThrow(() -> new ProjectNotFoundException(String.valueOf(id)));
        CaseStudyView view = caseStudyService.findViewById(id).orElse(null);
        model.addAttribute("caseStudyForm", form);
        model.addAttribute("availableImages", availableImages());
        model.addAttribute("currentStatus", view == null ? null : view.status());
        model.addAttribute("currentUpdatedAt", view == null ? null : view.updatedAt());
        return "admin/project-editor";
    }

    @PostMapping("/project-editor")
    public String save(
            @Valid @ModelAttribute("caseStudyForm") CaseStudyForm form,
            BindingResult result,
            @RequestParam(required = false) String action,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (result.hasErrors()) {
            model.addAttribute("caseStudyForm", form);
            model.addAttribute("availableImages", availableImages());
            return "admin/project-editor";
        }

        CaseStudyStatus forceStatus = null;
        if ("publish".equals(action)) forceStatus = CaseStudyStatus.PUBLISHED;
        else if ("unpublish".equals(action)) forceStatus = CaseStudyStatus.DRAFT;

        CaseStudyView saved = caseStudyService.saveForm(form, forceStatus);

        String msg;
        if (forceStatus == CaseStudyStatus.PUBLISHED) msg = "Saved and published.";
        else if (forceStatus == CaseStudyStatus.DRAFT) msg = "Saved and unpublished.";
        else msg = "Saved.";

        redirectAttributes.addFlashAttribute("success", msg);
        return "redirect:/admin/project-editor/" + saved.id();
    }

    @PostMapping("/project-editor/{id}/publish")
    public String publish(@PathVariable Long id, RedirectAttributes ra) {
        caseStudyService.publish(id);
        ra.addFlashAttribute("success", "Project published.");
        return "redirect:/admin/content";
    }

    @PostMapping("/project-editor/{id}/unpublish")
    public String unpublish(@PathVariable Long id, RedirectAttributes ra) {
        caseStudyService.unpublish(id);
        ra.addFlashAttribute("success", "Project unpublished.");
        return "redirect:/admin/content";
    }

    @PostMapping("/project-editor/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        caseStudyService.delete(id);
        ra.addFlashAttribute("success", "Project deleted.");
        return "redirect:/admin/content";
    }
}