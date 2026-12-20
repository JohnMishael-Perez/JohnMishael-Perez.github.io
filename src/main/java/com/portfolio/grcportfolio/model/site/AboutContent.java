package com.portfolio.grcportfolio.model.site;

import java.util.ArrayList;
import java.util.List;

/** About / introduction section. paragraphs and highlights are edited as one per line. */
public class AboutContent {

    private String eyebrow;
    private String title;
    private String description;
    private List<String> paragraphs = new ArrayList<>();
    private List<String> highlights = new ArrayList<>();
    private String imageAssetId;
    private String imageAlt;
    private String imagePosition = "left";
    private boolean showImage = false;
    private ButtonSpec cta = new ButtonSpec();

    public String getEyebrow() { return eyebrow; }
    public void setEyebrow(String eyebrow) { this.eyebrow = eyebrow; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public List<String> getParagraphs() { return paragraphs; }
    public void setParagraphs(List<String> paragraphs) { this.paragraphs = paragraphs; }

    public List<String> getHighlights() { return highlights; }
    public void setHighlights(List<String> highlights) { this.highlights = highlights; }

    public String getImageAssetId() { return imageAssetId; }
    public void setImageAssetId(String imageAssetId) { this.imageAssetId = imageAssetId; }

    public String getImageAlt() { return imageAlt; }
    public void setImageAlt(String imageAlt) { this.imageAlt = imageAlt; }

    public String getImagePosition() { return imagePosition; }
    public void setImagePosition(String imagePosition) { this.imagePosition = imagePosition; }

    public boolean isShowImage() { return showImage; }
    public void setShowImage(boolean showImage) { this.showImage = showImage; }

    public ButtonSpec getCta() { return cta; }
    public void setCta(ButtonSpec cta) { this.cta = cta; }
}
