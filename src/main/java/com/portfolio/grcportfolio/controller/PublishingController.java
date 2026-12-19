package com.portfolio.grcportfolio.controller;

import com.portfolio.grcportfolio.model.site.SiteContent;
import com.portfolio.grcportfolio.service.AccessibilityWarnings;
import com.portfolio.grcportfolio.service.SiteContentService;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Publishing status, publish/revert, revision history and local data backups. */
@Controller
@RequestMapping("/admin")
public class PublishingController {

    private static final DateTimeFormatter BACKUP_STAMP = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");

    private final SiteContentService service;
    private final AccessibilityWarnings warnings;
    private final String caseStudiesDir;
    private final String siteContentDir;
    private final String mediaDir;

    public PublishingController(
            SiteContentService service,
            AccessibilityWarnings warnings,
            @Value("${app.data.dir:./data/case-studies}") String caseStudiesDir,
            @Value("${app.site.data-dir:./data/site-content}") String siteContentDir,
            @Value("${app.media.dir:./data/site-assets}") String mediaDir) {
        this.service = service;
        this.warnings = warnings;
        this.caseStudiesDir = caseStudiesDir;
        this.siteContentDir = siteContentDir;
        this.mediaDir = mediaDir;
    }

    @GetMapping("/publishing")
    public String status(Model model) {
        SiteContent draft = service.getDraft();
        SiteContent published = service.getPublished();
        model.addAttribute("draftMeta", draft.getMeta());
        model.addAttribute("publishedMeta", published.getMeta());
        model.addAttribute("dirty", service.isDirty());
        model.addAttribute("warnings", warnings.warnings(draft));
        model.addAttribute("revisionCount", service.revisions().size());
        model.addAttribute("sectionCount", draft.getSections().size());
        return "admin/publishing";
    }

    @PostMapping("/publishing/publish")
    public String publish(RedirectAttributes ra) {
        List<String> errors = service.publish();
        if (!errors.isEmpty()) {
            ra.addFlashAttribute("error", "Publish blocked — fix these first: " + String.join(" ", errors));
            return "redirect:/admin/publishing";
        }
        ra.addFlashAttribute("success", "Website published. Draft and published content now match.");
        return "redirect:/admin/publishing";
    }

    @PostMapping("/publishing/revert")
    public String revert(RedirectAttributes ra) {
        service.revertDraftToPublished();
        ra.addFlashAttribute("success", "Draft reverted to the published version.");
        return "redirect:/admin/publishing";
    }

    @GetMapping("/revisions")
    public String revisions(Model model) {
        model.addAttribute("revisions", service.revisions());
        return "admin/revisions";
    }

    @PostMapping("/revisions/restore")
    public String restore(@RequestParam String fileName, RedirectAttributes ra) {
        List<String> errors;
        try {
            errors = service.restoreRevision(fileName);
        } catch (IllegalArgumentException e) {
            errors = List.of("Invalid revision file name.");
        }
        if (!errors.isEmpty()) {
            ra.addFlashAttribute("error", String.join(" ", errors));
            return "redirect:/admin/revisions";
        }
        ra.addFlashAttribute("success",
                "Revision restored into the draft. Preview it, then publish when ready.");
        return "redirect:/admin/builder";
    }

    // ---- backup & restore ------------------------------------------------

    @GetMapping("/backup")
    public String backup(Model model) {
        model.addAttribute("backups", listBackups());
        return "admin/backup";
    }

    @PostMapping("/backup/create")
    public String createBackup(RedirectAttributes ra) {
        try {
            String relative = createBackupNow();
            ra.addFlashAttribute("success", "Backup created: " + relative);
        } catch (IOException e) {
            ra.addFlashAttribute("error", "Backup failed: " + e.getMessage());
        }
        return "redirect:/admin/backup";
    }

    private List<String> listBackups() {
        List<String> out = new ArrayList<>();
        Path root = Path.of("backups");
        if (!Files.isDirectory(root)) return out;
        try (Stream<Path> dirs = Files.list(root)) {
            dirs.filter(Files::isDirectory)
                    .sorted((a, b) -> b.getFileName().toString().compareTo(a.getFileName().toString()))
                    .forEach(dir -> {
                        try (Stream<Path> files = Files.walk(dir)) {
                            long count = files.filter(Files::isRegularFile).count();
                            out.add(dir.getFileName() + " (" + count + " files)");
                        } catch (IOException ignored) {
                            out.add(dir.getFileName().toString());
                        }
                    });
        } catch (IOException ignored) {
            // listing is best-effort
        }
        return out;
    }

    private String createBackupNow() throws IOException {
        String stamp = LocalDateTime.now().format(BACKUP_STAMP);
        Path destination = Path.of("backups", "data-" + stamp).toAbsolutePath().normalize();
        Files.createDirectories(destination);
        copyDir(Path.of(caseStudiesDir), destination.resolve("case-studies"));
        copyDir(Path.of(siteContentDir), destination.resolve("site-content"));
        copyDir(Path.of(mediaDir), destination.resolve("site-assets"));
        return "backups/data-" + stamp;
    }

    private void copyDir(Path source, Path target) throws IOException {
        if (!Files.isDirectory(source)) return;
        Files.createDirectories(target);
        try (Stream<Path> walk = Files.walk(source)) {
            for (Path path : walk.toList()) {
                Path dest = target.resolve(source.relativize(path).toString());
                if (Files.isDirectory(path)) {
                    Files.createDirectories(dest);
                } else {
                    if (dest.getParent() != null) Files.createDirectories(dest.getParent());
                    Files.copy(path, dest, StandardCopyOption.REPLACE_EXISTING);
                }
            }
        }
    }
}
