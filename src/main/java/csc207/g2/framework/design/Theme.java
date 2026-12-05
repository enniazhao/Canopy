package csc207.g2.framework.design;

import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.fonts.inter.FlatInterFont;
import com.formdev.flatlaf.themes.FlatMacDarkLaf;
import com.formdev.flatlaf.themes.FlatMacLightLaf;
import csc207.g2.framework.components.PreferredHeight;

import javax.swing.JComboBox;
import javax.swing.JPopupMenu;
import javax.swing.SwingUtilities;
import javax.swing.event.PopupMenuEvent;
import javax.swing.event.PopupMenuListener;
import java.awt.AWTEvent;
import java.awt.Component;
import java.awt.Toolkit;
import java.awt.Window;
import java.awt.event.ContainerEvent;
import java.util.HashMap;
import java.util.Map;

/**
 * App-wide look and feel, built on FlatLaf. Call {@link #install()} before creating any Swing components.
 */
public final class Theme {

    /** Canopy's brand color; FlatLaf derives focus rings, selections and primary buttons from it. */
    public static final String ACCENT_COLOR = "#2E7D5B";

    /** The brand color lightened for dark mode, where {@link #ACCENT_COLOR} is too dark to read. */
    public static final String DARK_ACCENT_COLOR = "#5FC296";

    /** FlatLaf settings shared by light and dark mode. */
    private static final Map<String, String> EXTRA_DEFAULTS = Map.ofEntries(
            Map.entry("@accentColor", ACCENT_COLOR),
            Map.entry("Component.arc", "10"),
            Map.entry("Button.arc", "10"),
            Map.entry("TextComponent.arc", "10"),
            // Roomier padding inside text fields, dropdowns, spinners and buttons.
            Map.entry("@componentMargin", "5,10,5,10"),
            Map.entry("Button.margin", "5,16,5,16"),
            Map.entry("Button.default.foreground", "#FFFFFF"),
            Map.entry("ScrollBar.thumbArc", "999"),
            Map.entry("ScrollBar.thumbInsets", "2,2,2,2"),
            // Highlight behind the selected sidebar item: a pale accent tint, stronger in dark mode to stay visible.
            Map.entry("[light]Canopy.sidebar.selectedBackground", "fade(@accentColor,14%)"),
            Map.entry("[dark]Canopy.sidebar.selectedBackground", "fade(" + DARK_ACCENT_COLOR + ",20%)"),
            // Style class for the main action on a page: filled with the accent color.
            Map.entry("[style]Button.primary", "background: $Button.default.background;"
                    + " foreground: #FFFFFF;"
                    + " borderColor: $Button.default.background;"
                    + " hoverBackground: $Button.default.hoverBackground;"
                    + " pressedBackground: $Button.default.pressedBackground;"
                    + " font: $semibold.font"),
            // Style class for destructive actions: solid red, readable in light and dark mode.
            Map.entry("[style]Button.danger", "background: #C0392B;"
                    + " foreground: #FFFFFF;"
                    + " borderColor: #C0392B;"
                    + " hoverBackground: #A93226;"
                    + " pressedBackground: #922B21;"
                    + " font: $semibold.font")
    );

    private static boolean dark;
    private static int fontSizeOffset;

    private Theme() {
    }

    public static void install() {
        FlatInterFont.install();
        FlatLaf.setPreferredFontFamily(FlatInterFont.FAMILY);
        FlatLaf.setPreferredLightFontFamily(FlatInterFont.FAMILY_LIGHT);
        FlatLaf.setPreferredSemiboldFontFamily(FlatInterFont.FAMILY_SEMIBOLD);

        applyExtraDefaults();

        FlatMacLightLaf.setup();

        // Force every JComboBox popup across the app to open flush below the box
        Toolkit.getDefaultToolkit().addAWTEventListener(event -> {
            if (event instanceof ContainerEvent ce
                    && ce.getID() == ContainerEvent.COMPONENT_ADDED
                    && ce.getChild() instanceof JComboBox<?> combo) {
                combo.addPopupMenuListener(new PopupMenuListener() {
                    @Override
                    public void popupMenuWillBecomeVisible(PopupMenuEvent e) {
                        SwingUtilities.invokeLater(() -> {
                            Component popup = (Component) combo.getUI().getAccessibleChild(combo, 0);
                            if (popup instanceof JPopupMenu menu) {
                                menu.show(combo, 0, combo.getHeight() + 2);
                            }
                        });
                    }

                    @Override
                    public void popupMenuWillBecomeInvisible(PopupMenuEvent e) {}

                    @Override
                    public void popupMenuCanceled(PopupMenuEvent e) {}
                });
            }
        }, AWTEvent.CONTAINER_EVENT_MASK);
    }

    public static boolean isDark() {
        return dark;
    }

    /**
     * Switches between light and dark mode and repaints every open window.
     */
    public static void setDark(boolean dark) {
        Theme.dark = dark;
        reload();
    }

    /** How many points larger (or smaller, if negative) than the standard size text is drawn. */
    public static int getFontSizeOffset() {
        return fontSizeOffset;
    }

    /**
     * Makes all text {@code points} larger (or smaller, if negative) than the standard size and redraws every
     * open window. Headings and small text scale along with it.
     */
    public static void setFontSizeOffset(int points) {
        if (points == fontSizeOffset) {
            return;
        }
        fontSizeOffset = points;
        applyExtraDefaults();
        reload();
    }

    private static void applyExtraDefaults() {
        Map<String, String> defaults = new HashMap<>(EXTRA_DEFAULTS);
        if (fontSizeOffset != 0) {
            // FlatLaf derives every other font (h1, small, semibold, ...) from this one.
            defaults.put("defaultFont", (fontSizeOffset > 0 ? "+" : "") + fontSizeOffset);
        }
        FlatLaf.setGlobalExtraDefaults(defaults);
    }

    private static void reload() {
        if (dark) {
            FlatMacDarkLaf.setup();
        } else {
            FlatMacLightLaf.setup();
        }
        FlatLaf.updateUI();
        for (Window window : Window.getWindows()) {
            PreferredHeight.refresh(window);
            window.revalidate();
            window.repaint();
        }
    }
}