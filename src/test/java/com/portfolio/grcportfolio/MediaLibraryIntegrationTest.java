package com.portfolio.grcportfolio;

import com.portfolio.grcportfolio.model.site.MediaItem;
import com.portfolio.grcportfolio.model.site.SiteContent;
import com.portfolio.grcportfolio.service.SiteContentService;
import com.portfolio.grcportfolio.store.MediaLibraryStore;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;
import java.util.UUID;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class MediaLibraryIntegrationTest {

    private static final String TEST_ONLY_PASSWORD_HASH =
            new BCryptPasswordEncoder().encode("test-only-" + UUID.randomUUID());
    private static final Path DATA_DIR = createDataDir();

    private static Path createDataDir() {
        try { return Files.createTempDirectory("grcportfolio-media-test-data-"); }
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
        registry.add("app.media.max-upload-bytes", () -> "4096");
    }

    @Autowired MockMvc mvc;
    @Autowired MediaLibraryStore store;
    @Autowired SiteContentService siteService;

    static byte[] png(int w, int h, boolean noisy) throws Exception {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Random rnd = new Random(42);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                img.setRGB(x, y, noisy ? rnd.nextInt(0xFFFFFF) : 0x336699);
            }
        }
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(img, "png", out);
        return out.toByteArray();
    }

    static byte[] jpeg(int w, int h) throws Exception {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        img.setRGB(1, 1, 0xCC4400);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(img, "jpg", out);
        return out.toByteArray();
    }

    /** Minimal syntactic WebP header: RIFF/WEBP + VP8X canvas size. */
    static byte[] webpHeader(int w, int h) {
        byte[] b = new byte[30];
        System.arraycopy("RIFF".getBytes(), 0, b, 0, 4);
        System.arraycopy("WEBP".getBytes(), 0, b, 8, 4);
        System.arraycopy("VP8X".getBytes(), 0, b, 12, 4);
        b[16] = 10;
        int ww = w - 1;
        int hh = h - 1;
        b[24] = (byte) (ww & 0xFF);
        b[25] = (byte) ((ww >> 8) & 0xFF);
        b[26] = (byte) ((ww >> 16) & 0xFF);
        b[27] = (byte) (hh & 0xFF);
        b[28] = (byte) ((hh >> 8) & 0xFF);
        b[29] = (byte) ((hh >> 16) & 0xFF);
        return b;
    }

    private int count() {
        return store.list().size();
    }

    @Test
    void uploadRequiresAuthAndCsrf() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "a.png", "image/png", png(4, 4, false));
        // Valid CSRF but no login -> authentication redirect
        mvc.perform(multipart("/admin/media/upload").file(file).with(csrf()))
                .andExpect(status().is3xxRedirection());
        // No CSRF token -> rejected before reaching the controller
        mvc.perform(multipart("/admin/media/upload").file(file))
                .andExpect(status().isForbidden());
        mvc.perform(multipart("/admin/media/upload").file(file).with(user("admin").roles("ADMIN")))
                .andExpect(status().isForbidden());
    }

    @Test
    void uploadsJpegPngAndWebpWithSafeNames() throws Exception {
        int before = count();
        mvc.perform(multipart("/admin/media/upload")
                        .file(new MockMultipartFile("file", "photo.JPG", "image/jpeg", jpeg(8, 6)))
                        .param("alt", "A photo")
                        .with(user("admin").roles("ADMIN")).with(csrf()))
                .andExpect(status().is3xxRedirection());
        mvc.perform(multipart("/admin/media/upload")
                        .file(new MockMultipartFile("file", "shot.png", "image/png", png(5, 7, false)))
                        .with(user("admin").roles("ADMIN")).with(csrf()))
                .andExpect(status().is3xxRedirection());
        mvc.perform(multipart("/admin/media/upload")
                        .file(new MockMultipartFile("file", "art.webp", "image/webp", webpHeader(320, 200)))
                        .with(user("admin").roles("ADMIN")).with(csrf()))
                .andExpect(status().is3xxRedirection());

        assertThat(count()).isEqualTo(before + 3);
        MediaItem jpg = store.list().stream().filter(m -> "jpg".equals(m.getExtension())).findFirst().orElseThrow();
        assertThat(jpg.getFileName()).matches("img-[a-z0-9-]+\\.jpg");
        assertThat(jpg.getWidth()).isEqualTo(8);
        assertThat(jpg.getHeight()).isEqualTo(6);
        assertThat(jpg.getAlt()).isEqualTo("A photo");
        assertThat(Files.exists(store.getMediaDir().resolve(jpg.getFileName()))).isTrue();

        MediaItem webp = store.list().stream().filter(m -> "webp".equals(m.getExtension())).findFirst().orElseThrow();
        assertThat(webp.getWidth()).isEqualTo(320);
        assertThat(webp.getHeight()).isEqualTo(200);
    }

    @Test
    void rejectsDisguisedAndUnsupportedFiles() throws Exception {
        int before = count();
        String[][] bad = {
                {"evil.svg", "<svg onload=alert(1)></svg>"},
                {"page.html", "<html><script>alert(1)</script></html>"},
                {"fake.png", "this is not a png"},
                {"wrong.jpg", "<html>not an image</html>"},
                {"script.js", "alert(1);"}
        };
        for (String[] b : bad) {
            mvc.perform(multipart("/admin/media/upload")
                            .file(new MockMultipartFile("file", b[0], "application/octet-stream", b[1].getBytes()))
                            .with(user("admin").roles("ADMIN")).with(csrf()))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(flash().attributeExists("error"));
        }
        // PNG bytes with a .jpg extension -> signature/extension mismatch
        mvc.perform(multipart("/admin/media/upload")
                        .file(new MockMultipartFile("file", "mismatch.jpg", "image/jpeg", png(4, 4, false)))
                        .with(user("admin").roles("ADMIN")).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("error"));
        assertThat(count()).isEqualTo(before);
    }

    @Test
    void rejectsOversizedFilesAndStripsTraversalNames() throws Exception {
        int before = count();
        byte[] big = png(70, 70, true); // noise PNG, above the 4096-byte test limit
        assertThat(big.length).isGreaterThan(4096);
        mvc.perform(multipart("/admin/media/upload")
                        .file(new MockMultipartFile("file", "big.png", "image/png", big))
                        .with(user("admin").roles("ADMIN")).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("error"));
        assertThat(count()).isEqualTo(before);

        mvc.perform(multipart("/admin/media/upload")
                        .file(new MockMultipartFile("file", "..\\..\\evil.png", "image/png", png(4, 4, false)))
                        .with(user("admin").roles("ADMIN")).with(csrf()))
                .andExpect(status().is3xxRedirection());
        assertThat(count()).isEqualTo(before + 1);
        MediaItem item = store.list().get(0);
        assertThat(item.getFileName()).matches("img-[a-z0-9-]+\\.png");
        Path stored = store.getMediaDir().resolve(item.getFileName()).normalize();
        assertThat(stored.startsWith(store.getMediaDir())).isTrue();
        assertThat(Files.exists(DATA_DIR.resolve("evil.png"))).isFalse();
    }

    @Test
    void altUpdateAndReferenceAwareDelete() throws Exception {
        mvc.perform(multipart("/admin/media/upload")
                        .file(new MockMultipartFile("file", "del.png", "image/png", png(4, 4, false)))
                        .with(user("admin").roles("ADMIN")).with(csrf()))
                .andExpect(status().is3xxRedirection());
        MediaItem item = store.list().stream()
                .filter(m -> "del.png".equals(m.getOriginalName()))
                .findFirst().orElseThrow();

        mvc.perform(post("/admin/media/" + item.getId() + "/alt")
                        .param("alt", "Updated alt")
                        .with(user("admin").roles("ADMIN")).with(csrf()))
                .andExpect(status().is3xxRedirection());
        assertThat(store.findById(item.getId()).orElseThrow().getAlt()).isEqualTo("Updated alt");

        // Reference the image from the draft hero -> delete must be blocked
        SiteContent draft = siteService.getDraft();
        draft.getSections().stream()
                .filter(s -> "home".equals(s.getId()))
                .findFirst().orElseThrow()
                .getHero().setProfileAssetId(item.getId());
        siteService.saveDraft(draft);

        mvc.perform(post("/admin/media/" + item.getId() + "/delete")
                        .with(user("admin").roles("ADMIN")).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attribute("error", containsString("still in use")));
        assertThat(store.findById(item.getId())).isPresent();

        // Remove the reference -> delete succeeds
        SiteContent draft2 = siteService.getDraft();
        draft2.getSections().stream()
                .filter(s -> "home".equals(s.getId()))
                .findFirst().orElseThrow()
                .getHero().setProfileAssetId(null);
        siteService.saveDraft(draft2);

        mvc.perform(post("/admin/media/" + item.getId() + "/delete")
                        .with(user("admin").roles("ADMIN")).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("success"));
        assertThat(store.findById(item.getId())).isEmpty();
    }
}
