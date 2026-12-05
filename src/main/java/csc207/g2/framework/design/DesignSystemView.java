package csc207.g2.framework.design;

import com.formdev.flatlaf.FlatClientProperties;
import csc207.g2.framework.components.ThemeToggle;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JProgressBar;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JSlider;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.Scrollable;
import javax.swing.SpinnerNumberModel;
import javax.swing.UIManager;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;

/**
 * Reference page showing the app's colors, type and components in the current theme.
 */
public class DesignSystemView extends JPanel {

    private static final String MUTED = "foreground: $Label.disabledForeground";

    /**
     * Creates the design system preview page.
     *
     * @param onBack called when the user leaves the page
     */
    public DesignSystemView(Runnable onBack) {
        super(new BorderLayout());
        add(header(onBack), BorderLayout.NORTH);

        Page page = new Page();
        page.addSection("Colors", "Theme colors from FlatLaf. They switch automatically in dark mode.", colors());
        page.addSection("Typography", "Inter, in FlatLaf's built-in text styles.", typography());
        page.addSection("Buttons", "Use one primary button per page, for its main action.", buttons());
        page.addSection("Inputs", "Text fields show a placeholder when empty and an outline for validation.", inputs());
        page.addSection("Selection", "Checkboxes, radio buttons, dropdowns and sliders.", selection());
        page.addSection("Progress", "Use the indeterminate bar when the duration is unknown.", progress());

        JScrollPane scrollPane = new JScrollPane(page);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane, BorderLayout.CENTER);
    }

    private static JComponent header(Runnable onBack) {
        JButton backButton = new JButton("← Back");
        backButton.putClientProperty(FlatClientProperties.BUTTON_TYPE, FlatClientProperties.BUTTON_TYPE_BORDERLESS);
        backButton.addActionListener(e -> onBack.run());

        JLabel title = new JLabel("Design system");
        title.putClientProperty(FlatClientProperties.STYLE_CLASS, "h3");

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        left.add(backButton);
        left.add(title);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.add(new JLabel("Dark mode"));
        right.add(new ThemeToggle());

        JPanel bar = new JPanel(new BorderLayout());
        bar.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 24));
        bar.add(left, BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);

        JPanel header = new JPanel(new BorderLayout());
        header.add(bar, BorderLayout.CENTER);
        header.add(new JSeparator(), BorderLayout.SOUTH);
        return header;
    }

    private static JComponent colors() {
        JPanel grid = new JPanel(new GridLayout(0, 3, 16, 16));
        grid.add(new Swatch("Accent", "Component.accentColor"));
        grid.add(new Swatch("Background", "Panel.background"));
        grid.add(new Swatch("Surface", "TextField.background"));
        grid.add(new Swatch("Text", "Label.foreground"));
        grid.add(new Swatch("Muted text", "Label.disabledForeground"));
        grid.add(new Swatch("Border", "Component.borderColor"));
        grid.add(new Swatch("Error", "Component.error.focusedBorderColor"));
        grid.add(new Swatch("Warning", "Component.warning.focusedBorderColor"));
        grid.add(new Swatch("Success", "Component.success.focusedBorderColor"));
        return grid;
    }

    private static JComponent typography() {
        String[][] styles = {
                {"Display", "h00"},
                {"Heading 1", "h1"},
                {"Heading 2", "h2"},
                {"Heading 3", "h3"},
                {"Heading 4", "h4"},
                {"Large", "large"},
                {"Body", null},
                {"Semibold", "semibold"},
                {"Small", "small"},
                {"Mini", "mini"},
        };

        JPanel table = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.anchor = GridBagConstraints.LINE_START;
        c.insets = new Insets(4, 0, 4, 24);
        for (int row = 0; row < styles.length; row++) {
            final String styleClass = styles[row][1];
            c.gridy = row;

            c.gridx = 0;
            c.weightx = 0;
            JLabel token = new JLabel(styleClass == null ? "(default)" : styleClass);
            token.putClientProperty(FlatClientProperties.STYLE, "font: $monospaced.font; " + MUTED);
            token.setPreferredSize(new Dimension(96, token.getPreferredSize().height));
            table.add(token, c);

            c.gridx = 1;
            c.weightx = 1;
            JLabel sample = new JLabel(styles[row][0] + " — Canopy keeps your courses in view");
            if (styleClass != null) {
                sample.putClientProperty(FlatClientProperties.STYLE_CLASS, styleClass);
            }
            table.add(sample, c);
        }
        return table;
    }

    private static JComponent buttons() {
        JButton primary = new JButton("Primary");
        primary.putClientProperty(FlatClientProperties.STYLE_CLASS, "primary");

        JButton secondary = new JButton("Secondary");

        JButton borderless = new JButton("Borderless");
        borderless.putClientProperty(FlatClientProperties.BUTTON_TYPE, FlatClientProperties.BUTTON_TYPE_BORDERLESS);

        JToggleButton toggle = new JToggleButton("Toggle", true);

        JButton disabled = new JButton("Disabled");
        disabled.setEnabled(false);

        return row(primary, secondary, borderless, toggle, disabled);
    }

    private static JComponent inputs() {
        JTextField placeholder = new JTextField();
        placeholder.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Placeholder text");

        final JTextField filled = new JTextField("q.utoronto.ca");

        JPasswordField password = new JPasswordField("secret-token");
        password.putClientProperty(FlatClientProperties.STYLE, "showRevealButton: true");

        JTextField error = new JTextField("not a url");
        error.putClientProperty(FlatClientProperties.OUTLINE, FlatClientProperties.OUTLINE_ERROR);

        JTextField warning = new JTextField("http://q.utoronto.ca");
        warning.putClientProperty(FlatClientProperties.OUTLINE, FlatClientProperties.OUTLINE_WARNING);

        JTextField disabled = new JTextField("Disabled");
        disabled.setEnabled(false);

        JPanel grid = new JPanel(new GridLayout(0, 3, 16, 16));
        grid.add(labeled("Empty", placeholder));
        grid.add(labeled("Filled", filled));
        grid.add(labeled("Password", password));
        grid.add(labeled("Error", error));
        grid.add(labeled("Warning", warning));
        grid.add(labeled("Disabled", disabled));
        return grid;
    }

    private static JComponent selection() {
        JCheckBox checked = new JCheckBox("Checked", true);
        JCheckBox unchecked = new JCheckBox("Unchecked");

        JRadioButton first = new JRadioButton("Option A", true);
        JRadioButton second = new JRadioButton("Option B");
        ButtonGroup group = new ButtonGroup();
        group.add(first);
        group.add(second);

        JComboBox<String> comboBox = new JComboBox<>(new String[]{"Fall 2026", "Winter 2027", "Summer 2027"});
        JSpinner spinner = new JSpinner(new SpinnerNumberModel(3, 0, 10, 1));
        JSlider slider = new JSlider(0, 100, 60);

        JPanel grid = new JPanel(new GridLayout(0, 3, 16, 16));
        grid.add(labeled("Checkbox", row(checked, unchecked)));
        grid.add(labeled("Radio", row(first, second)));
        grid.add(labeled("Dropdown", comboBox));
        grid.add(labeled("Spinner", spinner));
        grid.add(labeled("Slider", slider));
        return grid;
    }

    private static JComponent progress() {
        JProgressBar determinate = new JProgressBar(0, 100);
        determinate.setValue(65);
        JProgressBar indeterminate = new JProgressBar();
        indeterminate.setIndeterminate(true);

        JPanel grid = new JPanel(new GridLayout(0, 2, 16, 16));
        grid.add(labeled("Determinate", determinate));
        grid.add(labeled("Indeterminate", indeterminate));
        return grid;
    }

    private static JComponent row(JComponent... components) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        ((FlowLayout) row.getLayout()).setAlignOnBaseline(true);
        for (JComponent component : components) {
            row.add(component);
        }
        // Remove FlowLayout's outer gap so rows line up with the section text.
        row.setBorder(BorderFactory.createEmptyBorder(0, -12, 0, 0));
        return row;
    }

    private static JComponent labeled(String text, JComponent component) {
        JLabel label = new JLabel(text);
        label.putClientProperty(FlatClientProperties.STYLE_CLASS, "small");
        label.putClientProperty(FlatClientProperties.STYLE, MUTED);

        JPanel panel = new JPanel(new BorderLayout(0, 6));
        panel.add(label, BorderLayout.NORTH);
        panel.add(component, BorderLayout.CENTER);
        return panel;
    }

    /**
     * Vertical stack of sections that fills the scroll pane's width.
     */
    private static final class Page extends JPanel implements Scrollable {

        private final GridBagConstraints constraints = new GridBagConstraints();

        Page() {
            super(new GridBagLayout());
            setBorder(BorderFactory.createEmptyBorder(24, 32, 48, 32));
            constraints.gridx = 0;
            constraints.gridy = 0;
            constraints.weightx = 1;
            constraints.fill = GridBagConstraints.HORIZONTAL;
            constraints.anchor = GridBagConstraints.PAGE_START;
        }

        void addSection(String title, String description, JComponent content) {
            JLabel titleLabel = new JLabel(title);
            titleLabel.putClientProperty(FlatClientProperties.STYLE_CLASS, "h2");
            JLabel descriptionLabel = new JLabel(description);
            descriptionLabel.putClientProperty(FlatClientProperties.STYLE, MUTED);

            constraints.insets = new Insets(constraints.gridy == 0 ? 0 : 40, 0, 4, 0);
            add(titleLabel, constraints);
            constraints.gridy++;
            constraints.insets = new Insets(0, 0, 16, 0);
            add(descriptionLabel, constraints);
            constraints.gridy++;
            constraints.insets = new Insets(0, 0, 0, 0);
            add(content, constraints);
            constraints.gridy++;
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 16;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return visibleRect.height;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }

    /**
     * A color chip with its name and hex value; hover for its UIManager key. Reads the color when
     * painted, so it follows theme changes.
     */
    private static final class Swatch extends JPanel {

        private final String key;
        private final JLabel valueLabel = new JLabel();

        Swatch(String name, String key) {
            super(new BorderLayout(12, 0));
            this.key = key;

            JComponent chip = new JComponent() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(UIManager.getColor(key));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                    g2.setColor(UIManager.getColor("Component.borderColor"));
                    g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                    g2.dispose();
                }
            };
            chip.setPreferredSize(new Dimension(44, 44));

            JLabel nameLabel = new JLabel(name);
            nameLabel.putClientProperty(FlatClientProperties.STYLE_CLASS, "semibold");
            valueLabel.putClientProperty(FlatClientProperties.STYLE_CLASS, "small");
            valueLabel.putClientProperty(FlatClientProperties.STYLE, MUTED);

            JPanel text = new JPanel(new GridLayout(2, 1));
            text.add(nameLabel);
            text.add(valueLabel);

            add(chip, BorderLayout.WEST);
            add(text, BorderLayout.CENTER);
            setToolTipText("UIManager key: " + key);
            refreshValue();
        }

        @Override
        public void updateUI() {
            super.updateUI();
            // Called by the JPanel constructor before this class's fields are set.
            if (valueLabel != null) {
                refreshValue();
            }
        }

        private void refreshValue() {
            Color color = UIManager.getColor(key);
            String value;
            if (color == null) {
                value = "—";
            } else {
                value = String.format("#%06X", color.getRGB() & 0xFFFFFF);
                if (color.getAlpha() < 255) {
                    value += String.format(" at %d%%", Math.round(color.getAlpha() * 100 / 255f));
                }
            }
            valueLabel.setText(value);
        }
    }
}