package csc207.g2.framework.components;

import com.formdev.flatlaf.FlatClientProperties;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.UIManager;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * Shared rounded badge and text-formatting helpers for UI panels.
 */
public final class UiBadge {

    private static final String MUTED = "foreground: $Label.disabledForeground";

    private UiBadge() {
    }

    public static JLabel pill(String text, String accentKey, int verticalPad, int horizontalPad, String styleClass) {
        JLabel badge = new JLabel(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color bg = accentKey != null
                        ? withAlpha(UIManager.getColor(accentKey), 35)
                        : UIManager.getColor("Panel.background");
                if (bg == null) {
                    bg = new Color(128, 128, 128, 35);
                }
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        badge.setOpaque(false);
        badge.setBorder(BorderFactory.createEmptyBorder(verticalPad, horizontalPad, verticalPad, horizontalPad));
        badge.putClientProperty(FlatClientProperties.STYLE_CLASS, styleClass);
        if (accentKey != null) {
            badge.putClientProperty(FlatClientProperties.STYLE,
                    "font: $semibold.font; foreground:$" + accentKey);
        } else {
            badge.putClientProperty(FlatClientProperties.STYLE, MUTED);
        }
        return badge;
    }

    public static String escapeHtml(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }

    public static String formatNumber(double value) {
        return (value % 1.0 == 0)
                ? String.format("%.0f", value)
                : String.format("%.1f", value);
    }

    private static Color withAlpha(Color c, int alpha) {
        if (c == null) {
            return null;
        }
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), alpha);
    }
}