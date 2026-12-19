package com.portfolio.grcportfolio.service;

import com.portfolio.grcportfolio.dto.CaseStudyForm;
import com.portfolio.grcportfolio.dto.CaseStudyView;
import com.portfolio.grcportfolio.dto.DashboardStats;
import com.portfolio.grcportfolio.exception.ProjectNotFoundException;
import com.portfolio.grcportfolio.model.CaseStudyData;
import com.portfolio.grcportfolio.model.CaseStudyStatus;
import com.portfolio.grcportfolio.store.FileCaseStudyStore;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public class CaseStudyService {

    private final FileCaseStudyStore store;

    public CaseStudyService(FileCaseStudyStore store) {
        this.store = store;
    }

    public Optional<CaseStudyView> findPublishedBySlug(String slug) {
        return store.findBySlug(slug)
                .filter(d -> d.getStatus() == CaseStudyStatus.PUBLISHED)
                .map(this::toView);
    }

    public List<CaseStudyView> findPublishedFeatured() {
        return store.findAll().stream()
                .filter(d -> d.getStatus() == CaseStudyStatus.PUBLISHED && d.isFeatured())
                .sorted(Comparator.comparingInt(CaseStudyData::getDisplayOrder)
                        .thenComparing(d -> d.getId() == null ? 0L : d.getId()))
                .map(this::toView)
                .toList();
    }

    public List<CaseStudyView> findPublishedAll() {
        return store.findAll().stream()
                .filter(d -> d.getStatus() == CaseStudyStatus.PUBLISHED)
                .sorted(Comparator.comparingInt(CaseStudyData::getDisplayOrder)
                        .thenComparing(d -> d.getId() == null ? 0L : d.getId()))
                .map(this::toView)
                .toList();
    }

    public List<CaseStudyView> findAllForAdmin(String statusFilter, String query) {
        CaseStudyStatus status = parseStatus(statusFilter);
        return store.findAll().stream()
                .filter(d -> status == null || d.getStatus() == status)
                .filter(d -> {
                    if (query == null || query.isBlank()) return true;
                    String q = query.toLowerCase();
                    return safeLower(d.getTitle()).contains(q) || safeLower(d.getSlug()).contains(q);
                })
                .sorted(Comparator.comparing((CaseStudyData d) -> d.getUpdatedAt() == null ? "" : d.getUpdatedAt()).reversed()
                        .thenComparingInt(CaseStudyData::getDisplayOrder))
                .map(this::toView)
                .toList();
    }

    public Optional<CaseStudyForm> findFormById(Long id) {
        return store.findById(id).map(this::toForm);
    }

    public Optional<CaseStudyView> findViewById(Long id) {
        return store.findById(id).map(this::toView);
    }

    public List<CaseStudyView> findRecent(int limit) {
        return store.findAll().stream()
                .sorted(Comparator.comparing((CaseStudyData d) -> d.getUpdatedAt() == null ? "" : d.getUpdatedAt()).reversed())
                .limit(limit)
                .map(this::toView)
                .toList();
    }

    public DashboardStats stats() {
        List<CaseStudyData> all = store.findAll();
        long total = all.size();
        long published = all.stream().filter(d -> d.getStatus() == CaseStudyStatus.PUBLISHED).count();
        long draft = all.stream().filter(d -> d.getStatus() == CaseStudyStatus.DRAFT).count();
        long featured = all.stream().filter(CaseStudyData::isFeatured).count();
        return new DashboardStats(total, published, draft, featured);
    }

    public CaseStudyView saveForm(CaseStudyForm form, CaseStudyStatus forceStatus) {
        CaseStudyData data;
        String now = LocalDateTime.now().toString();

        if (form.getId() == null) {
            data = new CaseStudyData();
            data.setSlug(generateUniqueSlug(form.getTitle()));
            data.setStatus(CaseStudyStatus.DRAFT);
            data.setCreatedAt(now);
        } else {
            data = store.findById(form.getId())
                    .orElseThrow(() -> new ProjectNotFoundException(String.valueOf(form.getId())));
            if (data.getCreatedAt() == null) {
                data.setCreatedAt(now);
            }
        }

        data.setTitle(form.getTitle());
        data.setSummary(form.getSummary());
        data.setCategory(form.getCategory());
        data.setTools(form.getTools());
        data.setCoverImage(form.getCoverImage());
        data.setDriveUrl(form.getDriveUrl());
        data.setFeatured(form.isFeatured());
        data.setDisplayOrder(form.getDisplayOrder());

        if (forceStatus != null) {
            data.setStatus(forceStatus);
            if (forceStatus == CaseStudyStatus.PUBLISHED && data.getPublishedAt() == null) {
                data.setPublishedAt(now);
            }
        }

        data.setUpdatedAt(now);
        return toView(store.save(data));
    }

    public void publish(Long id) {
        CaseStudyData data = store.findById(id)
                .orElseThrow(() -> new ProjectNotFoundException(String.valueOf(id)));
        data.setStatus(CaseStudyStatus.PUBLISHED);
        if (data.getPublishedAt() == null) {
            data.setPublishedAt(LocalDateTime.now().toString());
        }
        data.setUpdatedAt(LocalDateTime.now().toString());
        store.save(data);
    }

    public void unpublish(Long id) {
        CaseStudyData data = store.findById(id)
                .orElseThrow(() -> new ProjectNotFoundException(String.valueOf(id)));
        data.setStatus(CaseStudyStatus.DRAFT);
        data.setUpdatedAt(LocalDateTime.now().toString());
        store.save(data);
    }

    public void delete(Long id) {
        CaseStudyData data = store.findById(id)
                .orElseThrow(() -> new ProjectNotFoundException(String.valueOf(id)));
        store.deleteBySlug(data.getSlug());
    }

    private String generateUniqueSlug(String title) {
        String base = slugify(title);
        String candidate = base;
        int suffix = 2;
        while (store.findBySlug(candidate).isPresent()) {
            candidate = base + "-" + suffix;
            suffix++;
        }
        return candidate;
    }

    private String slugify(String input) {
        if (input == null) return "project";
        String s = input.toLowerCase()
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-+", "")
                .replaceAll("-+$", "")
                .replaceAll("-{2,}", "-");
        if (s.isBlank()) s = "project";
        if (s.length() > 100) {
            s = s.substring(0, 100).replaceAll("-+$", "");
        }
        return s;
    }

    private CaseStudyStatus parseStatus(String s) {
        if (s == null || s.isBlank()) return null;
        try {
            return CaseStudyStatus.valueOf(s.toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private String safeLower(String s) {
        return s == null ? "" : s.toLowerCase();
    }

    private LocalDateTime parseDateTime(String s) {
        if (s == null || s.isBlank()) return null;
        try {
            return LocalDateTime.parse(s);
        } catch (Exception e) {
            return null;
        }
    }

    private CaseStudyView toView(CaseStudyData d) {
        return new CaseStudyView(
                d.getId(),
                d.getSlug(),
                d.getTitle(),
                d.getSummary(),
                d.getCategory(),
                d.getTools(),
                d.getCoverImage(),
                d.getDriveUrl(),
                d.isFeatured(),
                d.getDisplayOrder(),
                d.getStatus(),
                parseDateTime(d.getPublishedAt()),
                parseDateTime(d.getUpdatedAt())
        );
    }

    private CaseStudyForm toForm(CaseStudyData d) {
        CaseStudyForm f = new CaseStudyForm();
        f.setId(d.getId());
        f.setTitle(d.getTitle());
        f.setSummary(d.getSummary());
        f.setCategory(d.getCategory());
        f.setTools(d.getTools());
        f.setCoverImage(d.getCoverImage());
        f.setDriveUrl(d.getDriveUrl());
        f.setFeatured(d.isFeatured());
        f.setDisplayOrder(d.getDisplayOrder());
        return f;
    }
}