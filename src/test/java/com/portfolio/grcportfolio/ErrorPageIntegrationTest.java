package com.portfolio.grcportfolio;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Boots the app on a real port to verify the container-level error dispatch
 * (which MockMvc does not exercise) renders the themed 404 page.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class ErrorPageIntegrationTest {

    private static final String TEST_ONLY_PASSWORD_HASH =
            new BCryptPasswordEncoder().encode("test-only-" + UUID.randomUUID());

    private static final Path DATA_DIR = createDataDir();

    private static Path createDataDir() {
        try { return Files.createTempDirectory("grcportfolio-error-test-data-"); }
        catch (Exception e) { throw new RuntimeException(e); }
    }

    @DynamicPropertySource
    static void dynamicProperties(DynamicPropertyRegistry registry) {
        registry.add("app.admin.username", () -> "test-admin");
        registry.add("app.admin.password-hash", () -> TEST_ONLY_PASSWORD_HASH);
        registry.add("app.data.dir", () -> DATA_DIR.toString());
        registry.add("app.admin.data-dir", () -> DATA_DIR.resolve("admin").toString());
        registry.add("app.site.data-dir", () -> DATA_DIR.resolve("site-content").toString());
        registry.add("app.media.dir", () -> DATA_DIR.resolve("site-assets").toString());
    }

    @LocalServerPort
    int port;

    @Test
    void missingPublicPathReturns404WithThemedPage() throws Exception {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://127.0.0.1:" + port + "/projects/__missing_page__"))
                .header("Accept", "text/html")
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        assertThat(response.statusCode()).isEqualTo(404);
        assertThat(response.body()).contains("Back to Portfolio");
        assertThat(response.body()).doesNotContain("/admin");
    }
}
