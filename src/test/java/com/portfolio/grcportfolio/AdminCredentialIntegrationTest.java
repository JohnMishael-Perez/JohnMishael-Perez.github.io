package com.portfolio.grcportfolio;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AdminCredentialIntegrationTest {

    private static final Path DATA_DIR = createDataDir();

    private static Path createDataDir() {
        try { return Files.createTempDirectory("grcportfolio-admincred-test-"); }
        catch (Exception e) { throw new RuntimeException(e); }
    }

    @DynamicPropertySource
    static void dynamicProperties(DynamicPropertyRegistry registry) {
        // No legacy credentials: the instance starts unconfigured (setup wizard).
        registry.add("app.admin.username", () -> "");
        registry.add("app.admin.password-hash", () -> "");
        registry.add("app.admin.data-dir", () -> DATA_DIR.resolve("admin").toString());
        registry.add("app.data.dir", () -> DATA_DIR.resolve("case-studies").toString());
        registry.add("app.site.data-dir", () -> DATA_DIR.resolve("site-content").toString());
        registry.add("app.media.dir", () -> DATA_DIR.resolve("site-assets").toString());
    }

    @Autowired MockMvc mvc;

    @Test
    void setupLoginAndChangePasswordLifecycle() throws Exception {
        // 1. Unconfigured: /admin/login sends the owner to the first-run setup
        mvc.perform(get("/admin/login"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/setup"));
        mvc.perform(get("/admin/setup"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Create Admin Account")));

        // 2. Validation errors are shown and nothing is saved
        mvc.perform(post("/admin/setup").with(csrf())
                        .param("username", "owner")
                        .param("password", "short")
                        .param("confirm", "short"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("at least 8 characters")));
        mvc.perform(post("/admin/setup").with(csrf())
                        .param("username", "owner")
                        .param("password", "MyStrongPass1")
                        .param("confirm", "Mismatch123"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Passwords do not match")));
        Path credFile = DATA_DIR.resolve("admin").resolve("credentials.json");
        assertThat(Files.exists(credFile)).isFalse();

        // 3. Valid setup creates the BCrypt-hashed credential file
        mvc.perform(post("/admin/setup").with(csrf())
                        .param("username", "owner")
                        .param("password", "MyStrongPass1")
                        .param("confirm", "MyStrongPass1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/login?setup=done"));
        assertThat(Files.exists(credFile)).isTrue();
        String raw = Files.readString(credFile);
        assertThat(raw).contains("\"username\":\"owner\"").contains("$2a$").doesNotContain("MyStrongPass1");

        // 4. Setup locks as soon as the credential file exists
        mvc.perform(get("/admin/setup"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/login"));
        mvc.perform(post("/admin/setup").with(csrf())
                        .param("username", "intruder")
                        .param("password", "AnotherPass99")
                        .param("confirm", "AnotherPass99"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/login"));
        assertThat(Files.readString(credFile)).contains("\"username\":\"owner\"");

        // 5. Login works with the new credentials
        mvc.perform(get("/admin/login")).andExpect(status().isOk());
        mvc.perform(post("/admin/login").with(csrf())
                        .param("username", "owner").param("password", "WrongPass1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/login?error"));
        mvc.perform(post("/admin/login").with(csrf())
                        .param("username", "owner").param("password", "MyStrongPass1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/dashboard"));

        // 6. Change Password page (authenticated)
        mvc.perform(get("/admin/account").with(user("owner").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Change Password")));
        mvc.perform(post("/admin/account").with(user("owner").roles("ADMIN")).with(csrf())
                        .param("currentPassword", "NotTheCurrent1")
                        .param("newPassword", "NewStrongPass2")
                        .param("confirmPassword", "NewStrongPass2"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Current password is incorrect")));
        mvc.perform(post("/admin/account").with(user("owner").roles("ADMIN")).with(csrf())
                        .param("currentPassword", "MyStrongPass1")
                        .param("newPassword", "NewStrongPass2")
                        .param("confirmPassword", "NewStrongPass2"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("success"));

        // 7. Old password stops working; the new one logs in
        mvc.perform(post("/admin/login").with(csrf())
                        .param("username", "owner").param("password", "MyStrongPass1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/login?error"));
        mvc.perform(post("/admin/login").with(csrf())
                        .param("username", "owner").param("password", "NewStrongPass2"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/dashboard"));
    }
}
