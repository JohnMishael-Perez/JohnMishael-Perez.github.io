package com.portfolio.grcportfolio.dto;

import jakarta.validation.constraints.*;

public class CaseStudyForm {

    private Long id;

    @NotBlank(message = "Title is required")
    @Size(max = 200, message = "Title must be 200 characters or fewer")
    private String title;

    @NotBlank(message = "Description is required")
    @Size(max = 1000, message = "Description must be 1000 characters or fewer")
    private String summary;

    @Size(max = 100)
    private String category;

    @Size(max = 500)
    private String tools;

    @Size(max = 500)
    @Pattern(
            regexp = "^$|^(/[a-zA-Z0-9_-][a-zA-Z0-9_.-]*)+$|^https?://[^\\s]+$",
            message = "Preview image must be a local path like /images/foo.jpg or an http(s) URL"
    )
    private String coverImage;

    @NotBlank(message = "Google Drive link is required")
    @Size(max = 1000)
    @Pattern(
            regexp = "^https://(drive|docs)\\.google\\.com/.*$",
            message = "Must be a Google Drive or Google Docs URL starting with https://drive.google.com/ or https://docs.google.com/"
    )
    private String driveUrl;

    private boolean featured = false;

    @Min(0)
    private int displayOrder = 0;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getTools() { return tools; }
    public void setTools(String tools) { this.tools = tools; }

    public String getCoverImage() { return coverImage; }
    public void setCoverImage(String coverImage) { this.coverImage = coverImage; }

    public String getDriveUrl() { return driveUrl; }
    public void setDriveUrl(String driveUrl) { this.driveUrl = driveUrl; }

    public boolean isFeatured() { return featured; }
    public void setFeatured(boolean featured) { this.featured = featured; }

    public int getDisplayOrder() { return displayOrder; }
    public void setDisplayOrder(int displayOrder) { this.displayOrder = displayOrder; }
}