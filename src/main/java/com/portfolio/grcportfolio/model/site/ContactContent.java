package com.portfolio.grcportfolio.model.site;

import java.util.ArrayList;
import java.util.List;

/**
 * Contact section. The contact form keeps its mailto: behaviour — the labels
 * and the destination email are editable, nothing is submitted server-side.
 */
public class ContactContent {

    private String eyebrow;
    private String title;
    private String intro;
    private String email;
    private String githubUrl;
    private List<LinkItem> links = new ArrayList<>();

    private boolean showIntro = true;
    private boolean showForm = true;

    private String formTitle;
    private String formSubtitle;
    private String formNameLabel;
    private String formNamePlaceholder;
    private String formEmailLabel;
    private String formEmailPlaceholder;
    private String formMessageLabel;
    private String formMessagePlaceholder;
    private String formButtonLabel;

    public String getEyebrow() { return eyebrow; }
    public void setEyebrow(String eyebrow) { this.eyebrow = eyebrow; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getIntro() { return intro; }
    public void setIntro(String intro) { this.intro = intro; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getGithubUrl() { return githubUrl; }
    public void setGithubUrl(String githubUrl) { this.githubUrl = githubUrl; }

    public List<LinkItem> getLinks() { return links; }
    public void setLinks(List<LinkItem> links) { this.links = links; }

    public boolean isShowIntro() { return showIntro; }
    public void setShowIntro(boolean showIntro) { this.showIntro = showIntro; }

    public boolean isShowForm() { return showForm; }
    public void setShowForm(boolean showForm) { this.showForm = showForm; }

    public String getFormTitle() { return formTitle; }
    public void setFormTitle(String formTitle) { this.formTitle = formTitle; }

    public String getFormSubtitle() { return formSubtitle; }
    public void setFormSubtitle(String formSubtitle) { this.formSubtitle = formSubtitle; }

    public String getFormNameLabel() { return formNameLabel; }
    public void setFormNameLabel(String formNameLabel) { this.formNameLabel = formNameLabel; }

    public String getFormNamePlaceholder() { return formNamePlaceholder; }
    public void setFormNamePlaceholder(String formNamePlaceholder) { this.formNamePlaceholder = formNamePlaceholder; }

    public String getFormEmailLabel() { return formEmailLabel; }
    public void setFormEmailLabel(String formEmailLabel) { this.formEmailLabel = formEmailLabel; }

    public String getFormEmailPlaceholder() { return formEmailPlaceholder; }
    public void setFormEmailPlaceholder(String formEmailPlaceholder) { this.formEmailPlaceholder = formEmailPlaceholder; }

    public String getFormMessageLabel() { return formMessageLabel; }
    public void setFormMessageLabel(String formMessageLabel) { this.formMessageLabel = formMessageLabel; }

    public String getFormMessagePlaceholder() { return formMessagePlaceholder; }
    public void setFormMessagePlaceholder(String formMessagePlaceholder) { this.formMessagePlaceholder = formMessagePlaceholder; }

    public String getFormButtonLabel() { return formButtonLabel; }
    public void setFormButtonLabel(String formButtonLabel) { this.formButtonLabel = formButtonLabel; }
}
