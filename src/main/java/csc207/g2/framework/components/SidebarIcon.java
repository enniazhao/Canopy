package csc207.g2.framework.components;

import com.formdev.flatlaf.util.UIScale;
import csc207.g2.framework.design.Theme;

import javax.swing.AbstractButton;
import javax.swing.Icon;
import javax.swing.UIManager;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.AffineTransform;
import java.awt.geom.Arc2D;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

/**
 * Small outline icons for the sidebar, drawn with Java2D so they stay sharp at any scale and follow the
 * theme. Shapes are drawn on a 24-unit grid and scaled to the icon size.
 */
public final class SidebarIcon implements Icon {

    /** The pictures this icon can draw. */
    public enum Glyph {
        HOME, NOTEPAD, INBOX, LIST, CLOCK, ALERT, CHECK_CIRCLE, CALENDAR, CHART, GEAR, SYNC, USER,
        CHEVRON_RIGHT, CHEVRON_DOWN
    }

    private static final float GRID = 24f;
    private static final float STROKE = 2f;
    private static final Color LIGHT_ACCENT = Color.decode(Theme.ACCENT_COLOR);
    private static final Color DARK_ACCENT = Color.decode(Theme.DARK_ACCENT_COLOR);

    private final Glyph glyph;
    private final int size;
    private double rotation;
    private boolean active;

    public SidebarIcon(Glyph glyph, int size) {
        this.glyph = glyph;
        this.size = size;
    }

    /** Turns the drawing by {@code radians} around its centre, used to spin the sync arrows. */
    public void setRotation(double radians) {
        this.rotation = radians;
    }

    /** Draws the icon in the accent color even when its button is not selected (e.g. while syncing). */
    public void setActive(boolean active) {
        this.active = active;
    }

    /** Canopy's green, lightened in dark mode so it stays readable on dark backgrounds. */
    public static Color accent() {
        return Theme.isDark() ? DARK_ACCENT : LIGHT_ACCENT;
    }

    @Override
    public int getIconWidth() {
        return UIScale.scale(size);
    }

