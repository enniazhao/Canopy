package csc207.g2.framework.design;

import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.fonts.inter.FlatInterFont;
import com.formdev.flatlaf.themes.FlatMacDarkLaf;
import com.formdev.flatlaf.themes.FlatMacLightLaf;

import javax.swing.JComboBox;
import javax.swing.JPopupMenu;
import javax.swing.SwingUtilities;
import javax.swing.event.PopupMenuEvent;
import javax.swing.event.PopupMenuListener;
import java.awt.AWTEvent;
import java.awt.Component;
import java.awt.Toolkit;
import java.awt.event.ContainerEvent;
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

        FlatLaf.setGlobalExtraDefaults(Map.ofEntries(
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
        ));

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
                    public void popupMenuWillBecomeInvisible(PopupMenuEvent e) { }

                    @Override
                    public void popupMenuCanceled(PopupMenuEvent e) { }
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
        if (dark) {
            FlatMacDarkLaf.setup();
        } else {
            FlatMacLightLaf.setup();
        }
        FlatLaf.updateUI();
    }
}