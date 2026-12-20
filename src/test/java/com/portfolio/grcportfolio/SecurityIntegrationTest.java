package com.portfolio.grcportfolio;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SecurityIntegrationTest {

    private static final String TEST_ONLY_USERNAME = "test-admin";
    private static final String TEST_ONLY_PASSWORD = "test-only-" + UUID.randomUUID();
    private static final String TEST_ONLY_PASSWORD_HASH =
            new BCryptPasswordEncoder().encode(TEST_ONLY_PASSWORD);

    private static final Path DATA_DIR = createDataDir();

    private static Path createDataDir() {
        try {
            return Files.createTempDirectory("grcportfolio-sec-test-data-");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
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

    @Autowired
    private MockMvc mvc;

    @Test
    void homepageIsPublic() throws Exception {
        mvc.perform(get("/")).andExpect(status().isOk());
    }

    @Test
    void homeAliasRedirects() throws Exception {
        mvc.perform(get("/home"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));
    }

    @Test
    void projectDetailRouteIs404() throws Exception {
        mvc.perform(get("/projects/example")).andExpect(status().isNotFound());
    }


    @Test
    void loginPageIsPublic() throws Exception {
        mvc.perform(get("/admin/login")).andExpect(status().isOk());
    }

    @Test
    void dashboardRequiresAuth() throws Exception {
        mvc.perform(get("/admin/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/login"));
    }

    @Test
    void contentRequiresAuth() throws Exception {
        mvc.perform(get("/admin/content"))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    void editorRequiresAuth() throws Exception {
        mvc.perform(get("/admin/project-editor"))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    void dashboardAccessibleWhenAuthenticated() throws Exception {
        mvc.perform(get("/admin/dashboard").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk());
    }

    @Test
    void editorAccessibleWhenAuthenticated() throws Exception {
        mvc.perform(get("/admin/project-editor").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk());
    }

    @Test
    void loginWithoutCsrfIsForbidden() throws Exception {
        mvc.perform(post("/admin/login")
                        .param("username", TEST_ONLY_USERNAME)
                        .param("password", TEST_ONLY_PASSWORD))
                .andExpect(status().isForbidden());
    }

    @Test
    void validCredentialsRedirect() throws Exception {
        mvc.perform(post("/admin/login")
                        .with(csrf())
                        .param("username", TEST_ONLY_USERNAME)
                        .param("password", TEST_ONLY_PASSWORD))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/dashboard"));
    }

    @Test
    void invalidCredentialsRedirectToError() throws Exception {
        mvc.perform(post("/admin/login")
                        .with(csrf())
                        .param("username", TEST_ONLY_USERNAME)
                        .param("password", "definitely-not-the-password"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/login?error"));
    }

    @Test
    void securityHeadersPresentOnHome() throws Exception {
        mvc.perform(get("/"))
                .andExpect(header().exists("Content-Security-Policy"))
                .andExpect(header().exists("X-Content-Type-Options"))
                .andExpect(header().exists("Referrer-Policy"))
                .andExpect(header().exists("Permissions-Policy"))
                .andExpect(header().string("X-Content-Type-Options", "nosniff"))
                .andExpect(header().string("X-Frame-Options", "DENY"));
    }

    @Test
    void cspIsStrict() throws Exception {
        mvc.perform(get("/"))
                .andExpect(header().string("Content-Security-Policy",
                        org.hamcrest.Matchers.allOf(
                                org.hamcrest.Matchers.containsString("script-src 'self'"),
                                org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("cdn.tailwindcss.com")),
                                org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("unsafe-inline")),
                                org.hamcrest.Matchers.containsString("style-src 'self' https://fonts.googleapis.com"),
                                org.hamcrest.Matchers.containsString("frame-ancestors 'none'"),
                                org.hamcrest.Matchers.containsString("form-action 'self'")
                        )));
    }
}