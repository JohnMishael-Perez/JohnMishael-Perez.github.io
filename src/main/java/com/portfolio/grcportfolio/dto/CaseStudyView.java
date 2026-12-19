package com.portfolio.grcportfolio.dto;

import com.portfolio.grcportfolio.model.CaseStudyStatus;
import java.time.LocalDateTime;

public record CaseStudyView(
        Long id,
        String slug,
        String title,
        String summary,
        String category,
        String tools,
        String coverImage,
        String driveUrl,
        boolean featured,
        int displayOrder,
        CaseStudyStatus status,
        LocalDateTime publishedAt,
        LocalDateTime updatedAt
) {}