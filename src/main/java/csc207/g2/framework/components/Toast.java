package csc207.g2.framework.components;

import com.formdev.flatlaf.FlatClientProperties;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.JLabel;
import javax.swing.JLayeredPane;
import javax.swing.JPanel;
import javax.swing.JRootPane;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.UIManager;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Floating notification banner anchored to the bottom-right of a window's root pane.
 * Supports info, success, warning, error, and animated in-place loading states.
 */
public final class Toast {

    public enum Kind {
        INFO("Component.accentColor"),
        SUCCESS("Component.success.focusedBorderColor"),
        WARNING("Component.warning.focusedBorderColor"),
        ERROR("Component.error.focusedBorderColor"),
        LOADING("Component.accentColor");

        final String colorKey;

        Kind(String colorKey) {
            this.colorKey = colorKey;
        }
    }

    /** Handle returned by {@link #loading(String)} to resolve or dismiss a toast in-place. */
    public static final class ToastHandle {
        private final ToastCard card;

        private ToastHandle(ToastCard card) {
            this.card = card;
        }

        public void success(String message) {
            if (card != null) {
                card.transitionTo(Kind.SUCCESS, message);
            }
        }

        public void error(String message) {
            if (card != null) {
                card.transitionTo(Kind.ERROR, message);
            }
        }

        public void info(String message) {
            if (card != null) {
                card.transitionTo(Kind.INFO, message);
            }
        }

        public void warning(String message) {
            if (card != null) {
                card.transitionTo(Kind.WARNING, message);
            }
        }

        public void dismiss() {
            if (card != null) {
                Toast.dismiss(card);
            }
        }
    }

    private static JLayeredPane activeLayer;
    private static JPanel stack;

    private Toast() {
    }

