package com.portfolio.grcportfolio.model.site;

import java.util.ArrayList;
import java.util.List;

/** Sticky header / primary navigation settings. */
public class HeaderSettings {

    private String brandText;
    private String tagline;
    private boolean showTagline = true;
    private boolean showYear = true;
    private String logoAssetId;
    private List<NavItem> nav = new ArrayList<>();

    public String getBrandText() { return brandText; }
    public void setBrandText(String brandText) { this.brandText = brandText; }

    public String getTagline() { return tagline; }
    public void setTagline(String tagline) { this.tagline = tagline; }

    public boolean isShowTagline() { return showTagline; }
    public void setShowTagline(boolean showTagline) { this.showTagline = showTagline; }

    public boolean isShowYear() { return showYear; }
    public void setShowYear(boolean showYear) { this.showYear = showYear; }

    public String getLogoAssetId() { return logoAssetId; }
    public void setLogoAssetId(String logoAssetId) { this.logoAssetId = logoAssetId; }

    public List<NavItem> getNav() { return nav; }
    public void setNav(List<NavItem> nav) { this.nav = nav; }
}
