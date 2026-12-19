package com.portfolio.grcportfolio.model.site;

/**
 * Every section type the public site can render. HERO/ABOUT/PROJECTS/SKILLS/
 * BACKGROUND/CONTACT are the built-in homepage sections; the remaining types
 * are the controlled custom-section templates the owner can add in the
 * Website Builder.
 */
public enum SiteSectionType {

    HERO("Hero", false),
    ABOUT("About / Introduction", false),
    PROJECTS("Projects & Labs", false),
    SKILLS("Skills", false),
    BACKGROUND("Background", false),
    CONTACT("Contact", false),
    TEXT("Text Section", true),
    IMAGE_TEXT("Image and Text", true),
    GALLERY("Image Gallery", true),
    STATS("Highlights / Statistics", true),
    QUOTE("Quote", true),
    CTA("Call to Action", true),
    CATEGORY_LIST("Categories List", true),
    CUSTOM_BLOCKS("Custom Content", true);

    private final String displayName;
    private final boolean addable;

    SiteSectionType(String displayName, boolean addable) {
        this.displayName = displayName;
        this.addable = addable;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean isAddable() {
        return addable;
    }
}
