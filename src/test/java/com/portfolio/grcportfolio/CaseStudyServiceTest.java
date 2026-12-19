package com.portfolio.grcportfolio;

import com.portfolio.grcportfolio.dto.CaseStudyForm;
import com.portfolio.grcportfolio.dto.CaseStudyView;
import com.portfolio.grcportfolio.exception.ProjectNotFoundException;
import com.portfolio.grcportfolio.model.CaseStudyData;
import com.portfolio.grcportfolio.model.CaseStudyStatus;
import com.portfolio.grcportfolio.service.CaseStudyService;
import com.portfolio.grcportfolio.store.FileCaseStudyStore;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CaseStudyServiceTest {

    @Mock
    FileCaseStudyStore store;

    CaseStudyService service;

    @BeforeEach
    void setUp() {
        service = new CaseStudyService(store);
    }

    private CaseStudyData existing(Long id, String slug, CaseStudyStatus status) {
        CaseStudyData d = new CaseStudyData();
        d.setId(id);
        d.setSlug(slug);
        d.setTitle("Title");
        d.setSummary("Summary");
        d.setDriveUrl("https://drive.google.com/drive/folders/test");
        d.setStatus(status);
        return d;
    }

    private CaseStudyForm newForm(String title) {
        CaseStudyForm f = new CaseStudyForm();
        f.setTitle(title);
        f.setSummary("Summary");
        f.setDriveUrl("https://drive.google.com/drive/folders/test");
        f.setDisplayOrder(0);
        return f;
    }

    @Test
    void saveFormOnNewGeneratesSlugFromTitle() {
        CaseStudyForm form = newForm("My Risk Project");
        when(store.findBySlug("my-risk-project")).thenReturn(Optional.empty());
        when(store.save(any(CaseStudyData.class))).thenAnswer(inv -> {
            CaseStudyData d = inv.getArgument(0);
            d.setId(1L);
            return d;
        });

        CaseStudyView view = service.saveForm(form, null);
        assertThat(view.slug()).isEqualTo("my-risk-project");
        assertThat(view.status()).isEqualTo(CaseStudyStatus.DRAFT);
    }

    @Test
    void saveFormOnExistingKeepsSlug() {
        CaseStudyForm form = newForm("Changed Title");
        form.setId(1L);
        when(store.findById(1L)).thenReturn(Optional.of(existing(1L, "old-slug", CaseStudyStatus.DRAFT)));
        when(store.save(any(CaseStudyData.class))).thenAnswer(inv -> {
            CaseStudyData d = inv.getArgument(0);
            d.setId(1L);
            return d;
        });

        CaseStudyView view = service.saveForm(form, null);
        assertThat(view.slug()).isEqualTo("old-slug");
        assertThat(view.title()).isEqualTo("Changed Title");
    }

    @Test
    void saveFormPublishesWhenForceStatusIsPublished() {
        CaseStudyForm form = newForm("Publish Test");
        when(store.findBySlug("publish-test")).thenReturn(Optional.empty());
        when(store.save(any(CaseStudyData.class))).thenAnswer(inv -> {
            CaseStudyData d = inv.getArgument(0);
            d.setId(1L);
            return d;
        });

        CaseStudyView view = service.saveForm(form, CaseStudyStatus.PUBLISHED);
        assertThat(view.status()).isEqualTo(CaseStudyStatus.PUBLISHED);
        assertThat(view.publishedAt()).isNotNull();
    }

    @Test
    void findPublishedBySlugReturnsEmptyForUnknownOrDraft() {
        when(store.findBySlug("unknown")).thenReturn(Optional.empty());
        assertThat(service.findPublishedBySlug("unknown")).isEmpty();

        when(store.findBySlug("draft")).thenReturn(Optional.of(existing(1L, "draft", CaseStudyStatus.DRAFT)));
        assertThat(service.findPublishedBySlug("draft")).isEmpty();
    }

    @Test
    void deleteThrowsWhenMissing() {
        when(store.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.delete(99L))
                .isInstanceOf(ProjectNotFoundException.class);
    }

    @Test
    void statsCountsFromStore() {
        CaseStudyData p1 = existing(1L, "a", CaseStudyStatus.PUBLISHED);
        p1.setFeatured(true);
        CaseStudyData p2 = existing(2L, "b", CaseStudyStatus.PUBLISHED);
        CaseStudyData p3 = existing(3L, "c", CaseStudyStatus.DRAFT);
        when(store.findAll()).thenReturn(List.of(p1, p2, p3));

        var stats = service.stats();
        assertThat(stats.total()).isEqualTo(3);
        assertThat(stats.published()).isEqualTo(2);
        assertThat(stats.draft()).isEqualTo(1);
        assertThat(stats.featured()).isEqualTo(1);
    }
}