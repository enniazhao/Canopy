package csc207.g2.framework.dashboard;

import javax.swing.AbstractButton;
import javax.swing.Icon;
import javax.swing.UIManager;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

/**
 * Crisp 16x16 vector icons for the notepad toolbar and page list.
 * All icons adapt automatically to light/dark themes and enabled/disabled button states.
 */
final class NotepadIcons {

    private static final int SIZE = 16;
    private static final float STROKE = 1.5f;

    @FunctionalInterface
    private interface Painter {
        void paint(Graphics2D g2);
    }

    private NotepadIcons() {
    }

    static Icon plus() {
        return vector(g2 -> {
            g2.draw(new Line2D.Float(8f, 3.5f, 8f, 12.5f));
            g2.draw(new Line2D.Float(3.5f, 8f, 12.5f, 8f));
        });
    }

    static Icon minus() {
        return vector(g2 -> g2.draw(new Line2D.Float(3.5f, 8f, 12.5f, 8f)));
    }

    static Icon trash() {
        return vector(g2 -> {
            g2.draw(new Line2D.Float(2.8f, 4.5f, 13.2f, 4.5f));
            Path2D handle = new Path2D.Float();
            handle.moveTo(6f, 4.5f);
            handle.lineTo(6f, 2.8f);
            handle.lineTo(10f, 2.8f);
            handle.lineTo(10f, 4.5f);
            g2.draw(handle);

            Path2D bin = new Path2D.Float();
            bin.moveTo(4.2f, 4.5f);
            bin.lineTo(4.9f, 12.5f);
            bin.quadTo(5f, 13.3f, 5.8f, 13.3f);
            bin.lineTo(10.2f, 13.3f);
            bin.quadTo(11f, 13.3f, 11.1f, 12.5f);
            bin.lineTo(11.8f, 4.5f);
            g2.draw(bin);

            g2.draw(new Line2D.Float(6.8f, 7f, 6.8f, 10.8f));
            g2.draw(new Line2D.Float(9.2f, 7f, 9.2f, 10.8f));
        });
    }

    static Icon search() {
        return vector(g2 -> {
            g2.draw(new Ellipse2D.Float(2.8f, 2.8f, 8.2f, 8.2f));
            g2.draw(new Line2D.Float(9.9f, 9.9f, 13.2f, 13.2f));
        }, true);
    }

    static Icon exportPdf() {
        return vector(g2 -> {
            Path2D tray = new Path2D.Float();
            tray.moveTo(3f, 10f);
            tray.lineTo(3f, 12.2f);
            tray.quadTo(3f, 13.2f, 4f, 13.2f);
            tray.lineTo(12f, 13.2f);
            tray.quadTo(13f, 13.2f, 13f, 12.2f);
            tray.lineTo(13f, 10f);
            g2.draw(tray);

            g2.draw(new Line2D.Float(8f, 2.6f, 8f, 9.8f));
            Path2D arrow = new Path2D.Float();
            arrow.moveTo(5.2f, 5.4f);
            arrow.lineTo(8f, 2.6f);
            arrow.lineTo(10.8f, 5.4f);
            g2.draw(arrow);
        });
    }

    static Icon save() {
        return vector(g2 -> {
            Path2D body = new Path2D.Float();
            body.moveTo(3f, 3.8f);
            body.quadTo(3f, 2.8f, 4f, 2.8f);
            body.lineTo(10.6f, 2.8f);
            body.lineTo(13.2f, 5.4f);
            body.lineTo(13.2f, 12.2f);
            body.quadTo(13.2f, 13.2f, 12.2f, 13.2f);
            body.lineTo(4f, 13.2f);
            body.quadTo(3f, 13.2f, 3f, 12.2f);
            body.closePath();
            g2.draw(body);

            Path2D slot = new Path2D.Float();
            slot.moveTo(5.4f, 2.8f);
            slot.lineTo(5.4f, 5.8f);
            slot.lineTo(9.8f, 5.8f);
            slot.lineTo(9.8f, 2.8f);
            g2.draw(slot);

            Path2D label = new Path2D.Float();
            label.moveTo(5.2f, 13.2f);
            label.lineTo(5.2f, 9.2f);
            label.lineTo(11f, 9.2f);
            label.lineTo(11f, 13.2f);
            g2.draw(label);
        });
    }

