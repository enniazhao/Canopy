package csc207.g2.framework.components;

import csc207.g2.framework.design.Theme;

import javax.swing.JToggleButton;
import javax.swing.Timer;
import javax.swing.UIManager;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.RoundRectangle2D;

/**
 * Pill-shaped light/dark mode switch with an animated sun and moon knob.
 */
public class ThemeToggle extends JToggleButton {

    private static final int TRACK_WIDTH = 52;
    private static final int TRACK_HEIGHT = 26;

    private float progress;
    private final Timer animator;

    public ThemeToggle() {
        setSelected(Theme.isDark());
        this.progress = isSelected() ? 1f : 0f;

        setPreferredSize(new Dimension(TRACK_WIDTH, TRACK_HEIGHT));
        setMinimumSize(new Dimension(TRACK_WIDTH, TRACK_HEIGHT));
        setMaximumSize(new Dimension(TRACK_WIDTH, TRACK_HEIGHT));
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setToolTipText("Toggle dark mode");

        animator = new Timer(12, e -> {
            float target = isSelected() ? 1f : 0f;
            float diff = target - progress;
            if (Math.abs(diff) < 0.05f) {
                progress = target;
                ((Timer) e.getSource()).stop();
            } else {
                progress += diff * 0.35f;
            }
            repaint();
        });

        addActionListener(e -> {
            Theme.setDark(isSelected());
            animator.start();
        });
    }

    @Override
    public void updateUI() {
        super.updateUI();
        setSelected(Theme.isDark());
        if (animator == null || !animator.isRunning()) {
            progress = isSelected() ? 1f : 0f;
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

        // Layouts may stretch the button, so keep the pill at its own size, centred, with room for its outline.
        float w = Math.min(getWidth(), TRACK_WIDTH) - 1f;
        float h = Math.min(getHeight(), TRACK_HEIGHT) - 1f;
        g2.translate((getWidth() - w) / 2.0, (getHeight() - h) / 2.0);
        final RoundRectangle2D track = new RoundRectangle2D.Float(0, 0, w, h, h, h);

        Color lightTrack = UIManager.getColor("TextField.background");
        if (lightTrack == null) {
            lightTrack = new Color(0xE9ECEF);
        }
        Color darkTrack = UIManager.getColor("Component.accentColor");
        if (darkTrack == null) {
            darkTrack = Color.decode(Theme.ACCENT_COLOR);
        }

        g2.setColor(blend(lightTrack, darkTrack, progress));
        g2.fill(track);

        if (progress < 1f) {
            Color border = UIManager.getColor("Component.borderColor");
            if (border != null) {
                g2.setColor(new Color(border.getRed(), border.getGreen(), border.getBlue(),
                        Math.round(border.getAlpha() * (1f - progress))));
                g2.draw(track);
            }
        }

        int pad = 3;
        float knobSize = h - pad * 2;
        float knobX = pad + progress * (w - knobSize - pad * 2);

        Color lightKnob = Color.decode(Theme.ACCENT_COLOR);
        Color darkKnob = new Color(0x1E2220);
        g2.setColor(blend(lightKnob, darkKnob, progress));
        g2.fill(new Ellipse2D.Float(knobX, pad, knobSize, knobSize));

        float cx = knobX + knobSize / 2f;
        float cy = pad + knobSize / 2f;

        if (progress < 0.5f) {
            float alpha = 1f - (progress * 2f);
            g2.setColor(new Color(255, 255, 255, Math.round(255 * alpha)));
            g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            float coreRadius = 3.2f;
            g2.draw(new Ellipse2D.Float(cx - coreRadius, cy - coreRadius, coreRadius * 2, coreRadius * 2));

            float innerRadius = 5.4f;
            float outerRadius = 7.0f;
            for (int i = 0; i < 8; i++) {
                double angle = i * Math.PI / 4.0;
                float x1 = cx + (float) Math.cos(angle) * innerRadius;
                float y1 = cy + (float) Math.sin(angle) * innerRadius;
                float x2 = cx + (float) Math.cos(angle) * outerRadius;
                float y2 = cy + (float) Math.sin(angle) * outerRadius;
                g2.draw(new Line2D.Float(x1, y1, x2, y2));
            }
        } else {
            float alpha = (progress - 0.5f) * 2f;
            g2.setColor(new Color(255, 255, 255, Math.round(255 * alpha)));

            float moonRadius = 5.5f;
            Area moon = new Area(
                    new Ellipse2D.Float(cx - moonRadius, cy - moonRadius, moonRadius * 2, moonRadius * 2));
            Area cutout = new Area(new Ellipse2D.Float(
                    cx - moonRadius + 3.4f, cy - moonRadius - 2.2f, moonRadius * 1.85f, moonRadius * 1.85f));
            moon.subtract(cutout);
            g2.fill(moon);
        }

        g2.dispose();
    }

    private static Color blend(Color c1, Color c2, float ratio) {
        float inv = 1f - ratio;
        int r = Math.round(c1.getRed() * inv + c2.getRed() * ratio);
        int g = Math.round(c1.getGreen() * inv + c2.getGreen() * ratio);
        int b = Math.round(c1.getBlue() * inv + c2.getBlue() * ratio);
        return new Color(r, g, b);
    }
}