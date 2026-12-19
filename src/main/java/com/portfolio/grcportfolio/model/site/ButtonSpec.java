package com.portfolio.grcportfolio.model.site;

/** A button/link call to action. href validated: #anchor or https://. */
public class ButtonSpec {

    private String label;
    private String href;

    public ButtonSpec() {}

    public ButtonSpec(String label, String href) {
        this.label = label;
        this.href = href;
    }

    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }

    public String getHref() { return href; }
    public void setHref(String href) { this.href = href; }

    public boolean hasContent() {
        return (label != null && !label.isBlank()) || (href != null && !href.isBlank());
    }
}
