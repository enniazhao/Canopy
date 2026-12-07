package csc207.g2.framework.pomodoro;

import com.formdev.flatlaf.FlatClientProperties;
import csc207.g2.adapters.pomodoro.PomodoroController;
import csc207.g2.adapters.pomodoro.PomodoroViewModel;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.UIManager;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Frame;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsConfiguration;
import java.awt.Insets;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Objects;

/**
 * A small always-on-top window that floats over the app and shows the Pomodoro timer. It can be dragged
 * anywhere, and minimized into a compact pill ({@link PomodoroPill}) that shows only the countdown.
 * Both views observe the same {@link PomodoroViewModel}, so minimizing never interrupts a running timer.
 */
public final class FloatingPomodoroWindow extends JDialog {

    private static final String EXPANDED = "expanded";
    private static final String MINIMIZED = "minimized";
    private static final int ARC = 22;
    private static final int MARGIN = 24;
    private static final int DRAG_THRESHOLD = 4;

    private final CardLayout cards = new CardLayout();
    private final JPanel body = new JPanel(cards) {
        /** A CardLayout is as big as its biggest card; the window must be as big as the visible one. */
        @Override
        public Dimension getPreferredSize() {
            for (Component card : getComponents()) {
                if (card.isVisible()) {
                    return card.getPreferredSize();
                }
            }
            return super.getPreferredSize();
        }
    };
    private final PomodoroPanel panel;
    private final PomodoroPill pill;

    private boolean minimized;
    private boolean positioned;

    /**
     * Creates the floating timer, initially expanded and hidden.
     *
     * @param owner the main application window; the timer minimizes and closes together with it
     * @param viewModel the Pomodoro view model both views observe
     * @param controller the controller that receives the timer's user actions
     */
    public FloatingPomodoroWindow(Frame owner, PomodoroViewModel viewModel, PomodoroController controller) {
        super(owner);
        Objects.requireNonNull(viewModel, "viewModel must not be null");
        Objects.requireNonNull(controller, "controller must not be null");
        setUndecorated(true);
        setAlwaysOnTop(true);
        setFocusableWindowState(false);
        setAutoRequestFocus(false);
        setBackground(new Color(0, 0, 0, 0));
        setType(Type.UTILITY);

        panel = new PomodoroPanel(viewModel, controller);
        pill = new PomodoroPill(viewModel, controller);
        pill.setOnExpand(this::expand);

        JPanel expandedView = new JPanel(new BorderLayout());
        expandedView.setOpaque(false);
        expandedView.add(buildHeader(), BorderLayout.NORTH);
        expandedView.add(panel, BorderLayout.CENTER);

        body.setOpaque(false);
        body.add(expandedView, EXPANDED);
        body.add(pill, MINIMIZED);

        RoundedPanel root = new RoundedPanel();
        root.add(body, BorderLayout.CENTER);
        setContentPane(root);

        installDragging(root, null);
        installDragging(panel, null);
        installDragging(pill, this::expand);
        installDragging(pill.dragHandle(), this::expand);
        pack();
    }

