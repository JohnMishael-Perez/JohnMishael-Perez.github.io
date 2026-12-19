package com.portfolio.grcportfolio.model.site;

/**
 * Approved global design tokens. Values are validated (hex colors, approved
 * font families, bounded numbers) and rendered into /css/theme.css as CSS
 * custom properties — never as arbitrary CSS.
 */
public class DesignTokens {

    private String preset = "editorial";
    private Colors colors = new Colors();
    private Typography typography = new Typography();
    private Layout layout = new Layout();

    public String getPreset() { return preset; }
    public void setPreset(String preset) { this.preset = preset; }

    public Colors getColors() { return colors; }
    public void setColors(Colors colors) { this.colors = colors; }

    public Typography getTypography() { return typography; }
    public void setTypography(Typography typography) { this.typography = typography; }

    public Layout getLayout() { return layout; }
    public void setLayout(Layout layout) { this.layout = layout; }

    public static class Colors {
        private String primary = "#FF4D0A";
        private String secondary = "#2B2A2A";
        private String accent = "#FBBF24";
        private String background = "#151515";
        private String alternateBackground = "#1C1B1B";
        private String text = "#FFFFFF";
        private String mutedText = "#A0A0A0";
        private String border = "#333333";
        private String buttonBackground = "#FF4D0A";
        private String buttonText = "#151515";

        public String getPrimary() { return primary; }
        public void setPrimary(String v) { this.primary = v; }
        public String getSecondary() { return secondary; }
        public void setSecondary(String v) { this.secondary = v; }
        public String getAccent() { return accent; }
        public void setAccent(String v) { this.accent = v; }
        public String getBackground() { return background; }
        public void setBackground(String v) { this.background = v; }
        public String getAlternateBackground() { return alternateBackground; }
        public void setAlternateBackground(String v) { this.alternateBackground = v; }
        public String getText() { return text; }
        public void setText(String v) { this.text = v; }
        public String getMutedText() { return mutedText; }
        public void setMutedText(String v) { this.mutedText = v; }
        public String getBorder() { return border; }
        public void setBorder(String v) { this.border = v; }
        public String getButtonBackground() { return buttonBackground; }
        public void setButtonBackground(String v) { this.buttonBackground = v; }
        public String getButtonText() { return buttonText; }
        public void setButtonText(String v) { this.buttonText = v; }
    }

    public static class Typography {
        private String headingFont = "Anton";
        private String bodyFont = "Inter";
        private String monoFont = "Source Code Pro";
        private double headingScale = 1.0;
        private int bodySizePx = 14;
        private double lineHeight = 1.5;
        private int headingWeight = 400;

        public String getHeadingFont() { return headingFont; }
        public void setHeadingFont(String v) { this.headingFont = v; }
        public String getBodyFont() { return bodyFont; }
        public void setBodyFont(String v) { this.bodyFont = v; }
        public String getMonoFont() { return monoFont; }
        public void setMonoFont(String v) { this.monoFont = v; }
        public double getHeadingScale() { return headingScale; }
        public void setHeadingScale(double v) { this.headingScale = v; }
        public int getBodySizePx() { return bodySizePx; }
        public void setBodySizePx(int v) { this.bodySizePx = v; }
        public double getLineHeight() { return lineHeight; }
        public void setLineHeight(double v) { this.lineHeight = v; }
        public int getHeadingWeight() { return headingWeight; }
        public void setHeadingWeight(int v) { this.headingWeight = v; }
    }

    public static class Layout {
        private int maxWidthPx = 1280;
        private int sectionSpacingPx = 80;
        private int innerPaddingPx = 48;
        private int cardGapPx = 24;
        private int cardRadiusPx = 2;
        private int buttonRadiusPx = 2;
        private int imageRadiusPx = 2;
        private int borderWidthPx = 1;
        private String align = "center";

        public int getMaxWidthPx() { return maxWidthPx; }
        public void setMaxWidthPx(int v) { this.maxWidthPx = v; }
        public int getSectionSpacingPx() { return sectionSpacingPx; }
        public void setSectionSpacingPx(int v) { this.sectionSpacingPx = v; }
        public int getInnerPaddingPx() { return innerPaddingPx; }
        public void setInnerPaddingPx(int v) { this.innerPaddingPx = v; }
        public int getCardGapPx() { return cardGapPx; }
        public void setCardGapPx(int v) { this.cardGapPx = v; }
        public int getCardRadiusPx() { return cardRadiusPx; }
        public void setCardRadiusPx(int v) { this.cardRadiusPx = v; }
        public int getButtonRadiusPx() { return buttonRadiusPx; }
        public void setButtonRadiusPx(int v) { this.buttonRadiusPx = v; }
        public int getImageRadiusPx() { return imageRadiusPx; }
        public void setImageRadiusPx(int v) { this.imageRadiusPx = v; }
        public int getBorderWidthPx() { return borderWidthPx; }
        public void setBorderWidthPx(int v) { this.borderWidthPx = v; }
        public String getAlign() { return align; }
        public void setAlign(String v) { this.align = v; }
    }
}
