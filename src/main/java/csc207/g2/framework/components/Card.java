package csc207.g2.framework.components;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JPanel;
import javax.swing.UIManager;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.RenderingHints;

/**
 * Reusable surface card with a consistent rounded background, 1px outline border,
 * and inner padding that survives FlatLaf theme switches.
 */
public class Card extends JPanel {

    private static final int ARC = 12;
    private final Insets padding;

    /** Creates a vertical BoxLayout card with default padding (18px top/bottom, 20px left/right). */
    public Card() {
        this(new Insets(18, 20, 18, 20));
    }

    /** Creates a vertical BoxLayout card with custom inner padding. */
    public Card(Insets padding) {
        this.padding = padding;
        init();
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
    }

    /** Creates a card with a custom LayoutManager (e.g., BorderLayout or GridBagLayout). */
    public Card(LayoutManager layout) {
        this(layout, new Insets(18, 20, 18, 20));
    }

    public Card(LayoutManager layout, Insets padding) {
        super(layout);
        this.padding = padding;
        init();
    }

    private void init() {
        setOpaque(false);
        setAlignmentX(Component.LEFT_ALIGNMENT);
        applyPadding();
    }

    private void applyPadding() {
        if (padding != null) {
            setBorder(BorderFactory.createEmptyBorder(
                    padding.top, padding.left, padding.bottom, padding.right));
        }
    }

    @Override
    public void updateUI() {
        super.updateUI();
        applyPadding();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        // Card surface background
        Color bg = UIManager.getColor("TextField.background");
        if (bg == null) {
            bg = getBackground();
        }
        g2.setColor(bg);
        g2.fillRoundRect(0, 0, w - 1, h - 1, ARC, ARC);

        // Consistent 1px outline border
        Color border = UIManager.getColor("Component.borderColor");
        if (border == null) {
            border = Color.GRAY;
        }
        g2.setColor(border);
        g2.drawRoundRect(0, 0, w - 1, h - 1, ARC, ARC);

        g2.dispose();
        super.paintComponent(g);
    }
}