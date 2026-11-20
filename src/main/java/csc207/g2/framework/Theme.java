package csc207.g2.framework;

import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.fonts.inter.FlatInterFont;
import com.formdev.flatlaf.themes.FlatMacDarkLaf;
import com.formdev.flatlaf.themes.FlatMacLightLaf;

import java.util.Map;

/**
 * App-wide look and feel, built on FlatLaf. Call {@link #install()} before creating any Swing components.
 */
public final class Theme {

    /** Canopy's brand color; FlatLaf derives focus rings, selections and primary buttons from it. */
    public static final String ACCENT_COLOR = "#2E7D5B";

    private static boolean dark;

    private Theme() {
    }

    public static void install() {
        FlatInterFont.install();
        FlatLaf.setPreferredFontFamily(FlatInterFont.FAMILY);
        FlatLaf.setPreferredLightFontFamily(FlatInterFont.FAMILY_LIGHT);
        FlatLaf.setPreferredSemiboldFontFamily(FlatInterFont.FAMILY_SEMIBOLD);

        FlatLaf.setGlobalExtraDefaults(Map.of(
                "@accentColor", ACCENT_COLOR,
                "Component.arc", "10",
                "Button.arc", "10",
                "TextComponent.arc", "10",
                // Roomier padding inside text fields, dropdowns, spinners and buttons.
                "@componentMargin", "5,10,5,10",
                "Button.margin", "5,16,5,16",
                "ScrollBar.thumbArc", "999",
                "ScrollBar.thumbInsets", "2,2,2,2",
                // Style class for the main action on a page: filled with the accent color.
                "[style]Button.primary", "background: $Button.default.background;"
                        + " foreground: #FFFFFF;"
                        + " borderColor: $Button.default.background;"
                        + " hoverBackground: $Button.default.hoverBackground;"
                        + " pressedBackground: $Button.default.pressedBackground;"
                        + " font: $semibold.font"));

        FlatMacLightLaf.setup();
    }

    public static boolean isDark() {
        return dark;
    }

    /**
     * Switches between light and dark mode and repaints every open window.
     */
    public static void setDark(boolean dark) {
        Theme.dark = dark;
        if (dark) {
            FlatMacDarkLaf.setup();
        } else {
            FlatMacLightLaf.setup();
        }
        FlatLaf.updateUI();
    }
}
