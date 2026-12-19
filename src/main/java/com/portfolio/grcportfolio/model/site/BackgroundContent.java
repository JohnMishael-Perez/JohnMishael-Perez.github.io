package com.portfolio.grcportfolio.model.site;

import java.util.ArrayList;
import java.util.List;

/**
 * Background / foundation section: owner-provided cards with entries.
 * Nothing here is auto-generated; the owner supplies every entry.
 */
public class BackgroundContent {

    private String eyebrow;
    private String title;
    private List<BackgroundCard> cards = new ArrayList<>();

    public String getEyebrow() { return eyebrow; }
    public void setEyebrow(String eyebrow) { this.eyebrow = eyebrow; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public List<BackgroundCard> getCards() { return cards; }
    public void setCards(List<BackgroundCard> cards) { this.cards = cards; }

    public static class BackgroundCard {

        private String id;
        private String badge;
        private String title;
        private String icon;
        private String style = "list";
        private List<BackgroundEntry> entries = new ArrayList<>();

        public String getId() { return id; }
        public void setId(String id) { this.id = id; }

        public String getBadge() { return badge; }
        public void setBadge(String badge) { this.badge = badge; }

        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }

        public String getIcon() { return icon; }
        public void setIcon(String icon) { this.icon = icon; }

        public String getStyle() { return style; }
        public void setStyle(String style) { this.style = style; }

        public List<BackgroundEntry> getEntries() { return entries; }
        public void setEntries(List<BackgroundEntry> entries) { this.entries = entries; }
    }

    public static class BackgroundEntry {

        private String label;
        private String heading;
        private String body;
        private String badge;

        public String getLabel() { return label; }
        public void setLabel(String label) { this.label = label; }

        public String getHeading() { return heading; }
        public void setHeading(String heading) { this.heading = heading; }

        public String getBody() { return body; }
        public void setBody(String body) { this.body = body; }

        public String getBadge() { return badge; }
        public void setBadge(String badge) { this.badge = badge; }
    }
}
