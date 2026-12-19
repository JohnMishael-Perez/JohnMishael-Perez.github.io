package com.portfolio.grcportfolio;

import com.portfolio.grcportfolio.model.CaseStudyData;
import com.portfolio.grcportfolio.model.CaseStudyStatus;
import com.portfolio.grcportfolio.store.FileCaseStudyStore;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.assertj.core.api.Assertions.assertThat;

class FileCaseStudyStoreTest {

    @TempDir
    Path tempDir;

    private FileCaseStudyStore store;

    @BeforeEach
    void setUp() throws Exception {
        store = new FileCaseStudyStore(tempDir.toString());
        store.init();
        try (var files = Files.list(tempDir)) {
            files.filter(p -> p.getFileName().toString().endsWith(".json"))
                    .forEach(p -> {
                        try { Files.deleteIfExists(p); } catch (Exception ignored) {}
                    });
        }
    }

    private CaseStudyData data(String slug) {
        CaseStudyData d = new CaseStudyData();
        d.setSlug(slug);
        d.setTitle("Title " + slug);
        d.setSummary("Summary");
        d.setStatus(CaseStudyStatus.DRAFT);
        d.setDriveUrl("https://drive.google.com/drive/folders/test");
        return d;
    }

    @Test
    void savesAndRetrieves() {
        CaseStudyData saved = store.save(data("test-slug"));
        assertThat(saved.getId()).isNotNull();
        assertThat(store.findBySlug("test-slug")).isPresent();
    }

    @Test
    void saveAssignsIncrementingIds() {
        CaseStudyData a = store.save(data("a"));
        CaseStudyData b = store.save(data("b"));
        assertThat(a.getId()).isLessThan(b.getId());
    }

    @Test
    void deleteRemovesFile() {
        store.save(data("to-delete"));
        store.deleteBySlug("to-delete");
        assertThat(store.findBySlug("to-delete")).isEmpty();
    }

    @Test
    void findAllReturnsAll() {
        store.save(data("one"));
        store.save(data("two"));
        assertThat(store.findAll()).hasSize(2);
    }
}