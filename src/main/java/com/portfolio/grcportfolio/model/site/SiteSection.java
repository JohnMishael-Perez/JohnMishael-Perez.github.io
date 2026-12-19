package com.portfolio.grcportfolio.model.site;

import java.util.ArrayList;
import java.util.List;

/**
 * One website section. The {@code id} doubles as the HTML anchor
 * (e.g. id "projects" renders id="projects" and nav href "#projects").
 * Type-specific payloads are stored in the optional fields below; only the
 * fields that apply to the section's type are used by the renderer/panels.
 */
public class SiteSection {

    private String id;
    private SiteSectionType type = SiteSectionType.TEXT;
    private String label;
    private boolean visible = true;
    private String layout = "default";
    private String backgroundToken = "background";
    private String textAlign = "left";

    // Type-specific payloads
    private HeroContent hero;
    private AboutContent about;
    private ProjectsSection projects;
    private SkillsContent skills;
    private BackgroundContent background;
    private ContactContent contact;

    // Simple / custom sections
    private String heading;
    private String description;
    private String imageAssetId;
    private String imageAlt;
    private String imagePosition = "left";
    private String quoteText;
    private String quoteAttribution;
    private ButtonSpec button;
    private List<StatItem> stats = new ArrayList<>();
    private List<GalleryItem> gallery = new ArrayList<>();
    private List<ContentBlock> blocks = new ArrayList<>();

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public SiteSectionType getType() { return type; }
    public void setType(SiteSectionType type) { this.type = type; }

    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }

    public boolean isVisible() { return visible; }
    public void setVisible(boolean visible) { this.visible = visible; }

    public String getLayout() { return layout; }
    public void setLayout(String layout) { this.layout = layout; }

    public String getBackgroundToken() { return backgroundToken; }
    public void setBackgroundToken(String backgroundToken) { this.backgroundToken = backgroundToken; }

    public String getTextAlign() { return textAlign; }
    public void setTextAlign(String textAlign) { this.textAlign = textAlign; }

    public HeroContent getHero() { return hero; }
    public void setHero(HeroContent hero) { this.hero = hero; }

    public AboutContent getAbout() { return about; }
    public void setAbout(AboutContent about) { this.about = about; }

    public ProjectsSection getProjects() { return projects; }
    public void setProjects(ProjectsSection projects) { this.projects = projects; }

    public SkillsContent getSkills() { return skills; }
    public void setSkills(SkillsContent skills) { this.skills = skills; }

    public BackgroundContent getBackground() { return background; }
    public void setBackground(BackgroundContent background) { this.background = background; }

    public ContactContent getContact() { return contact; }
    public void setContact(ContactContent contact) { this.contact = contact; }

    public String getHeading() { return heading; }
    public void setHeading(String heading) { this.heading = heading; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getImageAssetId() { return imageAssetId; }
    public void setImageAssetId(String imageAssetId) { this.imageAssetId = imageAssetId; }

    public String getImageAlt() { return imageAlt; }
    public void setImageAlt(String imageAlt) { this.imageAlt = imageAlt; }

    public String getImagePosition() { return imagePosition; }
    public void setImagePosition(String imagePosition) { this.imagePosition = imagePosition; }

    public String getQuoteText() { return quoteText; }
    public void setQuoteText(String quoteText) { this.quoteText = quoteText; }

    public String getQuoteAttribution() { return quoteAttribution; }
    public void setQuoteAttribution(String quoteAttribution) { this.quoteAttribution = quoteAttribution; }

    public ButtonSpec getButton() { return button; }
    public void setButton(ButtonSpec button) { this.button = button; }

    public List<StatItem> getStats() { return stats; }
    public void setStats(List<StatItem> stats) { this.stats = stats; }

    public List<GalleryItem> getGallery() { return gallery; }
    public void setGallery(List<GalleryItem> gallery) { this.gallery = gallery; }

    public List<ContentBlock> getBlocks() { return blocks; }
    public void setBlocks(List<ContentBlock> blocks) { this.blocks = blocks; }
}
