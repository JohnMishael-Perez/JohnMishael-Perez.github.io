package com.portfolio.grcportfolio.model.site;

/** A header navigation entry. href is validated: #anchor or https:// only. */
public class NavItem {

    private String id;
    private String label;
    private String href;
    private boolean visible = true;

    public NavItem() {}

    public NavItem(String id, String label, String href, boolean visible) {
        this.id = id;
        this.label = label;
        this.href = href;
        this.visible = visible;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }

    public String getHref() { return href; }
    public void setHref(String href) { this.href = href; }

    public boolean isVisible() { return visible; }
    public void setVisible(boolean visible) { this.visible = visible; }
}