    private JPanel buildHeader() {
        JLabel title = new JLabel("Focus timer");
        title.putClientProperty(FlatClientProperties.STYLE_CLASS, "small");
        title.putClientProperty(FlatClientProperties.STYLE, "foreground: $Label.disabledForeground");

        JButton minimizeButton = new JButton("—");
        minimizeButton.setName("pomodoro.minimize");
        minimizeButton.putClientProperty(FlatClientProperties.BUTTON_TYPE,
                FlatClientProperties.BUTTON_TYPE_TOOLBAR_BUTTON);
        minimizeButton.setToolTipText("Minimize timer");
        minimizeButton.setFocusable(false);
        minimizeButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        minimizeButton.addActionListener(e -> minimize());

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(8, 16, 0, 10));
        header.setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
        header.add(title, BorderLayout.WEST);
        header.add(minimizeButton, BorderLayout.EAST);
        installDragging(header, null);
        installDragging(title, null);
        return header;
    }

    /** Shows the timer, placing it in the bottom-right corner of the owner window the first time. */
    public void showFloating() {
        if (!positioned) {
            positionInOwnerCorner();
            positioned = true;
        }
        setVisible(true);
    }

    /** Hides the timer without touching its running state. */
    public void hideFloating() {
        setVisible(false);
    }

    /** Collapses the timer into the compact pill, keeping the bottom-right corner where it was. */
    public void minimize() {
        switchTo(true);
    }

    /** Expands the pill back into the full timer, keeping the bottom-right corner where it was. */
    public void expand() {
        switchTo(false);
    }

    private void switchTo(boolean showMinimized) {
        if (minimized == showMinimized) {
            return;
        }
        minimized = showMinimized;
        cards.show(body, minimized ? MINIMIZED : EXPANDED);
        Rectangle before = getBounds();
        pack();
        Dimension size = getSize();
        setLocation(clampToScreen(new Point(before.x + before.width - size.width,
                before.y + before.height - size.height), size));
    }

    private void positionInOwnerCorner() {
        Frame owner = (Frame) getOwner();
        Dimension size = getSize();
        Rectangle area = owner != null && owner.isShowing() ? owner.getBounds() : screenBounds();
        setLocation(clampToScreen(new Point(area.x + area.width - size.width - MARGIN,
                area.y + area.height - size.height - MARGIN), size));
    }

    private Point clampToScreen(Point wanted, Dimension size) {
        Rectangle screen = screenBounds();
        int x = Math.max(screen.x, Math.min(wanted.x, screen.x + screen.width - size.width));
        int y = Math.max(screen.y, Math.min(wanted.y, screen.y + screen.height - size.height));
        return new Point(x, y);
    }

    private Rectangle screenBounds() {
        GraphicsConfiguration config = getGraphicsConfiguration();
        if (config == null) {
            return new Rectangle(0, 0, 1280, 720);
        }
        Rectangle bounds = config.getBounds();
        Insets insets = Toolkit.getDefaultToolkit().getScreenInsets(config);
        return new Rectangle(bounds.x + insets.left, bounds.y + insets.top,
                bounds.width - insets.left - insets.right, bounds.height - insets.top - insets.bottom);
    }

    /**
     * Makes {@code handle} drag the whole window. A press-and-release that barely moves counts as a
     * click and runs {@code onClick} (when given).
     */
    private void installDragging(JComponent handle, Runnable onClick) {
        MouseAdapter drag = new MouseAdapter() {
            private Point pressOnScreen;
            private Point windowAtPress;
            private boolean dragged;

            @Override
            public void mousePressed(MouseEvent e) {
                pressOnScreen = e.getLocationOnScreen();
                windowAtPress = getLocation();
                dragged = false;
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if (pressOnScreen == null) {
                    return;
                }
                Point now = e.getLocationOnScreen();
                int dx = now.x - pressOnScreen.x;
                int dy = now.y - pressOnScreen.y;
                if (Math.abs(dx) > DRAG_THRESHOLD || Math.abs(dy) > DRAG_THRESHOLD) {
                    dragged = true;
                }
                if (dragged) {
                    setLocation(clampToScreen(new Point(windowAtPress.x + dx, windowAtPress.y + dy), getSize()));
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (!dragged && onClick != null && minimized) {
                    onClick.run();
                }
                pressOnScreen = null;
            }
        };
        handle.addMouseListener(drag);
        handle.addMouseMotionListener(drag);
    }

    // ---- package-visible helpers for UI testing ----

    boolean isMinimized() {
        return minimized;
    }

    PomodoroPill pill() {
        return pill;
    }

    PomodoroPanel panel() {
        return panel;
    }

    /** Rounded, bordered card background; the window itself is transparent so the corners show through. */
    private static final class RoundedPanel extends JPanel {

        RoundedPanel() {
            super(new BorderLayout());
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(1, 1, 1, 1));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color fill = UIManager.getColor("Panel.background");
            Color line = UIManager.getColor("Component.borderColor");
            g2.setColor(fill != null ? fill : Color.WHITE);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, ARC, ARC);
            g2.setColor(line != null ? line : Color.GRAY);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, ARC, ARC);
            g2.dispose();
        }
    }
}
