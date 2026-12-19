package com.portfolio.grcportfolio.service;

import com.portfolio.grcportfolio.model.site.DesignTokens;
import java.util.Map;
import org.springframework.stereotype.Component;

/**
 * Renders validated design tokens into a tiny stylesheet of CSS custom
 * properties. Values are re-checked here (hex regex, approved fonts, bounded
 * numbers) so no arbitrary CSS can ever be emitted.
 */
@Component
public class ThemeCssRenderer {

    private static final Map<String, String> FONT_STACKS = Map.of(
            "Anton", "'Anton', sans-serif",
            "Inter", "'Inter', sans-serif",
            "Source Code Pro", "'Source Code Pro', monospace"
    );

    public String render(DesignTokens design) {
        DesignTokens d = design == null ? new DesignTokens() : design;
        DesignTokens.Colors c = d.getColors() == null ? new DesignTokens.Colors() : d.getColors();
        DesignTokens.Typography t = d.getTypography() == null ? new DesignTokens.Typography() : d.getTypography();
        DesignTokens.Layout l = d.getLayout() == null ? new DesignTokens.Layout() : d.getLayout();

        StringBuilder sb = new StringBuilder();
        sb.append("/* Generated from validated design tokens. */\n:root {\n");
        rgb(sb, "--c-primary", c.getPrimary(), "255 77 10");
        rgb(sb, "--c-secondary", c.getSecondary(), "43 42 42");
        rgb(sb, "--c-accent", c.getAccent(), "251 191 36");
        rgb(sb, "--c-background", c.getBackground(), "21 21 21");
        rgb(sb, "--c-alternate", c.getAlternateBackground(), "28 27 27");
        rgb(sb, "--c-text", c.getText(), "255 255 255");
        rgb(sb, "--c-muted", c.getMutedText(), "160 160 160");
        rgb(sb, "--c-border", c.getBorder(), "51 51 51");
        rgb(sb, "--c-button-bg", c.getButtonBackground(), "255 77 10");
        rgb(sb, "--c-button-text", c.getButtonText(), "21 21 21");

        sb.append("  --font-heading: ").append(font(t.getHeadingFont(), "'Anton', sans-serif")).append(";\n");
        sb.append("  --font-body: ").append(font(t.getBodyFont(), "'Inter', sans-serif")).append(";\n");
        sb.append("  --font-mono: ").append(font(t.getMonoFont(), "'Source Code Pro', monospace")).append(";\n");
        sb.append("  --heading-scale: ").append(doubleRange(t.getHeadingScale(), 0.8, 1.4, 1.0)).append(";\n");
        sb.append("  --font-size-body: ").append(intRange(t.getBodySizePx(), 12, 20, 14)).append("px;\n");
        sb.append("  --line-height-body: ").append(doubleRange(t.getLineHeight(), 1.2, 2.0, 1.5)).append(";\n");
        int weight = t.getHeadingWeight();
        if (weight != 400 && weight != 600 && weight != 700) weight = 400;
        sb.append("  --heading-weight: ").append(weight).append(";\n");

        sb.append("  --max-width: ").append(intRange(l.getMaxWidthPx(), 960, 1600, 1280)).append("px;\n");
        sb.append("  --section-spacing: ").append(intRange(l.getSectionSpacingPx(), 0, 200, 80)).append("px;\n");
        sb.append("  --inner-padding: ").append(intRange(l.getInnerPaddingPx(), 0, 120, 48)).append("px;\n");
        sb.append("  --card-gap: ").append(intRange(l.getCardGapPx(), 0, 64, 24)).append("px;\n");
        sb.append("  --radius-card: ").append(intRange(l.getCardRadiusPx(), 0, 48, 2)).append("px;\n");
        sb.append("  --radius-button: ").append(intRange(l.getButtonRadiusPx(), 0, 48, 2)).append("px;\n");
        sb.append("  --radius-image: ").append(intRange(l.getImageRadiusPx(), 0, 48, 2)).append("px;\n");
        sb.append("  --border-width: ").append(intRange(l.getBorderWidthPx(), 0, 4, 1)).append("px;\n");
        sb.append("  --container-margin: ")
                .append("left".equals(l.getAlign()) ? "0 auto 0 0" : "0 auto").append(";\n");
        sb.append("}\n");
        return sb.toString();
    }

    private void rgb(StringBuilder sb, String name, String hex, String fallback) {
        String value = fallback;
        if (hex != null && hex.matches("^#[0-9a-fA-F]{6}$")) {
            int r = Integer.parseInt(hex.substring(1, 3), 16);
            int g = Integer.parseInt(hex.substring(3, 5), 16);
            int b = Integer.parseInt(hex.substring(5, 7), 16);
            value = r + " " + g + " " + b;
        }
        sb.append("  ").append(name).append(": ").append(value).append(";\n");
    }

    private String font(String name, String fallback) {
        return name == null ? fallback : FONT_STACKS.getOrDefault(name, fallback);
    }

    private int intRange(int value, int min, int max, int dflt) {
        return value < min || value > max ? dflt : value;
    }

    private String doubleRange(double value, double min, double max, double dflt) {
        double v = value < min || value > max ? dflt : value;
        return String.valueOf(v);
    }
}
