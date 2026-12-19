package com.portfolio.grcportfolio.model.site;

import java.util.ArrayList;
import java.util.List;

/**
 * Skills / categories section. Used by SKILLS and CATEGORY_LIST sections.
 * Levels are owner-chosen labels (APPLIED / FAMILIAR / LEARNING / PLANNED) —
 * no automatic proficiency percentages.
 */
public class SkillsContent {

    private String eyebrow;
    private String title;
    private String intro;
    private boolean showLegend = true;
    private List<SkillGroup> groups = new ArrayList<>();

    public String getEyebrow() { return eyebrow; }
    public void setEyebrow(String eyebrow) { this.eyebrow = eyebrow; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getIntro() { return intro; }
    public void setIntro(String intro) { this.intro = intro; }

    public boolean isShowLegend() { return showLegend; }
    public void setShowLegend(boolean showLegend) { this.showLegend = showLegend; }

    public List<SkillGroup> getGroups() { return groups; }
    public void setGroups(List<SkillGroup> groups) { this.groups = groups; }

    public static class SkillGroup {

        private String id;
        private String name;
        private String code;
        private String icon;
        private String display = "chips";
        private List<SkillItem> items = new ArrayList<>();

        public String getId() { return id; }
        public void setId(String id) { this.id = id; }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public String getCode() { return code; }
        public void setCode(String code) { this.code = code; }

        public String getIcon() { return icon; }
        public void setIcon(String icon) { this.icon = icon; }

        public String getDisplay() { return display; }
        public void setDisplay(String display) { this.display = display; }

        public List<SkillItem> getItems() { return items; }
        public void setItems(List<SkillItem> items) { this.items = items; }
    }

    public static class SkillItem {

        private String label;
        private String level;

        public SkillItem() {}

        public SkillItem(String label, String level) {
            this.label = label;
            this.level = level;
        }

        public String getLabel() { return label; }
        public void setLabel(String label) { this.label = label; }

        public String getLevel() { return level; }
        public void setLevel(String level) { this.level = level; }
    }
}
