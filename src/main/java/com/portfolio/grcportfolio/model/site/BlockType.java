package com.portfolio.grcportfolio.model.site;

/**
 * Structured content blocks allowed inside custom sections. No raw HTML,
 * Markdown, CSS, or JavaScript can be stored or rendered.
 */
public enum BlockType {
    HEADING("Heading"),
    PARAGRAPH("Paragraph"),
    BULLET_LIST("Bullet List"),
    NUMBERED_LIST("Numbered List"),
    IMAGE("Image"),
    BUTTON("Button"),
    QUOTE("Quote"),
    DIVIDER("Divider");

    private final String displayName;

    BlockType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