    @Override
    public int getIconHeight() {
        return UIScale.scale(size);
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2.setColor(active ? accent() : colorFor(c));
        g2.translate(x, y);
        double scale = getIconWidth() / GRID;
        g2.scale(scale, scale);
        if (rotation != 0) {
            g2.rotate(rotation, GRID / 2, GRID / 2);
        }
        g2.setStroke(new BasicStroke(STROKE, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        paintGlyph(g2);
        g2.dispose();
    }

    /** Accent green on the selected item, a softened text color otherwise. */
    private static Color colorFor(Component c) {
        if (c instanceof AbstractButton button && button.isSelected()) {
            return accent();
        }
        Color base = c != null ? c.getForeground() : UIManager.getColor("Label.foreground");
        if (base == null) {
            base = Color.GRAY;
        }
        boolean enabled = c == null || c.isEnabled();
        return new Color(base.getRed(), base.getGreen(), base.getBlue(), enabled ? 175 : 90);
    }

    private void paintGlyph(Graphics2D g) {
        switch (glyph) {
            case HOME -> {
                Path2D roof = new Path2D.Double();
                roof.moveTo(3.5, 10);
                roof.lineTo(12, 3.5);
                roof.lineTo(20.5, 10);
                roof.lineTo(20.5, 19);
                roof.quadTo(20.5, 20.5, 19, 20.5);
                roof.lineTo(5, 20.5);
                roof.quadTo(3.5, 20.5, 3.5, 19);
                roof.closePath();
                g.draw(roof);
                Path2D door = new Path2D.Double();
                door.moveTo(9.5, 20.5);
                door.lineTo(9.5, 14);
                door.lineTo(14.5, 14);
                door.lineTo(14.5, 20.5);
                g.draw(door);
            }
            case NOTEPAD -> {
                g.draw(new RoundRectangle2D.Double(4.5, 3, 15, 18, 4, 4));
                g.draw(new Line2D.Double(8.5, 8.5, 15.5, 8.5));
                g.draw(new Line2D.Double(8.5, 12.5, 15.5, 12.5));
                g.draw(new Line2D.Double(8.5, 16.5, 12.5, 16.5));
            }
            case INBOX -> {
                Path2D tray = new Path2D.Double();
                tray.moveTo(21, 12.5);
                tray.lineTo(15.5, 12.5);
                tray.lineTo(14, 15);
                tray.lineTo(10, 15);
                tray.lineTo(8.5, 12.5);
                tray.lineTo(3, 12.5);
                g.draw(tray);
                Path2D box = new Path2D.Double();
                box.moveTo(6, 4.5);
                box.lineTo(18, 4.5);
                box.lineTo(21, 12.5);
                box.lineTo(21, 18.5);
                box.quadTo(21, 20, 19.5, 20);
                box.lineTo(4.5, 20);
                box.quadTo(3, 20, 3, 18.5);
                box.lineTo(3, 12.5);
                box.closePath();
                g.draw(box);
            }
            case LIST -> {
                for (int row = 0; row < 3; row++) {
                    float y = 6 + row * 6;
                    g.draw(new Line2D.Double(9, y, 20.5, y));
                    g.fill(new Ellipse2D.Double(3, y - 1.4f, 2.8f, 2.8f));
                }
            }
            case CLOCK -> {
                g.draw(circle(12, 12, 9));
                Path2D hands = new Path2D.Double();
                hands.moveTo(12, 7);
                hands.lineTo(12, 12);
                hands.lineTo(15.5, 14);
                g.draw(hands);
            }
            case ALERT -> {
                g.draw(circle(12, 12, 9));
                g.draw(new Line2D.Double(12, 7.5, 12, 12.5));
                g.fill(circle(12, 16.2, 1.25));
            }
            case CHECK_CIRCLE -> {
                g.draw(circle(12, 12, 9));
                Path2D tick = new Path2D.Double();
                tick.moveTo(8, 12.5);
                tick.lineTo(11, 15.3);
                tick.lineTo(16.2, 9.3);
                g.draw(tick);
            }
            case CALENDAR -> {
                g.draw(new RoundRectangle2D.Double(3.5, 5, 17, 15.5, 4, 4));
                g.draw(new Line2D.Double(3.5, 10, 20.5, 10));
                g.draw(new Line2D.Double(8, 3, 8, 7));
                g.draw(new Line2D.Double(16, 3, 16, 7));
            }
            case CHART -> {
                Path2D axes = new Path2D.Double();
                axes.moveTo(3.5, 3.5);
                axes.lineTo(3.5, 20.5);
                axes.lineTo(20.5, 20.5);
                g.draw(axes);
                g.draw(new Line2D.Double(8.5, 16.5, 8.5, 12));
                g.draw(new Line2D.Double(13, 16.5, 13, 7));
                g.draw(new Line2D.Double(17.5, 16.5, 17.5, 10));
            }
            case GEAR -> g.draw(gear());
            case SYNC -> paintSync(g);
            case USER -> {
                g.draw(circle(12, 8, 4));
                g.draw(new Arc2D.Double(4.5, 13.5, 15, 14, 0, 180, Arc2D.OPEN));
            }
            case CHEVRON_RIGHT -> {
                Path2D chevron = new Path2D.Double();
                chevron.moveTo(10, 7);
                chevron.lineTo(15, 12);
                chevron.lineTo(10, 17);
                g.draw(chevron);
            }
            case CHEVRON_DOWN -> {
                Path2D chevron = new Path2D.Double();
                chevron.moveTo(7, 10);
                chevron.lineTo(12, 15);
                chevron.lineTo(17, 10);
                g.draw(chevron);
            }
            default -> throw new IllegalStateException("Unknown glyph " + glyph);
        }
    }

    /** Two curved arrows chasing each other around a circle. */
    private static void paintSync(Graphics2D g) {
        float r = 8.5f;
        // Java's arcs run counter-clockwise from 3 o'clock.
        g.draw(new Arc2D.Double(12 - r, 12 - r, r * 2, r * 2, 20, 140, Arc2D.OPEN));
        g.draw(new Arc2D.Double(12 - r, 12 - r, r * 2, r * 2, 200, 140, Arc2D.OPEN));
        arrowHead(g, r, 20);
        arrowHead(g, r, 200);
    }

    /** Draws an arrowhead on the circle at {@code degrees}, pointing clockwise. */
    private static void arrowHead(Graphics2D g, float r, double degrees) {
        double a = Math.toRadians(degrees);
        float tipX = 12 + (float) (Math.cos(a) * r);
        float tipY = 12 - (float) (Math.sin(a) * r);
        final AffineTransform saved = g.getTransform();
        g.translate(tipX, tipY);
        // Turn the head (drawn pointing down) to follow the circle clockwise.
        g.rotate(-a);
        Path2D head = new Path2D.Double();
        head.moveTo(-3.5, -3);
        head.lineTo(0, 0.5);
        head.lineTo(3.5, -3);
        g.draw(head);
        g.setTransform(saved);
    }

    private static Shape gear() {
        Area body = new Area(circle(12, 12, 6.8));
        int teeth = 8;
        for (int i = 0; i < teeth; i++) {
            RoundRectangle2D tooth = new RoundRectangle2D.Double(10, 1.8f, 4, 5, 1.6f, 1.6f);
            AffineTransform turn = AffineTransform.getRotateInstance(i * 2 * Math.PI / teeth, 12, 12);
            body.add(new Area(turn.createTransformedShape(tooth)));
        }
        body.subtract(new Area(circle(12, 12, 3)));
        return body;
    }

    private static Ellipse2D circle(double cx, double cy, double r) {
        return new Ellipse2D.Double(cx - r, cy - r, r * 2, r * 2);
    }
}
