package com.portfolio.grcportfolio.store;

import com.portfolio.grcportfolio.model.CaseStudyData;
import com.portfolio.grcportfolio.model.CaseStudyStatus;
import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

@Component
public class FileCaseStudyStore {

    private static final String SLUG_PATTERN = "^[a-z0-9-]+$";

    private final Path dataDir;
    private final ObjectMapper objectMapper;
    private final Object lock = new Object();

    public FileCaseStudyStore(@Value("${app.data.dir:./data/case-studies}") String dataDir) {
        this.dataDir = Path.of(dataDir).toAbsolutePath().normalize();
        this.objectMapper = JsonMapper.builder().build();
    }

    @PostConstruct
    public void init() {
        synchronized (lock) {
            try {
                Files.createDirectories(dataDir);
                long count;
                try (Stream<Path> s = Files.list(dataDir)) {
                    count = s.filter(p -> p.getFileName().toString().endsWith(".json")).count();
                }
                if (count == 0) {
                    copySeedFromClasspath();
                }
            } catch (IOException e) {
                throw new IllegalStateException("Cannot initialize data directory " + dataDir, e);
            }
        }
    }

    public List<CaseStudyData> findAll() {
        synchronized (lock) {
            List<CaseStudyData> results = new ArrayList<>();
            if (!Files.exists(dataDir)) return results;
            try (Stream<Path> s = Files.list(dataDir)) {
                s.filter(p -> p.getFileName().toString().endsWith(".json"))
                        .forEach(p -> results.add(readFile(p)));
            } catch (IOException e) {
                throw new IllegalStateException("Could not read case studies", e);
            }
            return results;
        }
    }

    public Optional<CaseStudyData> findBySlug(String slug) {
        validateSlug(slug);
        synchronized (lock) {
            Path p = safePath(slug);
            if (!Files.exists(p)) return Optional.empty();
            return Optional.of(readFile(p));
        }
    }

    public Optional<CaseStudyData> findById(Long id) {
        if (id == null) return Optional.empty();
        return findAll().stream().filter(d -> id.equals(d.getId())).findFirst();
    }

    public CaseStudyData save(CaseStudyData data) {
        validateSlug(data.getSlug());
        synchronized (lock) {
            if (data.getId() == null) {
                data.setId(nextId());
            }
            normalize(data);
            Path target = safePath(data.getSlug());
            try {
                Files.createDirectories(dataDir);
                String json = objectMapper.writeValueAsString(data);
                Path tmp = Files.createTempFile(dataDir, "case-study-", ".tmp");
                Files.writeString(tmp, json);
                try {
                    Files.move(tmp, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
                } catch (AtomicMoveNotSupportedException e) {
                    Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING);
                }
            } catch (Exception e) {
                throw new IllegalStateException("Could not save case study " + data.getSlug(), e);
            }
            return data;
        }
    }

    public void deleteBySlug(String slug) {
        validateSlug(slug);
        synchronized (lock) {
            try {
                Files.deleteIfExists(safePath(slug));
            } catch (IOException e) {
                throw new IllegalStateException("Could not delete " + slug, e);
            }
        }
    }

    private long nextId() {
        return findAll().stream()
                .map(CaseStudyData::getId)
                .filter(Objects::nonNull)
                .max(Long::compareTo)
                .orElse(0L) + 1L;
    }

    private void validateSlug(String slug) {
        if (slug == null || !slug.matches(SLUG_PATTERN)) {
            throw new IllegalArgumentException("Invalid slug: only lowercase letters, digits, and hyphens are allowed");
        }
    }

    private Path safePath(String slug) {
        Path resolved = dataDir.resolve(slug + ".json").normalize();
        if (!resolved.startsWith(dataDir)) {
            throw new IllegalArgumentException("Invalid slug path");
        }
        return resolved;
    }

    private CaseStudyData readFile(Path p) {
        try {
            String json = Files.readString(p);
            CaseStudyData data = objectMapper.readValue(json, CaseStudyData.class);
            normalize(data);
            return data;
        } catch (Exception e) {
            throw new IllegalStateException("Could not read case study file " + p, e);
        }
    }

    private void normalize(CaseStudyData data) {
        if (data.getStatus() == null) data.setStatus(CaseStudyStatus.DRAFT);
    }

    private void copySeedFromClasspath() throws IOException {
        ResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
        Resource[] resources = resolver.getResources("classpath*:data/case-studies/*.json");
        for (Resource res : resources) {
            if (!res.exists() || res.getFilename() == null) continue;
            Path target = dataDir.resolve(res.getFilename()).normalize();
            if (!target.startsWith(dataDir)) continue;
            try (InputStream in = res.getInputStream()) {
                Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
            }
        }
    }
}