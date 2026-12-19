package com.portfolio.grcportfolio.model.site;

import java.util.ArrayList;
import java.util.List;

/** Footer settings. copyrightText / brandText may contain the {year} token. */
public class FooterSettings {

    private String brandText;
    private String copyrightText;
    private String tagline;
    private String backgroundToken = "background";
    private boolean visible = true;
    private boolean showYear = true;
    private boolean showTagline = true;
    private boolean showLinks = true;
    private List<LinkItem> links = new ArrayList<>();

    public String getBrandText() { return brandText; }
    public void setBrandText(String brandText) { this.brandText = brandText; }

    public String getCopyrightText() { return copyrightText; }
    public void setCopyrightText(String copyrightText) { this.copyrightText = copyrightText; }

    public String getTagline() { return tagline; }
    public void setTagline(String tagline) { this.tagline = tagline; }

    public String getBackgroundToken() { return backgroundToken; }
    public void setBackgroundToken(String backgroundToken) { this.backgroundToken = backgroundToken; }

    public boolean isVisible() { return visible; }
    public void setVisible(boolean visible) { this.visible = visible; }

    public boolean isShowYear() { return showYear; }
    public void setShowYear(boolean showYear) { this.showYear = showYear; }

    public boolean isShowTagline() { return showTagline; }
    public void setShowTagline(boolean showTagline) { this.showTagline = showTagline; }

    public boolean isShowLinks() { return showLinks; }
    public void setShowLinks(boolean showLinks) { this.showLinks = showLinks; }

    public List<LinkItem> getLinks() { return links; }
    public void setLinks(List<LinkItem> links) { this.links = links; }
}
