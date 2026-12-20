package com.portfolio.grcportfolio;

import com.portfolio.grcportfolio.model.CaseStudyData;
import com.portfolio.grcportfolio.model.CaseStudyStatus;
import com.portfolio.grcportfolio.store.FileCaseStudyStore;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AdminCmsIntegrationTest {

    private static final String TEST_ONLY_USERNAME = "test-admin";
    private static final String TEST_ONLY_PASSWORD = "test-only-" + UUID.randomUUID();
    private static final String TEST_ONLY_PASSWORD_HASH =
            new BCryptPasswordEncoder().encode(TEST_ONLY_PASSWORD);

    private static final Path DATA_DIR = createDataDir();

    private static Path createDataDir() {
        try { return Files.createTempDirectory("grcportfolio-admin-test-data-"); }
        catch (Exception e) { throw new RuntimeException(e); }
    }

    @DynamicPropertySource
    static void dynamicProperties(DynamicPropertyRegistry registry) {
        registry.add("app.admin.username", () -> TEST_ONLY_USERNAME);
        registry.add("app.admin.password-hash", () -> TEST_ONLY_PASSWORD_HASH);
        registry.add("app.data.dir", () -> DATA_DIR.toString());
        registry.add("app.admin.data-dir", () -> DATA_DIR.resolve("admin").toString());
        registry.add("app.site.data-dir", () -> DATA_DIR.resolve("site-content").toString());
        registry.add("app.media.dir", () -> DATA_DIR.resolve("site-assets").toString());
    }

    @Autowired MockMvc mvc;
    @Autowired FileCaseStudyStore store;

    private CaseStudyData existing(String slug, CaseStudyStatus status) {
        CaseStudyData d = new CaseStudyData();
        d.setSlug(slug);
        d.setTitle("Existing");
        d.setSummary("S");
        d.setDriveUrl("https://drive.google.com/drive/folders/test");
        d.setStatus(status);
        return d;
    }

    @Test
    void dashboardRequiresAuth() throws Exception {
        mvc.perform(get("/admin/dashboard")).andExpect(status().is3xxRedirection());
    }

    @Test
    void contentRequiresAuth() throws Exception {
        mvc.perform(get("/admin/content")).andExpect(status().is3xxRedirection());
    }

    @Test
    void adminCanViewDashboard() throws Exception {
        mvc.perform(get("/admin/dashboard").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk());
    }

    @Test
    void adminCanCreateProject() throws Exception {
        mvc.perform(post("/admin/project-editor")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .param("title", "New Test Case")
                        .param("summary", "Short summary")
                        .param("driveUrl", "https://drive.google.com/drive/folders/test123")
                        .param("displayOrder", "0"))
                .andExpect(status().is3xxRedirection());

        assertThat(store.findBySlug("new-test-case")).isPresent();
    }

    @Test
    void adminCanPublishByAction() throws Exception {
        mvc.perform(post("/admin/project-editor")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .param("title", "Publish Test")
                        .param("summary", "Sum")
                        .param("driveUrl", "https://drive.google.com/drive/folders/test123")
                        .param("displayOrder", "0")
                        .param("action", "publish"))
                .andExpect(status().is3xxRedirection());

        CaseStudyData found = store.findBySlug("publish-test").orElseThrow();
        assertThat(found.getStatus()).isEqualTo(CaseStudyStatus.PUBLISHED);
        assertThat(found.getPublishedAt()).isNotNull();
    }

    @Test
    void adminCanUnpublish() throws Exception {
        CaseStudyData saved = store.save(existing("unpub-test", CaseStudyStatus.PUBLISHED));

        mvc.perform(post("/admin/project-editor/" + saved.getId() + "/unpublish")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection());

        assertThat(store.findBySlug("unpub-test").orElseThrow().getStatus())
                .isEqualTo(CaseStudyStatus.DRAFT);
    }

    @Test
    void adminCanDelete() throws Exception {
        CaseStudyData saved = store.save(existing("delete-test", CaseStudyStatus.DRAFT));

        mvc.perform(post("/admin/project-editor/" + saved.getId() + "/delete")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection());

        assertThat(store.findBySlug("delete-test")).isEmpty();
    }

    @Test
    void invalidInputIsRejected() throws Exception {
        mvc.perform(post("/admin/project-editor")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .param("title", "")
                        .param("summary", "")
                        .param("driveUrl", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/project-editor"));
    }

    @Test
    void invalidDriveUrlIsRejected() throws Exception {
        mvc.perform(post("/admin/project-editor")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .param("title", "Bad Link Project")
                        .param("summary", "Sum")
                        .param("driveUrl", "https://example.com/not-drive")
                        .param("displayOrder", "0"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/project-editor"));

        assertThat(store.findBySlug("bad-link-project")).isEmpty();
    }

    @Test
    void csrfRequiredForAdminPost() throws Exception {
        mvc.perform(post("/admin/project-editor")
                        .with(user("admin").roles("ADMIN"))
                        .param("title", "No CSRF")
                        .param("summary", "Sum")
                        .param("driveUrl", "https://drive.google.com/drive/folders/test123"))
                .andExpect(status().isForbidden());
    }

    @Test
    void driveFolderFileDocsSheetSlidesLinksAreAccepted() throws Exception {
        String[][] cases = {
                {"Docs Link Project", "https://docs.google.com/document/d/abc123XYZ/edit"},
                {"Sheet Link Project", "https://docs.google.com/spreadsheets/d/abc123XYZ/edit"},
                {"Slides Link Project", "https://docs.google.com/presentation/d/abc123XYZ/edit"},
                {"Drive File Project", "https://drive.google.com/file/d/abc123XYZ/view"}
        };
        for (String[] c : cases) {
            mvc.perform(post("/admin/project-editor")
                            .with(user("admin").roles("ADMIN"))
                            .with(csrf())
                            .param("title", c[0])
                            .param("summary", "Sum")
                            .param("driveUrl", c[1])
                            .param("displayOrder", "0"))
                    .andExpect(status().is3xxRedirection());
        }

        assertThat(store.findAll())
                .extracting(CaseStudyData::getDriveUrl)
                .contains(
                        "https://docs.google.com/document/d/abc123XYZ/edit",
                        "https://docs.google.com/spreadsheets/d/abc123XYZ/edit",
                        "https://docs.google.com/presentation/d/abc123XYZ/edit",
                        "https://drive.google.com/file/d/abc123XYZ/view");
    }

    @Test
    void unsafeOrNonDriveUrlsAreRejected() throws Exception {
        String[] badUrls = {
                "javascript:alert(1)",
                "http://drive.google.com/drive/folders/test123",
                "https://drive.google.com.evil.example/drive/folders/test123",
                "https://example.com/not-drive"
        };
        for (String bad : badUrls) {
            mvc.perform(post("/admin/project-editor")
                            .with(user("admin").roles("ADMIN"))
                            .with(csrf())
                            .param("title", "Unsafe Url Project")
                            .param("summary", "Sum")
                            .param("driveUrl", bad)
                            .param("displayOrder", "0"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("admin/project-editor"));
        }
        assertThat(store.findBySlug("unsafe-url-project")).isEmpty();
    }

    @Test
    void plainSaveWithoutActionKeepsNewCardAsDraft() throws Exception {
        mvc.perform(post("/admin/project-editor")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .param("title", "Plain Save Draft")
                        .param("summary", "Sum")
                        .param("driveUrl", "https://drive.google.com/drive/folders/plain123")
                        .param("displayOrder", "0"))
                .andExpect(status().is3xxRedirection());

        assertThat(store.findBySlug("plain-save-draft").orElseThrow().getStatus())
                .isEqualTo(CaseStudyStatus.DRAFT);
    }

    @Test
    void editingExistingCardUpdatesFieldsAndKeepsSlugAndStatus() throws Exception {
        CaseStudyData saved = store.save(existing("edit-target", CaseStudyStatus.PUBLISHED));

        mvc.perform(post("/admin/project-editor")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .param("id", String.valueOf(saved.getId()))
                        .param("title", "Edited Title")
                        .param("summary", "Edited summary")
                        .param("driveUrl", "https://drive.google.com/drive/folders/edited123")
                        .param("displayOrder", "3"))
                .andExpect(status().is3xxRedirection());

        CaseStudyData edited = store.findBySlug("edit-target").orElseThrow();
        assertThat(edited.getTitle()).isEqualTo("Edited Title");
        assertThat(edited.getSummary()).isEqualTo("Edited summary");
        assertThat(edited.getDisplayOrder()).isEqualTo(3);
        assertThat(edited.getStatus()).isEqualTo(CaseStudyStatus.PUBLISHED);
    }

    @Test
    void coverImagePathTraversalIsRejected() throws Exception {
        mvc.perform(post("/admin/project-editor")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .param("title", "Traversal Project")
                        .param("summary", "Sum")
                        .param("driveUrl", "https://drive.google.com/drive/folders/trav123")
                        .param("coverImage", "/images/../secrets")
                        .param("displayOrder", "0"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/project-editor"));

        assertThat(store.findBySlug("traversal-project")).isEmpty();
    }

    @Test
    void pastedValuesAreTrimmedBeforeSaving() throws Exception {
        mvc.perform(post("/admin/project-editor")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .param("title", "  Trimmed Project  ")
                        .param("summary", "Sum")
                        .param("driveUrl", "  https://drive.google.com/drive/folders/trim123  ")
                        .param("displayOrder", "0"))
                .andExpect(status().is3xxRedirection());

        CaseStudyData saved = store.findBySlug("trimmed-project").orElseThrow();
        assertThat(saved.getTitle()).isEqualTo("Trimmed Project");
        assertThat(saved.getDriveUrl()).isEqualTo("https://drive.google.com/drive/folders/trim123");
    }

    @Test
    void invalidSubmissionPreservesEnteredTitle() throws Exception {
        mvc.perform(post("/admin/project-editor")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .param("title", "Keep This Title")
                        .param("summary", "Sum")
                        .param("driveUrl", "not-a-drive-link")
                        .param("displayOrder", "0"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/project-editor"))
                .andExpect(content().string(containsString("Keep This Title")));
    }

    @Test
    void editorShowsPreviewImageOptionsStatusAndCspSafeConfirm() throws Exception {
        CaseStudyData saved = store.save(existing("editor-ui-test", CaseStudyStatus.DRAFT));

        mvc.perform(get("/admin/project-editor/" + saved.getId()).with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("card-preview")))
                .andExpect(content().string(containsString("LIVE CARD PREVIEW")))
                .andExpect(content().string(containsString("cover-image-options")))
                .andExpect(content().string(containsString("/images/risk-register-simple.jpg")))
                .andExpect(content().string(containsString("data-confirm")))
                .andExpect(content().string(containsString("sharing permissions")))
                .andExpect(content().string(not(containsString("onsubmit="))));

        mvc.perform(get("/admin/content").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("data-confirm")))
                .andExpect(content().string(not(containsString("onsubmit="))));
    }
}