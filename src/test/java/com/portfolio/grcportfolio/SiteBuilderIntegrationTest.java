package com.portfolio.grcportfolio;

import com.portfolio.grcportfolio.model.CaseStudyData;
import com.portfolio.grcportfolio.model.CaseStudyStatus;
import com.portfolio.grcportfolio.model.site.SiteContent;
import com.portfolio.grcportfolio.model.site.SiteSection;
import com.portfolio.grcportfolio.model.site.SiteSectionType;
import com.portfolio.grcportfolio.service.SiteContentService;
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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SiteBuilderIntegrationTest {

    private static final String TEST_ONLY_PASSWORD_HASH =
            new BCryptPasswordEncoder().encode("test-only-" + UUID.randomUUID());
    private static final Path DATA_DIR = createDataDir();

    private static Path createDataDir() {
        try { return Files.createTempDirectory("grcportfolio-builder-test-data-"); }
        catch (Exception e) { throw new RuntimeException(e); }
    }

    @DynamicPropertySource
    static void dynamicProperties(DynamicPropertyRegistry registry) {
        registry.add("app.admin.username", () -> "test-admin");
        registry.add("app.admin.password-hash", () -> TEST_ONLY_PASSWORD_HASH);
        registry.add("app.data.dir", () -> DATA_DIR.resolve("case-studies").toString());
        registry.add("app.admin.data-dir", () -> DATA_DIR.resolve("admin").toString());
        registry.add("app.site.data-dir", () -> DATA_DIR.resolve("site-content").toString());
        registry.add("app.media.dir", () -> DATA_DIR.resolve("site-assets").toString());
    }

    @Autowired MockMvc mvc;
    @Autowired SiteContentService siteService;
    @Autowired FileCaseStudyStore caseStore;

    @Test
    void builderPagesRequireAuthentication() throws Exception {
        String[] urls = {
                "/admin/builder", "/admin/preview", "/admin/preview/theme.css", "/admin/media",
                "/admin/design", "/admin/publishing", "/admin/revisions", "/admin/backup",
                "/admin/navigation", "/admin/seo"
        };
        for (String url : urls) {
            mvc.perform(get(url)).andExpect(status().is3xxRedirection());
        }
    }

    @Test
    void builderAndPreviewRender() throws Exception {
        mvc.perform(get("/admin/builder").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Website Builder")))
                .andExpect(content().string(containsString("hero.displayLine1")))
                .andExpect(content().string(containsString("preview-frame")))
                // The section form must submit the section name (label) itself
                .andExpect(content().string(containsString("name=\"label\"")))
                // Undo / redo buttons are present in the builder header
                .andExpect(content().string(containsString("data-undo")))
                .andExpect(content().string(containsString("data-redo")));

        mvc.perform(get("/admin/preview").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("GRC ANALYST")));
    }

    @Test
    void everySectionPanelRenders() throws Exception {
        String[][] cases = {
                {"home", "hero.intro"},
                {"projects", "projects.heading"},
                {"skills", "skills.groups[0].name"},
                {"background", "background.cards[0].title"},
                {"contact", "contact.email"},
                {"__header", "nav[0].label"},
                {"__footer", "name=\"brandText\""}
        };
        for (String[] c : cases) {
            mvc.perform(get("/admin/builder?section=" + c[0]).with(user("admin").roles("ADMIN")))
                    .andExpect(status().isOk())
                    .andExpect(content().string(containsString(c[1])));
        }
    }

    @Test
    void previewUsesSameOriginFramingOnly() throws Exception {
        mvc.perform(get("/admin/preview").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Frame-Options", "SAMEORIGIN"))
                .andExpect(header().string("Content-Security-Policy", containsString("frame-ancestors 'self'")))
                .andExpect(header().string("Content-Security-Policy", not(containsString("frame-ancestors 'none'"))));

        mvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Frame-Options", "DENY"))
                .andExpect(header().string("Content-Security-Policy", containsString("frame-ancestors 'none'")));
    }

    @Test
    void adminPagesRender() throws Exception {
        String[][] pages = {
                {"/admin/media", "Media Library"},
                {"/admin/design", "Global Design Settings"},
                {"/admin/publishing", "Publishing Status"},
                {"/admin/revisions", "Revision History"},
                {"/admin/backup", "Backup &amp; Restore"},
                {"/admin/navigation", "Navigation Editor"},
                {"/admin/seo", "SEO &amp; Site Settings"},
                {"/admin/dashboard", "Website Status"}
        };
        for (String[] p : pages) {
            mvc.perform(get(p[0]).with(user("admin").roles("ADMIN")))
                    .andExpect(status().isOk())
                    .andExpect(content().string(containsString(p[1])));
        }
    }

    @Test
    void addEditHidePublishAndRestoreFlow() throws Exception {
        // Add a custom STATS section (draft only)
        mvc.perform(post("/admin/builder/sections/add")
                        .param("type", "STATS")
                        .with(user("admin").roles("ADMIN")).with(csrf()))
                .andExpect(status().is3xxRedirection());
        SiteSection added = siteService.getDraft().getSections().stream()
                .filter(s -> s.getType() == SiteSectionType.STATS)
                .findFirst().orElseThrow();
        String id = added.getId();

        // Edit its fields (draft only; the public homepage must not change)
        mvc.perform(post("/admin/builder/sections/" + id)
                        .param("id", id).param("type", "STATS")
                        .param("label", "Extra Highlights")
                        .param("layout", "default").param("backgroundToken", "alternate")
                        .param("textAlign", "left").param("visible", "true")
                        .param("heading", "Extra Highlights")
                        .param("description", "Owner provided highlights.")
                        .param("stats[0].id", "stat-1")
                        .param("stats[0].value", "12")
                        .param("stats[0].label", "Entries")
                        .with(user("admin").roles("ADMIN")).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("success"));

        SiteSection edited = siteService.findSection(siteService.getDraft(), id).orElseThrow();
        assertThat(edited.getHeading()).isEqualTo("Extra Highlights");
        assertThat(edited.getStats()).hasSize(1);

        mvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString("Extra Highlights"))));
        mvc.perform(get("/admin/preview").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Extra Highlights")));

        // Hide -> excluded from preview; show again -> back
        mvc.perform(post("/admin/builder/sections/" + id + "/toggle")
                        .with(user("admin").roles("ADMIN")).with(csrf()))
                .andExpect(status().is3xxRedirection());
        mvc.perform(get("/admin/preview").with(user("admin").roles("ADMIN")))
                .andExpect(content().string(not(containsString("Extra Highlights"))));
        mvc.perform(post("/admin/builder/sections/" + id + "/toggle")
                        .with(user("admin").roles("ADMIN")).with(csrf()))
                .andExpect(status().is3xxRedirection());
        mvc.perform(get("/admin/preview").with(user("admin").roles("ADMIN")))
                .andExpect(content().string(containsString("Extra Highlights")));

        // Publish -> public homepage shows it and a revision exists
        mvc.perform(post("/admin/publishing/publish")
                        .with(user("admin").roles("ADMIN")).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("success"));
        mvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Extra Highlights")));
        assertThat(siteService.revisions()).isNotEmpty();

        // Change draft, then restore the published revision into the draft
        mvc.perform(post("/admin/builder/sections/" + id)
                        .param("id", id).param("type", "STATS")
                        .param("label", "Extra Highlights")
                        .param("layout", "default").param("backgroundToken", "alternate")
                        .param("textAlign", "left").param("visible", "true")
                        .param("heading", "Changed Heading")
                        .with(user("admin").roles("ADMIN")).with(csrf()))
                .andExpect(status().is3xxRedirection());
        assertThat(siteService.findSection(siteService.getDraft(), id).orElseThrow().getHeading())
                .isEqualTo("Changed Heading");

        String revision = siteService.revisions().get(0).fileName();
        mvc.perform(post("/admin/revisions/restore")
                        .param("fileName", revision)
                        .with(user("admin").roles("ADMIN")).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("success"));
        assertThat(siteService.findSection(siteService.getDraft(), id).orElseThrow().getHeading())
                .isEqualTo("Extra Highlights");

        // A save without a "label" param (older cached builder page) keeps the
        // existing section name instead of failing with "name is required".
        mvc.perform(post("/admin/builder/sections/" + id)
                        .param("id", id).param("type", "STATS")
                        .param("layout", "default").param("backgroundToken", "alternate")
                        .param("textAlign", "left").param("visible", "true")
                        .param("heading", "No Label Heading")
                        .with(user("admin").roles("ADMIN")).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("success"));
        SiteSection keptName = siteService.findSection(siteService.getDraft(), id).orElseThrow();
        assertThat(keptName.getLabel()).isEqualTo("Extra Highlights");
        assertThat(keptName.getHeading()).isEqualTo("No Label Heading");

        // Duplicate + delete the copy; delete the original section at the end
        mvc.perform(post("/admin/builder/sections/" + id + "/duplicate")
                        .with(user("admin").roles("ADMIN")).with(csrf()))
                .andExpect(status().is3xxRedirection());
        SiteSection copy = siteService.getDraft().getSections().stream()
                .filter(s -> s.getId().startsWith(id + "-copy"))
                .findFirst().orElseThrow();
        mvc.perform(post("/admin/builder/sections/" + copy.getId() + "/delete")
                        .with(user("admin").roles("ADMIN")).with(csrf()))
                .andExpect(status().is3xxRedirection());
        assertThat(siteService.findSection(siteService.getDraft(), copy.getId())).isEmpty();
        mvc.perform(post("/admin/builder/sections/" + id + "/delete")
                        .with(user("admin").roles("ADMIN")).with(csrf()))
                .andExpect(status().is3xxRedirection());
        assertThat(siteService.findSection(siteService.getDraft(), id)).isEmpty();
    }

    @Test
    void unsafeButtonLinkIsRejectedAndDraftUnchanged() throws Exception {
        mvc.perform(post("/admin/builder/sections/home")
                        .param("id", "home").param("type", "HERO")
                        .param("label", "Home")
                        .param("layout", "editorial").param("backgroundToken", "background")
                        .param("textAlign", "left").param("visible", "true")
                        .param("hero.primaryButton.label", "Go")
                        .param("hero.primaryButton.href", "javascript:alert(1)")
                        .with(user("admin").roles("ADMIN")).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("button link must be")));

        SiteContent draft = siteService.getDraft();
        assertThat(siteService.findSection(draft, "home").orElseThrow()
                .getHero().getPrimaryButton().getHref()).isEqualTo("#projects");
    }

    @Test
    void designTokensDriveThemeCssAndPublish() throws Exception {
        String publicBefore = mvc.perform(get("/css/theme.css"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        mvc.perform(post("/admin/design")
                        .param("colors.primary", "#112233")
                        .with(user("admin").roles("ADMIN")).with(csrf()))
                .andExpect(status().is3xxRedirection());
        assertThat(siteService.getDraft().getDesign().getColors().getPrimary()).isEqualTo("#112233");

        // Draft theme reflects the change; the public theme does not (not published)
        mvc.perform(get("/admin/preview/theme.css").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("17 34 51")));
        mvc.perform(get("/css/theme.css"))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString("17 34 51"))));

        // Publishing promotes the theme
        mvc.perform(post("/admin/publishing/publish")
                        .with(user("admin").roles("ADMIN")).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("success"));
        mvc.perform(get("/css/theme.css"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("17 34 51")));

        // Invalid hex is rejected
        mvc.perform(post("/admin/design")
                        .param("colors.primary", "red")
                        .with(user("admin").roles("ADMIN")).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("must be a hex color")));
        assertThat(publicBefore).contains(":root");
    }

    @Test
    void skillsGroupOrderIsEditable() throws Exception {
        // Builder panel shows move controls for groups
        mvc.perform(get("/admin/builder?section=skills").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("data-move-row=\"up\"")));

        // Save groups with "GRC Skills" first, "GRC Frameworks" second
        mvc.perform(post("/admin/builder/sections/skills")
                        .param("id", "skills").param("type", "SKILLS")
                        .param("label", "Skills & Frameworks")
                        .param("layout", "default").param("backgroundToken", "background")
                        .param("textAlign", "left").param("visible", "true")
                        .param("skills.title", "Skills & Frameworks")
                        .param("skills.groups[0].id", "grp-skills")
                        .param("skills.groups[0].name", "GRC Skills")
                        .param("skills.groups[0].display", "chips")
                        .param("skills.groups[0].code", "01")
                        .param("skills.groups[0].items[0].label", "Risk Assessment")
                        .param("skills.groups[1].id", "grp-frameworks")
                        .param("skills.groups[1].name", "GRC Frameworks")
                        .param("skills.groups[1].display", "rows")
                        .param("skills.groups[1].code", "02")
                        .param("skills.groups[1].items[0].label", "ISO/IEC 27001")
                        .with(user("admin").roles("ADMIN")).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("success"));

        var groups = siteService.findSection(siteService.getDraft(), "skills").orElseThrow()
                .getSkills().getGroups();
        assertThat(groups).hasSize(2);
        assertThat(groups.get(0).getName()).isEqualTo("GRC Skills");
        assertThat(groups.get(1).getName()).isEqualTo("GRC Frameworks");

        // Preview renders the new group order
        String preview = mvc.perform(get("/admin/preview").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertThat(preview).contains("GRC Skills", "GRC Frameworks");
        assertThat(preview.indexOf("GRC Skills")).isLessThan(preview.indexOf("GRC Frameworks"));
    }

    @Test
    void projectCardOrderIsEditable() throws Exception {
        caseStore.findAll().forEach(d -> caseStore.deleteBySlug(d.getSlug()));
        CaseStudyData alpha = new CaseStudyData();
        alpha.setSlug("order-alpha");
        alpha.setTitle("Alpha Project");
        alpha.setSummary("A");
        alpha.setDriveUrl("https://drive.google.com/drive/folders/alpha1");
        alpha.setStatus(CaseStudyStatus.PUBLISHED);
        alpha.setFeatured(true);
        alpha.setDisplayOrder(1);
        alpha = caseStore.save(alpha);
        CaseStudyData beta = new CaseStudyData();
        beta.setSlug("order-beta");
        beta.setTitle("Beta Project");
        beta.setSummary("B");
        beta.setDriveUrl("https://drive.google.com/drive/folders/beta1");
        beta.setStatus(CaseStudyStatus.PUBLISHED);
        beta.setFeatured(true);
        beta.setDisplayOrder(2);
        beta = caseStore.save(beta);

        // Builder panel lists both cards in CMS order with hidden order inputs
        String panel = mvc.perform(get("/admin/builder?section=projects").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertThat(panel).contains("Alpha Project", "Beta Project")
                .contains("projects.projectOrder[0]")
                .contains("data-move-row=\"up\"");
        assertThat(panel.indexOf("Alpha Project")).isLessThan(panel.indexOf("Beta Project"));

        // Save the reversed order (Beta first) — draft only
        mvc.perform(post("/admin/builder/sections/projects")
                        .param("id", "projects").param("type", "PROJECTS")
                        .param("label", "Projects & Labs")
                        .param("layout", "default").param("backgroundToken", "background")
                        .param("textAlign", "left").param("visible", "true")
                        .param("projects.heading", "Case Studies")
                        .param("projects.columns", "3").param("projects.imageAspect", "wide")
                        .param("projects.showCategory", "true").param("projects.showTools", "true")
                        .param("projects.showUpdated", "true").param("projects.showNote", "true")
                        .param("projects.projectOrder[0]", String.valueOf(beta.getId()))
                        .param("projects.projectOrder[1]", String.valueOf(alpha.getId()))
                        .with(user("admin").roles("ADMIN")).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("success"));

        SiteSection projectsSection = siteService.findSection(siteService.getDraft(), "projects").orElseThrow();
        assertThat(projectsSection.getProjects().getProjectOrder())
                .containsExactly(String.valueOf(beta.getId()), String.valueOf(alpha.getId()));

        // Draft preview shows Beta before Alpha
        String preview = mvc.perform(get("/admin/preview").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertThat(preview).contains("Beta Project", "Alpha Project");
        assertThat(preview.indexOf("Beta Project")).isLessThan(preview.indexOf("Alpha Project"));

        // Publish -> public homepage uses the owner-chosen order
        mvc.perform(post("/admin/publishing/publish")
                        .with(user("admin").roles("ADMIN")).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("success"));
        String home = mvc.perform(get("/"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertThat(home).contains("Beta Project", "Alpha Project");
        assertThat(home.indexOf("Beta Project")).isLessThan(home.indexOf("Alpha Project"));
    }

    @Test
    void multilineBodyTextRendersLineBreaksAndLists() throws Exception {
        mvc.perform(post("/admin/builder/sections/background")
                        .param("id", "background").param("type", "BACKGROUND")
                        .param("label", "Background")
                        .param("layout", "default").param("backgroundToken", "background")
                        .param("textAlign", "left").param("visible", "true")
                        .param("background.title", "Foundation & Training")
                        .param("background.cards[0].id", "bg-1")
                        .param("background.cards[0].badge", "01")
                        .param("background.cards[0].title", "Networking")
                        .param("background.cards[0].style", "list")
                        .param("background.cards[0].icon", "school")
                        .param("background.cards[0].entries[0].label", "TRAINING")
                        .param("background.cards[0].entries[0].heading", "Networking")
                        .param("background.cards[0].entries[0].body",
                                "- Networking Fundamentals\n"
                                + "- Self-studied CompTIA Security+ topics through instructor-led YouTube tutorials.")
                        .param("background.cards[0].entries[1].label", "NOTES")
                        .param("background.cards[0].entries[1].heading", "Wrap")
                        .param("background.cards[0].entries[1].body",
                                "First line\nSecond line <script>alert(1)</script>")
                        .with(user("admin").roles("ADMIN")).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("success"));

        mvc.perform(get("/admin/preview").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(
                        "<ul class=\"list-disc pl-5 flex flex-col gap-1\">"
                        + "<li>Networking Fundamentals</li>"
                        + "<li>Self-studied CompTIA Security+ topics through instructor-led YouTube tutorials.</li></ul>")))
                .andExpect(content().string(containsString(
                        "First line<br>Second line &lt;script&gt;alert(1)&lt;/script&gt;")))
                .andExpect(content().string(not(containsString("<script>alert(1)"))));
    }

    @Test
    void aboutSectionPanelRendersAndSaves() throws Exception {
        String id = siteService.addSection(SiteSectionType.ABOUT);

        mvc.perform(post("/admin/builder/sections/" + id)
                        .param("id", id).param("type", "ABOUT")
                        .param("label", "About Me")
                        .param("layout", "default").param("backgroundToken", "background")
                        .param("textAlign", "left").param("visible", "true")
                        .param("about.eyebrow", "ABOUT")
                        .param("about.title", "About Me")
                        .param("about.paragraphs", "First paragraph here.\nSecond paragraph here.")
                        .param("about.cta.label", "").param("about.cta.href", "")
                        .with(user("admin").roles("ADMIN")).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("success"));

        mvc.perform(get("/admin/builder?section=" + id).with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("about.paragraphs")))
                .andExpect(content().string(containsString("First paragraph here.")));

        SiteSection about = siteService.findSection(siteService.getDraft(), id).orElseThrow();
        assertThat(about.getAbout().getParagraphs())
                .containsExactly("First paragraph here.", "Second paragraph here.");

        mvc.perform(get("/admin/preview").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("First paragraph here.")))
                .andExpect(content().string(containsString("Second paragraph here.")));

        mvc.perform(post("/admin/builder/sections/" + id + "/delete")
                        .with(user("admin").roles("ADMIN")).with(csrf()))
                .andExpect(status().is3xxRedirection());
    }
}
