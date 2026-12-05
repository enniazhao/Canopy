package csc207.g2.framework.components;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JSplitPane;
import javax.swing.UIManager;
import javax.swing.plaf.basic.BasicSplitPaneDivider;
import javax.swing.plaf.basic.BasicSplitPaneUI;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Reusable horizontal split pane with a crisp 1px divider line and a subtle
 * hover-reactive pill handle that adapts to light and dark themes.
 */
public class SplitPane extends JSplitPane {

    private static final int DIVIDER_WIDTH = 9;

    public SplitPane(JComponent left, JComponent right) {
        this(left, right, 0.38, 340);
    }

    public SplitPane(JComponent left, JComponent right, double resizeWeight, int initialDividerLocation) {
        super(HORIZONTAL_SPLIT, left, right);
        setResizeWeight(resizeWeight);
        setDividerLocation(initialDividerLocation);
        setDividerSize(DIVIDER_WIDTH);
        setContinuousLayout(true);
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder());
        installCustomUi();
    }

    @Override
    public void updateUI() {
        super.updateUI();
        installCustomUi();
    }

    private void installCustomUi() {
        setUI(new BasicSplitPaneUI() {
            @Override
            public BasicSplitPaneDivider createDefaultDivider() {
                return new PillDivider(this);
            }
        });
    }

    /** Custom divider: paints a full-height 1px hairline and a centered rounded grip pill. */
    private static final class PillDivider extends BasicSplitPaneDivider {

        private boolean hovered = false;

        PillDivider(BasicSplitPaneUI ui) {
            super(ui);
            setBorder(BorderFactory.createEmptyBorder());
            setCursor(Cursor.getPredefinedCursor(Cursor.E_RESIZE_CURSOR));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(DIVIDER_WIDTH, super.getPreferredSize().height);
        }

        @Override
        public void paint(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            final int cx = w / 2;
            final int cy = h / 2;

            // Fill background cleanly
            Color bg = UIManager.getColor("Panel.background");
            if (bg != null) {
                g2.setColor(bg);
                g2.fillRect(0, 0, w, h);
            }

            // 1. Full-height 1px hairline border
            Color lineColor = UIManager.getColor("Component.borderColor");
            if (lineColor == null) {
                lineColor = Color.GRAY;
            }
            g2.setColor(lineColor);
            g2.drawLine(cx, 0, cx, h);

            // 2. Centered pill handle (lights up with accent color on hover/drag)
            int pillW = 4;
            int pillH = 32;
            int pillX = cx - (pillW / 2);
            int pillY = cy - (pillH / 2);

            if (bg != null) {
                g2.setColor(bg);
                g2.fillRoundRect(pillX - 2, pillY - 3, pillW + 4, pillH + 6, 6, 6);
            }

            Color pillColor = (hovered || isMouseOver())
                    ? UIManager.getColor("Component.accentColor")
                    : UIManager.getColor("Label.disabledForeground");
            if (pillColor == null) {
                pillColor = Color.GRAY;
            }
            g2.setColor(pillColor);
            g2.fillRoundRect(pillX, pillY, pillW, pillH, pillW, pillW);

            g2.dispose();
        }
    }
}