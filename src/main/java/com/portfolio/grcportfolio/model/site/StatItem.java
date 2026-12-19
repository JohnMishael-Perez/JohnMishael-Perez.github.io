package com.portfolio.grcportfolio.model.site;

/** A highlight / statistic item. Values are owner-provided text, not computed. */
public class StatItem {

    private String id;
    private String value;
    private String label;
    private String description;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getValue() { return value; }
    public void setValue(String value) { this.value = value; }

    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
