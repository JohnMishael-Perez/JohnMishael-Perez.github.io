package com.portfolio.grcportfolio.controller;

import com.portfolio.grcportfolio.model.site.MediaItem;
import com.portfolio.grcportfolio.service.MediaService;
import com.portfolio.grcportfolio.store.MediaLibraryStore;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Media Library: upload, alt text, reference-aware delete. All routes auth + CSRF. */
@Controller
@RequestMapping("/admin/media")
public class MediaController {

    private final MediaService mediaService;
    private final MediaLibraryStore store;

    public MediaController(MediaService mediaService, MediaLibraryStore store) {
        this.mediaService = mediaService;
        this.store = store;
    }

    @GetMapping
    public String library(@RequestParam(required = false) String q, Model model) {
        List<MediaItem> items = store.list();
        if (q != null && !q.isBlank()) {
            String needle = q.trim().toLowerCase();
            items = items.stream()
                    .filter(m -> contains(m.getOriginalName(), needle)
                            || contains(m.getFileName(), needle)
                            || contains(m.getAlt(), needle))
                    .toList();
        }
        Set<String> referenced = new HashSet<>();
        for (MediaItem item : store.list()) {
            if (!mediaService.findReferences(item.getId()).isEmpty()) {
                referenced.add(item.getId());
            }
        }
        model.addAttribute("items", items);
        model.addAttribute("query", q == null ? "" : q);
        model.addAttribute("referencedIds", referenced);
        return "admin/media";
    }

    private boolean contains(String value, String needle) {
        return value != null && value.toLowerCase().contains(needle);
    }

    @PostMapping("/upload")
    public String upload(@RequestParam("file") MultipartFile file,
                         @RequestParam(required = false) String alt,
                         RedirectAttributes ra) {
        try {
            MediaItem item = mediaService.upload(file, alt);
            ra.addFlashAttribute("success", "Image uploaded: " + item.getFileName());
        } catch (MediaService.MediaValidationException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/media";
    }

    @PostMapping("/{id}/alt")
    public String updateAlt(@PathVariable String id,
                            @RequestParam(required = false) String alt,
                            RedirectAttributes ra) {
        try {
            mediaService.updateAlt(id, alt);
            ra.addFlashAttribute("success", "Alt text updated.");
        } catch (MediaService.MediaValidationException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/media";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable String id, RedirectAttributes ra) {
        try {
            mediaService.delete(id);
            ra.addFlashAttribute("success", "Image deleted.");
        } catch (MediaService.MediaInUseException e) {
            ra.addFlashAttribute("error",
                    "This image is still in use and was not deleted. Used by: "
                            + String.join("; ", e.getReferences()));
        } catch (MediaService.MediaValidationException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/media";
    }
}
