package csc207.g2.framework.components;

import javax.swing.JComponent;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;

/**
 * Stops a component in a {@link javax.swing.BoxLayout} from stretching taller than its content, and keeps
 * that limit right when the text size changes.
 */
public final class PreferredHeight {

    private static final String MAX_WIDTH = "canopy.preferredHeight.maxWidth";

    private PreferredHeight() {
    }

    /** Limits {@code component} to its preferred height, letting it stretch to any width. */
    public static <T extends JComponent> T cap(T component) {
        return cap(component, Integer.MAX_VALUE);
    }

    /** Limits {@code component} to its preferred height and to {@code maxWidth}. */
    public static <T extends JComponent> T cap(T component, int maxWidth) {
        component.putClientProperty(MAX_WIDTH, maxWidth);
        fit(component, maxWidth);
        return component;
    }

    /**
     * Recalculates every limit under {@code root} after fonts have changed. Inner components go first, so an
     * outer component's height includes its contents' new heights.
     */
    public static void refresh(Component root) {
        if (root instanceof Container container) {
            for (Component child : container.getComponents()) {
                refresh(child);
            }
        }
        // Layouts such as BoxLayout cache their children's sizes; drop those worked out for the old text size.
        root.invalidate();
        if (root instanceof JComponent component && component.getClientProperty(MAX_WIDTH) instanceof Integer max) {
            fit(component, max);
        }
    }

    private static void fit(JComponent component, int maxWidth) {
        component.setMaximumSize(new Dimension(maxWidth, component.getPreferredSize().height));
    }
}
