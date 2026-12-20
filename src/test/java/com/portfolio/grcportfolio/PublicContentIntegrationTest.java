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
import org.springframework.core.env.Environment;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PublicContentIntegrationTest {

    private static final String TEST_ONLY_USERNAME = "test-admin";
    private static final String TEST_ONLY_PASSWORD = "test-only-" + UUID.randomUUID();
    private static final String TEST_ONLY_PASSWORD_HASH =
            new BCryptPasswordEncoder().encode(TEST_ONLY_PASSWORD);

    private static final Path DATA_DIR = createDataDir();

    private static Path createDataDir() {
        try { return Files.createTempDirectory("grcportfolio-public-test-data-"); }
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
    @Autowired Environment environment;

    private CaseStudyData newCaseStudy(String slug, String title, CaseStudyStatus status, boolean featured, String driveUrl) {
        CaseStudyData d = new CaseStudyData();
        d.setSlug(slug);
        d.setTitle(title);
        d.setSummary("S");
        d.setDriveUrl(driveUrl);
        d.setStatus(status);
        d.setFeatured(featured);
        return d;
    }

    private void clearAll() {
        store.findAll().forEach(d -> store.deleteBySlug(d.getSlug()));
    }

    @Test
    void homepageShowsPublishedProjectCardWithDriveLink() throws Exception {
        store.save(newCaseStudy("my-test-project", "My Test Project", CaseStudyStatus.PUBLISHED, true,
                "https://drive.google.com/drive/folders/test123"));

        mvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("My Test Project")))
                .andExpect(content().string(containsString("https://drive.google.com/drive/folders/test123")));
    }

    @Test
    void draftIsNotVisibleOnHomepage() throws Exception {
        store.save(newCaseStudy("hidden-draft-test", "Hidden Draft Title", CaseStudyStatus.DRAFT, true,
                "https://drive.google.com/drive/folders/draft123"));

        mvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString("Hidden Draft Title"))));
    }

    @Test
    void homepageFallsBackToAllPublishedWhenNoFeatured() throws Exception {
        clearAll();
        store.save(newCaseStudy("non-featured", "Non Featured Project", CaseStudyStatus.PUBLISHED, false,
                "https://drive.google.com/drive/folders/nf123"));

        mvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Non Featured Project")));
    }

    @Test
    void projectDetailRouteIs404() throws Exception {
        mvc.perform(get("/projects/anything")).andExpect(status().isNotFound());
    }

    @Test
    void homepageCardRendersCoverImageAndSafeExternalLink() throws Exception {
        CaseStudyData d = newCaseStudy("cover-test", "Cover Test Project", CaseStudyStatus.PUBLISHED, true,
                "https://drive.google.com/drive/folders/cover123");
        d.setCoverImage("/images/risk-register-simple.jpg");
        store.save(d);

        mvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Cover Test Project")))
                .andExpect(content().string(containsString("src=\"/images/risk-register-simple.jpg\"")))
                .andExpect(content().string(containsString("href=\"https://drive.google.com/drive/folders/cover123\"")))
                .andExpect(content().string(containsString("target=\"_blank\"")))
                .andExpect(content().string(containsString("rel=\"noopener noreferrer\"")))
                .andExpect(content().string(containsString("Open in Google Drive")));
    }

    @Test
    void homepageOrdersCardsByDisplayOrder() throws Exception {
        clearAll();
        CaseStudyData second = newCaseStudy("order-second", "Order Second Title", CaseStudyStatus.PUBLISHED, true,
                "https://drive.google.com/drive/folders/o2");
        second.setDisplayOrder(2);
        CaseStudyData first = newCaseStudy("order-first", "Order First Title", CaseStudyStatus.PUBLISHED, true,
                "https://drive.google.com/drive/folders/o1");
        first.setDisplayOrder(1);
        store.save(second);
        store.save(first);

        String html = mvc.perform(get("/"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        int firstIdx = html.indexOf("Order First Title");
        int secondIdx = html.indexOf("Order Second Title");
        assertThat(firstIdx).isGreaterThan(-1);
        assertThat(secondIdx).isGreaterThan(-1);
        assertThat(firstIdx).isLessThan(secondIdx);
    }

    @Test
    void homepageIncludesStrictCspMetaPolicy() throws Exception {
        mvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("http-equiv=\"Content-Security-Policy\"")))
                .andExpect(content().string(containsString("default-src 'self'")))
                .andExpect(content().string(containsString("script-src 'self'")))
                .andExpect(content().string(containsString("form-action 'self'")))
                .andExpect(content().string(not(containsString("unsafe-inline"))))
                .andExpect(content().string(not(containsString("unsafe-eval"))));
    }

    @Test
    void publishedCardShowsUpdatedDate() throws Exception {
        clearAll();
        CaseStudyData d = newCaseStudy("updated-date-test", "Updated Date Project", CaseStudyStatus.PUBLISHED, true,
                "https://drive.google.com/drive/folders/ud1");
        d.setUpdatedAt("2026-03-15T10:30:00");
        store.save(d);

        mvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Updated Date Project")))
                .andExpect(content().string(containsString("UPDATED 2026-03-15")));
    }

    @Test
    void serverBindsToLoopbackOnly() {
        assertThat(environment.getProperty("server.address")).isEqualTo("127.0.0.1");
    }
}