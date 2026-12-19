package com.portfolio.grcportfolio.model.site;

/** A gallery entry referencing a Media Library image. */
public class GalleryItem {

    private String id;
    private String assetId;
    private String alt;
    private String caption;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getAssetId() { return assetId; }
    public void setAssetId(String assetId) { this.assetId = assetId; }

    public String getAlt() { return alt; }
    public void setAlt(String alt) { this.alt = alt; }

    public String getCaption() { return caption; }
    public void setCaption(String caption) { this.caption = caption; }
}