    /** Installs the toast overlay container onto the given root pane. */
    public static void install(JRootPane rootPane) {
        if (rootPane == null) {
            return;
        }
        activeLayer = rootPane.getLayeredPane();

        stack = new JPanel();
        stack.setLayout(new BoxLayout(stack, BoxLayout.Y_AXIS));
        stack.setOpaque(false);

        activeLayer.add(stack, JLayeredPane.POPUP_LAYER);
        repositionStack();

        activeLayer.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                repositionStack();
            }
        });
    }

    public static void info(String message) {
        show(Kind.INFO, message);
    }

    public static void success(String message) {
        show(Kind.SUCCESS, message);
    }

    public static void warning(String message) {
        show(Kind.WARNING, message);
    }

    public static void error(String message) {
        show(Kind.ERROR, message);
    }

    /** Displays an animated loading toast that stays visible until resolved or dismissed. */
    public static ToastHandle loading(String message) {
        ToastCard card = show(Kind.LOADING, message);
        return new ToastHandle(card);
    }

    private static ToastCard show(Kind kind, String message) {
        if (activeLayer == null || stack == null || message == null || message.isBlank()) {
            return null;
        }

        ToastCard card = new ToastCard(kind, message);
        if (stack.getComponentCount() > 0) {
            stack.add(Box.createVerticalStrut(8));
        }
        stack.add(card);
        repositionStack();
        return card;
    }

    private static void dismiss(ToastCard card) {
        if (stack == null || card == null) {
            return;
        }
        card.stopTimers();

        int idx = -1;
        for (int i = 0; i < stack.getComponentCount(); i++) {
            if (stack.getComponent(i) == card) {
                idx = i;
                break;
            }
        }
        if (idx >= 0) {
            stack.remove(idx);
            if (idx > 0 && stack.getComponent(idx - 1) instanceof Box.Filler) {
                stack.remove(idx - 1);
            } else if (idx == 0 && stack.getComponentCount() > 0
                    && stack.getComponent(0) instanceof Box.Filler) {
                stack.remove(0);
            }
            repositionStack();
        }
    }

    private static void repositionStack() {
        if (activeLayer == null || stack == null) {
            return;
        }
        stack.revalidate();
        Dimension pref = stack.getPreferredSize();
        int margin = 20;
        int x = Math.max(margin, activeLayer.getWidth() - pref.width - margin);
        int y = Math.max(margin, activeLayer.getHeight() - pref.height - margin);
        stack.setBounds(x, y, pref.width, pref.height);
        stack.repaint();
    }

    private static final class ToastCard extends JPanel {

        private static final int ICON_SIZE = 18;
        private static final int MAX_TEXT_WIDTH = 300;

        private final JLabel iconLabel = new JLabel();
        private final JLabel textLabel = new JLabel();
        private final BadgeIcon badgeIcon;
        private Timer autoCloseTimer;
        private Timer spinnerTimer;

        ToastCard(Kind kind, String message) {
            super(new GridBagLayout());
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(11, 14, 11, 12));
            setAlignmentX(Component.RIGHT_ALIGNMENT);

            this.badgeIcon = new BadgeIcon(kind);
            iconLabel.setIcon(badgeIcon);
            iconLabel.setVerticalAlignment(SwingConstants.TOP);

            Font semibold = UIManager.getFont("semibold.font");
            if (semibold != null) {
                textLabel.setFont(semibold);
            }
            textLabel.putClientProperty(FlatClientProperties.STYLE, "font: $semibold.font");
            textLabel.setVerticalAlignment(SwingConstants.TOP);
            setFormattedMessage(message);

            JLabel closeIcon = new JLabel("✕");
            closeIcon.putClientProperty(FlatClientProperties.STYLE, "foreground: $Label.disabledForeground");
            closeIcon.setVerticalAlignment(SwingConstants.TOP);
            closeIcon.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            closeIcon.addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    Toast.dismiss(ToastCard.this);
                }
            });

            // Align the 18px icon center directly with the first-line cap-height midpoint
            FontMetrics fm = textLabel.getFontMetrics(textLabel.getFont());
            int capMidY = (int) Math.round(fm.getAscent() * 0.62);
            final int iconTop = Math.max(0, capMidY - (ICON_SIZE / 2));

            GridBagConstraints gbc = new GridBagConstraints();
            gbc.gridy = 0;

            gbc.gridx = 0;
            gbc.anchor = GridBagConstraints.FIRST_LINE_START;
            gbc.insets = new Insets(iconTop, 0, 0, 10);
            add(iconLabel, gbc);

            gbc.gridx = 1;
            gbc.weightx = 1.0;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.anchor = GridBagConstraints.FIRST_LINE_START;
            gbc.insets = new Insets(0, 0, 0, 12);
            add(textLabel, gbc);

            gbc.gridx = 2;
            gbc.weightx = 0;
            gbc.fill = GridBagConstraints.NONE;
            gbc.anchor = GridBagConstraints.FIRST_LINE_END;
            gbc.insets = new Insets(0, 0, 0, 0);
            add(closeIcon, gbc);

            applyState(kind);
        }

        void transitionTo(Kind newKind, String newMessage) {
            stopTimers();
            badgeIcon.setKind(newKind);
            setFormattedMessage(newMessage);
            iconLabel.repaint();
            applyState(newKind);
            Toast.repositionStack();
        }

        private void applyState(Kind kind) {
            if (kind == Kind.LOADING) {
                spinnerTimer = new Timer(30, e -> {
                    badgeIcon.advanceSpinner();
                    iconLabel.repaint();
                });
                spinnerTimer.start();
            } else {
                autoCloseTimer = new Timer(3500, e -> Toast.dismiss(this));
                autoCloseTimer.setRepeats(false);
                autoCloseTimer.start();
            }
        }

        private void setFormattedMessage(String message) {
            String escaped = message.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
            FontMetrics fm = textLabel.getFontMetrics(textLabel.getFont());
            if (fm.stringWidth(message) > MAX_TEXT_WIDTH) {
                textLabel.setText("<html><div style='width:" + MAX_TEXT_WIDTH + "px;'>" + escaped + "</div></html>");
            } else {
                textLabel.setText(message);
            }
        }

        void stopTimers() {
            if (autoCloseTimer != null) {
                autoCloseTimer.stop();
                autoCloseTimer = null;
            }
            if (spinnerTimer != null) {
                spinnerTimer.stop();
                spinnerTimer = null;
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            int arc = 12;

            Color bg = UIManager.getColor("TextField.background");
            if (bg == null) {
                bg = getBackground();
            }
            g2.setColor(bg);
            g2.fillRoundRect(0, 0, w - 1, h - 1, arc, arc);

            Color border = UIManager.getColor("Component.borderColor");
            if (border == null) {
                border = Color.GRAY;
            }
            g2.setColor(border);
            g2.drawRoundRect(0, 0, w - 1, h - 1, arc, arc);

            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** 18x18 status icon supporting static FlatLaf-themed badges and an animated loading spinner. */
    private static final class BadgeIcon implements Icon {

        private static final int SIZE = 18;
        private Kind kind;
        private int angle = 0;

        BadgeIcon(Kind kind) {
            this.kind = kind;
        }

        void setKind(Kind kind) {
            this.kind = kind;
        }

        void advanceSpinner() {
            angle = (angle - 14) % 360;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

            Color color = UIManager.getColor(kind.colorKey);
            if (color == null) {
                color = new Color(0x2E7D5B);
            }

            if (kind == Kind.LOADING) {
                g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 45));
                g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawOval(x + 2, y + 2, SIZE - 4, SIZE - 4);

                g2.setColor(color);
                g2.drawArc(x + 2, y + 2, SIZE - 4, SIZE - 4, angle, 110);
                g2.dispose();
                return;
            }

            g2.setColor(color);
            g2.fillOval(x, y, SIZE, SIZE);

            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            switch (kind) {
                case SUCCESS -> {
                    g2.drawLine(x + 5, y + 9, x + 8, y + 12);
                    g2.drawLine(x + 8, y + 12, x + 13, y + 6);
                }
                case ERROR -> {
                    g2.drawLine(x + 6, y + 6, x + 12, y + 12);
                    g2.drawLine(x + 12, y + 6, x + 6, y + 12);
                }
                case WARNING -> {
                    g2.drawLine(x + 9, y + 5, x + 9, y + 10);
                    g2.fillOval(x + 8, y + 12, 2, 2);
                }
                case INFO -> {
                    g2.fillOval(x + 8, y + 5, 2, 2);
                    g2.drawLine(x + 9, y + 8, x + 9, y + 13);
                }
                default -> {}
            }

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
    }
}