package com.portfolio.grcportfolio.exception;

/**
 * Thrown when a case study slug does not resolve to a known project.
 */
public class ProjectNotFoundException extends RuntimeException {

    private final String slug;

    public ProjectNotFoundException(String slug) {
        super("Case study '" + slug + "' was not found.");
        this.slug = slug;
    }

    public String getSlug() {
        return slug;
    }
}