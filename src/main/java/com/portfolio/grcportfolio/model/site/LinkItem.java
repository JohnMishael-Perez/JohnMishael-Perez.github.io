package com.portfolio.grcportfolio.model.site;

/** A labelled link used in the contact section and footer. */
public class LinkItem {

    private String id;
    private String label;
    private String href;
    private String icon;
    private String kind;
    private boolean visible = true;

    public LinkItem() {}

    public LinkItem(String id, String label, String href, String icon, String kind, boolean visible) {
        this.id = id;
        this.label = label;
        this.href = href;
        this.icon = icon;
        this.kind = kind;
        this.visible = visible;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }

    public String getHref() { return href; }
    public void setHref(String href) { this.href = href; }

    public String getIcon() { return icon; }
    public void setIcon(String icon) { this.icon = icon; }

    public String getKind() { return kind; }
    public void setKind(String kind) { this.kind = kind; }

    public boolean isVisible() { return visible; }
    public void setVisible(boolean visible) { this.visible = visible; }
}
