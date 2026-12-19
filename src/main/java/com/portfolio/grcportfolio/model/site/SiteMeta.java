package com.portfolio.grcportfolio.model.site;

/** Timestamps describing when a site-content file was last saved/published. */
public class SiteMeta {

    private String updatedAt;
    private String publishedAt;

    public String getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }

    public String getPublishedAt() { return publishedAt; }
    public void setPublishedAt(String publishedAt) { this.publishedAt = publishedAt; }
}
