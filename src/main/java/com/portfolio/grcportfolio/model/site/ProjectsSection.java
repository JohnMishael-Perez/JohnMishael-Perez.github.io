package com.portfolio.grcportfolio.model.site;

import java.util.ArrayList;
import java.util.List;

/**
 * Presentation settings for the Projects & Labs section. The project cards
 * themselves stay in the existing project-card CMS (data/case-studies).
 * {@code projectOrder} holds the owner-chosen card order (case-study ids);
 * cards not listed fall back to the CMS order and are appended at the end.
 */
public class ProjectsSection {

    private String eyebrow;
    private String heading;
    private String description;
    private String noteHeading;
    private String noteText;
    private String emptyText;
    private int columns = 3;
    private String imageAspect = "wide";
    private boolean showCategory = true;
    private boolean showTools = true;
    private boolean showUpdated = true;
    private boolean showNote = true;
    private List<String> projectOrder = new ArrayList<>();

    public String getEyebrow() { return eyebrow; }
    public void setEyebrow(String eyebrow) { this.eyebrow = eyebrow; }

    public String getHeading() { return heading; }
    public void setHeading(String heading) { this.heading = heading; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getNoteHeading() { return noteHeading; }
    public void setNoteHeading(String noteHeading) { this.noteHeading = noteHeading; }

    public String getNoteText() { return noteText; }
    public void setNoteText(String noteText) { this.noteText = noteText; }

    public String getEmptyText() { return emptyText; }
    public void setEmptyText(String emptyText) { this.emptyText = emptyText; }

    public int getColumns() { return columns; }
    public void setColumns(int columns) { this.columns = columns; }

    public String getImageAspect() { return imageAspect; }
    public void setImageAspect(String imageAspect) { this.imageAspect = imageAspect; }

    public boolean isShowCategory() { return showCategory; }
    public void setShowCategory(boolean showCategory) { this.showCategory = showCategory; }

    public boolean isShowTools() { return showTools; }
    public void setShowTools(boolean showTools) { this.showTools = showTools; }

    public boolean isShowUpdated() { return showUpdated; }
    public void setShowUpdated(boolean showUpdated) { this.showUpdated = showUpdated; }

    public boolean isShowNote() { return showNote; }
    public void setShowNote(boolean showNote) { this.showNote = showNote; }

    public List<String> getProjectOrder() { return projectOrder; }
    public void setProjectOrder(List<String> projectOrder) { this.projectOrder = projectOrder; }
}