    static Icon bold() {
        return vector(g2 -> {
            g2.setStroke(new BasicStroke(1.9f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(new Line2D.Float(4.5f, 3.2f, 4.5f, 12.8f));
            g2.draw(new Line2D.Float(4.5f, 3.2f, 8.6f, 3.2f));
            g2.draw(new Line2D.Float(4.5f, 7.8f, 9.2f, 7.8f));
            g2.draw(new Line2D.Float(4.5f, 12.8f, 9.2f, 12.8f));
            g2.draw(new Arc2D.Float(6.3f, 3.2f, 4.6f, 4.6f, -90, 180, Arc2D.OPEN));
            g2.draw(new Arc2D.Float(6.7f, 7.8f, 5.0f, 5.0f, -90, 180, Arc2D.OPEN));
        });
    }

    static Icon italic() {
        return vector(g2 -> {
            g2.draw(new Line2D.Float(6.8f, 3.2f, 11.4f, 3.2f));
            g2.draw(new Line2D.Float(4.6f, 12.8f, 9.2f, 12.8f));
            g2.draw(new Line2D.Float(9.1f, 3.2f, 6.9f, 12.8f));
        });
    }

    static Icon underline() {
        return vector(g2 -> {
            Path2D u = new Path2D.Float();
            u.moveTo(4.6f, 3f);
            u.lineTo(4.6f, 7.4f);
            u.curveTo(4.6f, 11.4f, 11.4f, 11.4f, 11.4f, 7.4f);
            u.lineTo(11.4f, 3f);
            g2.draw(u);
            g2.draw(new Line2D.Float(3.8f, 13.2f, 12.2f, 13.2f));
        });
    }

    static Icon alignLeft() {
        return vector(g2 -> {
            g2.draw(new Line2D.Float(2.5f, 3.6f, 13.5f, 3.6f));
            g2.draw(new Line2D.Float(2.5f, 6.5f, 9.5f, 6.5f));
            g2.draw(new Line2D.Float(2.5f, 9.5f, 13.5f, 9.5f));
            g2.draw(new Line2D.Float(2.5f, 12.4f, 9.5f, 12.4f));
        });
    }

    static Icon alignCenter() {
        return vector(g2 -> {
            g2.draw(new Line2D.Float(2.5f, 3.6f, 13.5f, 3.6f));
            g2.draw(new Line2D.Float(4.5f, 6.5f, 11.5f, 6.5f));
            g2.draw(new Line2D.Float(2.5f, 9.5f, 13.5f, 9.5f));
            g2.draw(new Line2D.Float(4.5f, 12.4f, 11.5f, 12.4f));
        });
    }

    static Icon alignRight() {
        return vector(g2 -> {
            g2.draw(new Line2D.Float(2.5f, 3.6f, 13.5f, 3.6f));
            g2.draw(new Line2D.Float(6.5f, 6.5f, 13.5f, 6.5f));
            g2.draw(new Line2D.Float(2.5f, 9.5f, 13.5f, 9.5f));
            g2.draw(new Line2D.Float(6.5f, 12.4f, 13.5f, 12.4f));
        });
    }

    static Icon lineSpacing() {
        return vector(g2 -> {
            g2.draw(new Line2D.Float(4.2f, 3.8f, 4.2f, 12.2f));
            Path2D up = new Path2D.Float();
            up.moveTo(2.5f, 5.4f);
            up.lineTo(4.2f, 3.6f);
            up.lineTo(5.9f, 5.4f);
            g2.draw(up);
            Path2D down = new Path2D.Float();
            down.moveTo(2.5f, 10.6f);
            down.lineTo(4.2f, 12.4f);
            down.lineTo(5.9f, 10.6f);
            g2.draw(down);

            g2.draw(new Line2D.Float(8.2f, 4.2f, 13.6f, 4.2f));
            g2.draw(new Line2D.Float(8.2f, 8f, 13.6f, 8f));
            g2.draw(new Line2D.Float(8.2f, 11.8f, 13.6f, 11.8f));
        });
    }

    static Icon bulletList() {
        return vector(g2 -> {
            float[] ys = {4.2f, 8f, 11.8f};
            for (float y : ys) {
                g2.fill(new Ellipse2D.Float(2.4f, y - 1.15f, 2.3f, 2.3f));
                g2.draw(new Line2D.Float(6.8f, y, 13.5f, y));
            }
        });
    }

    static Icon table() {
        return vector(g2 -> {
            g2.draw(new RoundRectangle2D.Float(2.5f, 3f, 11f, 10f, 2.2f, 2.2f));
            g2.draw(new Line2D.Float(2.5f, 6.4f, 13.5f, 6.4f));
            g2.draw(new Line2D.Float(2.5f, 9.7f, 13.5f, 9.7f));
            g2.draw(new Line2D.Float(6.2f, 3f, 6.2f, 13f));
            g2.draw(new Line2D.Float(9.8f, 3f, 9.8f, 13f));
        });
    }

    static Icon swatch(Color color) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
                g2.translate(x, y);
                if (color != null) {
                    g2.setColor(color);
                    g2.fill(new Ellipse2D.Float(1.5f, 1.5f, 9f, 9f));
                    g2.setColor(new Color(0, 0, 0, 55));
                    g2.setStroke(new BasicStroke(1f));
                    g2.draw(new Ellipse2D.Float(1.5f, 1.5f, 9f, 9f));
                } else {
                    Color muted = UIManager.getColor("Label.disabledForeground");
                    g2.setColor(muted != null ? muted : Color.GRAY);
                    g2.setStroke(new BasicStroke(1.25f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.draw(new Ellipse2D.Float(1.8f, 1.8f, 8.4f, 8.4f));
                    g2.draw(new Line2D.Float(3.3f, 8.7f, 8.7f, 3.3f));
                }
                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return 12;
            }

            @Override
            public int getIconHeight() {
                return 12;
            }
        };
    }

    private static Icon vector(Painter painter) {
        return vector(painter, false);
    }

    private static Icon vector(Painter painter, boolean muted) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
                g2.translate(x, y);
                g2.setColor(resolveColor(c, muted));
                g2.setStroke(new BasicStroke(STROKE, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                painter.paint(g2);
                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return SIZE;
            }

            @Override
            public int getIconHeight() {
                return SIZE;
            }
        };
    }

    private static Color resolveColor(Component c, boolean muted) {
        if (muted || (c != null && !c.isEnabled())) {
            Color disabled = UIManager.getColor("Label.disabledForeground");
            if (disabled != null) {
                return disabled;
            }
        }
        if (c instanceof AbstractButton b && b.getForeground() != null) {
            return b.getForeground();
        }
        if (c != null && c.getForeground() != null) {
            return c.getForeground();
        }
        Color fallback = UIManager.getColor("Label.foreground");
        return fallback != null ? fallback : Color.DARK_GRAY;
    }
}
