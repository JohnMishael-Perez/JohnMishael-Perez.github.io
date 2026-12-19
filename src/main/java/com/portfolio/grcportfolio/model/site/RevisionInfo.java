package com.portfolio.grcportfolio.model.site;

/** Summary row for the Revision History page. */
public record RevisionInfo(
        String fileName,
        String publishedAt,
        int sectionCount,
        String preset
) {}
