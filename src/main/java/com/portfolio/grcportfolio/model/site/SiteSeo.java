package com.portfolio.grcportfolio.model.site;

/** Basic SEO / page metadata for the public homepage. */
public class SiteSeo {

    private String title;
    private String description;
    private String imageAssetId;

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getImageAssetId() { return imageAssetId; }
    public void setImageAssetId(String imageAssetId) { this.imageAssetId = imageAssetId; }
}
