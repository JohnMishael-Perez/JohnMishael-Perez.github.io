package com.portfolio.grcportfolio.model.site;

import java.util.ArrayList;
import java.util.List;

/**
 * Root of the editable website content (draft and published versions are
 * stored in separate JSON files under data/site-content/).
 * Project cards remain in the existing data/case-studies store.
 */
public class SiteContent {

    private int schemaVersion = 1;
    private SiteMeta meta = new SiteMeta();
    private SiteSeo seo = new SiteSeo();
    private HeaderSettings header = new HeaderSettings();
    private List<SiteSection> sections = new ArrayList<>();
    private FooterSettings footer = new FooterSettings();
    private DesignTokens design = new DesignTokens();

    public int getSchemaVersion() { return schemaVersion; }
    public void setSchemaVersion(int schemaVersion) { this.schemaVersion = schemaVersion; }

    public SiteMeta getMeta() { return meta; }
    public void setMeta(SiteMeta meta) { this.meta = meta; }

    public SiteSeo getSeo() { return seo; }
    public void setSeo(SiteSeo seo) { this.seo = seo; }

    public HeaderSettings getHeader() { return header; }
    public void setHeader(HeaderSettings header) { this.header = header; }

    public List<SiteSection> getSections() { return sections; }
    public void setSections(List<SiteSection> sections) { this.sections = sections; }

    public FooterSettings getFooter() { return footer; }
    public void setFooter(FooterSettings footer) { this.footer = footer; }

    public DesignTokens getDesign() { return design; }
    public void setDesign(DesignTokens design) { this.design = design; }
}
