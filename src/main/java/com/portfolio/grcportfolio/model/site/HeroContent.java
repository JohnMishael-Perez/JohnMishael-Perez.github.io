package com.portfolio.grcportfolio.model.site;

/** Hero section content and presentation. All text is owner-provided. */
public class HeroContent {

    private String docId;
    private String eyebrow;
    private String displayLine1;
    private String displayLine2;
    private String srHeading;
    private String intro;
    private ButtonSpec primaryButton;
    private ButtonSpec secondaryButton;
    private String profileAssetId;
    private String imageAlt;
    private String imagePosition = "center";
    private String imageFit = "cover";
    private int focalX = 50;
    private int focalY = 50;
    private String presentedBy;
    private String backgroundImageAssetId;

    private boolean showDocId = true;
    private boolean showEyebrow = true;
    private boolean showDecorCards = true;
    private boolean showPortraitCard = true;
    private boolean showIntro = true;
    private boolean showPrimaryButton = true;
    private boolean showSecondaryButton = false;
    private boolean showPresentedBy = true;

    public String getDocId() { return docId; }
    public void setDocId(String docId) { this.docId = docId; }

    public String getEyebrow() { return eyebrow; }
    public void setEyebrow(String eyebrow) { this.eyebrow = eyebrow; }

    public String getDisplayLine1() { return displayLine1; }
    public void setDisplayLine1(String displayLine1) { this.displayLine1 = displayLine1; }

    public String getDisplayLine2() { return displayLine2; }
    public void setDisplayLine2(String displayLine2) { this.displayLine2 = displayLine2; }

    public String getSrHeading() { return srHeading; }
    public void setSrHeading(String srHeading) { this.srHeading = srHeading; }

    public String getIntro() { return intro; }
    public void setIntro(String intro) { this.intro = intro; }

    public ButtonSpec getPrimaryButton() { return primaryButton; }
    public void setPrimaryButton(ButtonSpec primaryButton) { this.primaryButton = primaryButton; }

    public ButtonSpec getSecondaryButton() { return secondaryButton; }
    public void setSecondaryButton(ButtonSpec secondaryButton) { this.secondaryButton = secondaryButton; }

    public String getProfileAssetId() { return profileAssetId; }
    public void setProfileAssetId(String profileAssetId) { this.profileAssetId = profileAssetId; }

    public String getImageAlt() { return imageAlt; }
    public void setImageAlt(String imageAlt) { this.imageAlt = imageAlt; }

    public String getImagePosition() { return imagePosition; }
    public void setImagePosition(String imagePosition) { this.imagePosition = imagePosition; }

    public String getImageFit() { return imageFit; }
    public void setImageFit(String imageFit) { this.imageFit = imageFit; }

    public int getFocalX() { return focalX; }
    public void setFocalX(int focalX) { this.focalX = focalX; }

    public int getFocalY() { return focalY; }
    public void setFocalY(int focalY) { this.focalY = focalY; }

    public String getPresentedBy() { return presentedBy; }
    public void setPresentedBy(String presentedBy) { this.presentedBy = presentedBy; }

    public String getBackgroundImageAssetId() { return backgroundImageAssetId; }
    public void setBackgroundImageAssetId(String backgroundImageAssetId) { this.backgroundImageAssetId = backgroundImageAssetId; }

    public boolean isShowDocId() { return showDocId; }
    public void setShowDocId(boolean showDocId) { this.showDocId = showDocId; }

    public boolean isShowEyebrow() { return showEyebrow; }
    public void setShowEyebrow(boolean showEyebrow) { this.showEyebrow = showEyebrow; }

    public boolean isShowDecorCards() { return showDecorCards; }
    public void setShowDecorCards(boolean showDecorCards) { this.showDecorCards = showDecorCards; }

    public boolean isShowPortraitCard() { return showPortraitCard; }
    public void setShowPortraitCard(boolean showPortraitCard) { this.showPortraitCard = showPortraitCard; }

    public boolean isShowIntro() { return showIntro; }
    public void setShowIntro(boolean showIntro) { this.showIntro = showIntro; }

    public boolean isShowPrimaryButton() { return showPrimaryButton; }
    public void setShowPrimaryButton(boolean showPrimaryButton) { this.showPrimaryButton = showPrimaryButton; }

    public boolean isShowSecondaryButton() { return showSecondaryButton; }
    public void setShowSecondaryButton(boolean showSecondaryButton) { this.showSecondaryButton = showSecondaryButton; }

    public boolean isShowPresentedBy() { return showPresentedBy; }
    public void setShowPresentedBy(boolean showPresentedBy) { this.showPresentedBy = showPresentedBy; }
}
