package com.portfolio.grcportfolio.model.site;

import java.util.ArrayList;
import java.util.List;

/**
 * A structured content block. Each block type uses a validated subset of the
 * fields below — arbitrary HTML/CSS/JS can never be stored.
 */
public class ContentBlock {

    private String id;
    private BlockType type;
    private String text;
    private Integer level;
    private List<String> items = new ArrayList<>();
    private String assetId;
    private String alt;
    private String caption;
    private String label;
    private String href;
    private String style;
    private String align;
    private Integer widthPercent;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public BlockType getType() { return type; }
    public void setType(BlockType type) { this.type = type; }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    public Integer getLevel() { return level; }
    public void setLevel(Integer level) { this.level = level; }

    public List<String> getItems() { return items; }
    public void setItems(List<String> items) { this.items = items; }

    public String getAssetId() { return assetId; }
    public void setAssetId(String assetId) { this.assetId = assetId; }

    public String getAlt() { return alt; }
    public void setAlt(String alt) { this.alt = alt; }

    public String getCaption() { return caption; }
    public void setCaption(String caption) { this.caption = caption; }

    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }

    public String getHref() { return href; }
    public void setHref(String href) { this.href = href; }

    public String getStyle() { return style; }
    public void setStyle(String style) { this.style = style; }

    public String getAlign() { return align; }
    public void setAlign(String align) { this.align = align; }

    public Integer getWidthPercent() { return widthPercent; }
    public void setWidthPercent(Integer widthPercent) { this.widthPercent = widthPercent; }
}
