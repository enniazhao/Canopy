package csc207.g2.framework.dashboard;

import com.formdev.flatlaf.FlatClientProperties;
import csc207.g2.adapters.login.LoginController;
import csc207.g2.adapters.logout.LogoutController;
import csc207.g2.adapters.settings.OverdueCutoffOption;
import csc207.g2.adapters.settings.SettingsState;
import csc207.g2.adapters.settings.SettingsViewModel;
import csc207.g2.adapters.settings.UpdateOverdueLimitController;
import csc207.g2.framework.components.BackgroundTask;
import csc207.g2.framework.components.Card;
import csc207.g2.framework.components.ScrollableStackPanel;
import csc207.g2.framework.components.Toast;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * Settings screen for managing the Canvas connection, task preferences, and logout.
 */
public class SettingsPanel extends JPanel {

    private static final String MUTED = "foreground: $Label.disabledForeground";

    private final JLabel currentConnectionLabel = new JLabel();
    private final JTextField domainField = new JTextField(26);
    private final JPasswordField apiKeyField = new JPasswordField(26);
    private final JButton saveButton = new JButton("Save Changes");
    private final JComboBox<OverdueCutoffOption> overdueCutoffBox = new JComboBox<>(OverdueCutoffOption.values());
    private final JButton logoutButton = new JButton("Log Out");

    private boolean syncingOverdueBox;

    /**
     * @param viewModel             the saved settings and the latest result
     * @param saveController        checks and saves new credentials
     * @param overdueLimitController saves the overdue-hiding preference
     * @param logout                logs the user out
     */
    public SettingsPanel(SettingsViewModel viewModel,
                         LoginController saveController,
                         UpdateOverdueLimitController overdueLimitController,
                         LogoutController logout) {
        super(new BorderLayout());

        add(buildHeader(), BorderLayout.NORTH);

        ScrollableStackPanel page = new ScrollableStackPanel(4, 24, 24, 24);
        page.add(buildConnectionCard((domain, token) -> save(saveController, domain, token)));
        page.add(Box.createVerticalStrut(16));
        page.add(buildTaskPreferencesCard(option -> {
            if (overdueLimitController != null) {
                overdueLimitController.execute(option);
            }
        }));
        page.add(Box.createVerticalStrut(16));
        page.add(buildAccountCard(logout::execute));

        JScrollPane scroll = new JScrollPane(page);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        add(scroll, BorderLayout.CENTER);

        SettingsState initial = viewModel.getState();
        setConnectionInfo(initial.canvasDomain(), initial.apiKey());
        setOverdueCutoff(initial.effectiveOverdueCutoff());
        viewModel.addPropertyChangeListener(event -> {
            SettingsState state = viewModel.getState();
            if (SwingUtilities.isEventDispatchThread()) {
                show(state);
            } else {
                SwingUtilities.invokeLater(() -> show(state));
            }
        });
    }

    private void show(SettingsState state) {
        if (state.error() != null) {
            // Leave what the user typed in place so it can be corrected.
            setOverdueCutoff(state.effectiveOverdueCutoff());
            Toast.error(state.error());
            return;
        }
        setConnectionInfo(state.canvasDomain(), state.apiKey());
        setOverdueCutoff(state.effectiveOverdueCutoff());
        if (state.notice() != null) {
            Toast.success(state.notice());
        }
    }

    private void setOverdueCutoff(OverdueCutoffOption option) {
        syncingOverdueBox = true;
        try {
            overdueCutoffBox.setSelectedItem(option != null ? option : OverdueCutoffOption.DEFAULT);
        } finally {
            syncingOverdueBox = false;
        }
    }

    private void save(LoginController saveController, String domain, String token) {
        setSaving(true);
        BackgroundTask.run(
                () -> saveController.execute(domain, token),
                () -> setSaving(false),
                failure -> Toast.error("Couldn't save Canvas credentials: " + failure.getMessage()));
    }

    /** Populates the current Canvas domain and masked token preview. */
    private void setConnectionInfo(String canvasDomain, String apiKey) {
        String safeDomain = canvasDomain != null ? canvasDomain.strip() : "";
        String safeKey = apiKey != null ? apiKey.strip() : "";

        domainField.setText(safeDomain);
        apiKeyField.setText(safeKey);

        if (safeDomain.isEmpty() && safeKey.isEmpty()) {
            currentConnectionLabel.setText("Not connected to Canvas");
        } else {
            currentConnectionLabel.setText("Connected to " + safeDomain + "  •  Token: " + maskToken(safeKey));
        }
    }

    /** Blocks saving and logging out while credentials are being checked. */
    private void setSaving(boolean saving) {
        saveButton.setEnabled(!saving);
        saveButton.setText(saving ? "Saving..." : "Save Changes");
        logoutButton.setEnabled(!saving);
    }

    private static String maskToken(String token) {
        if (token == null || token.isEmpty()) {
            return "None";
        }
        if (token.length() <= 6) {
            return "••••••";
        }
        return "••••••••" + token.substring(token.length() - 4);
    }

    private JPanel buildHeader() {
        JLabel title = new JLabel("Settings");
        title.putClientProperty(FlatClientProperties.STYLE_CLASS, "h2");

        JLabel subtitle = new JLabel("Manage your Canvas API credentials, task display, and account.");
        subtitle.putClientProperty(FlatClientProperties.STYLE, MUTED);

        JPanel text = new JPanel();
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.setOpaque(false);
        text.add(title);
        text.add(Box.createVerticalStrut(4));
        text.add(subtitle);

        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(BorderFactory.createEmptyBorder(20, 24, 12, 24));
        header.add(text, BorderLayout.WEST);
        return header;
    }

    private JPanel buildConnectionCard(BiConsumer<String, String> onSave) {
        Card card = new Card();

        JLabel heading = new JLabel("Canvas Connection");
        heading.putClientProperty(FlatClientProperties.STYLE_CLASS, "h3");
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        currentConnectionLabel.putClientProperty(FlatClientProperties.STYLE_CLASS, "small");
        currentConnectionLabel.putClientProperty(FlatClientProperties.STYLE, MUTED);
        currentConnectionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        domainField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "q.utoronto.ca");
        domainField.setAlignmentX(Component.LEFT_ALIGNMENT);
        domainField.setMaximumSize(new Dimension(440, domainField.getPreferredSize().height));

        apiKeyField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Paste your access token");
        apiKeyField.putClientProperty(FlatClientProperties.STYLE, "showRevealButton: true");
        apiKeyField.setAlignmentX(Component.LEFT_ALIGNMENT);
        apiKeyField.setMaximumSize(new Dimension(440, apiKeyField.getPreferredSize().height));

        saveButton.putClientProperty(FlatClientProperties.STYLE_CLASS, "primary");
        saveButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        saveButton.addActionListener(e -> {
            String domain = domainField.getText().strip();
            String token = new String(apiKeyField.getPassword()).strip();
            if (onSave != null) {
                onSave.accept(domain, token);
            }
        });

        card.add(heading);
        card.add(Box.createVerticalStrut(4));
        card.add(currentConnectionLabel);
        card.add(Box.createVerticalStrut(14));
        card.add(fieldLabel("Canvas URL"));
        card.add(Box.createVerticalStrut(6));
        card.add(domainField);
        card.add(Box.createVerticalStrut(12));
        card.add(fieldLabel("API Token"));
        card.add(Box.createVerticalStrut(6));
        card.add(apiKeyField);
        card.add(Box.createVerticalStrut(16));
        card.add(saveButton);

        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, card.getPreferredSize().height));
        return card;
    }

    private JPanel buildTaskPreferencesCard(Consumer<OverdueCutoffOption> onChange) {
        Card card = new Card();

        JLabel heading = new JLabel("Tasks");
        heading.putClientProperty(FlatClientProperties.STYLE_CLASS, "h3");
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel desc = new JLabel(
                "Hide overdue tasks older than this from Overdue, To Do, and Home.");
        desc.putClientProperty(FlatClientProperties.STYLE_CLASS, "small");
        desc.putClientProperty(FlatClientProperties.STYLE, MUTED);
        desc.setAlignmentX(Component.LEFT_ALIGNMENT);

        overdueCutoffBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        overdueCutoffBox.setMaximumSize(new Dimension(240, overdueCutoffBox.getPreferredSize().height));
        overdueCutoffBox.addActionListener(e -> {
            if (!syncingOverdueBox && onChange != null) {
                onChange.accept((OverdueCutoffOption) overdueCutoffBox.getSelectedItem());
            }
        });

        card.add(heading);
        card.add(Box.createVerticalStrut(4));
        card.add(desc);
        card.add(Box.createVerticalStrut(14));
        card.add(fieldLabel("Hide overdue tasks older than"));
        card.add(Box.createVerticalStrut(6));
        card.add(overdueCutoffBox);

        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, card.getPreferredSize().height));
        return card;
    }

    private JPanel buildAccountCard(Runnable onLogout) {
        Card card = new Card();

        JLabel heading = new JLabel("Account");
        heading.putClientProperty(FlatClientProperties.STYLE_CLASS, "h3");

        JLabel desc = new JLabel("Clear saved credentials from config.json and return to login.");
        desc.putClientProperty(FlatClientProperties.STYLE_CLASS, "small");
        desc.putClientProperty(FlatClientProperties.STYLE, MUTED);

        JPanel textStack = new JPanel();
        textStack.setLayout(new BoxLayout(textStack, BoxLayout.Y_AXIS));
        textStack.setOpaque(false);
        textStack.add(heading);
        textStack.add(Box.createVerticalStrut(2));
        textStack.add(desc);

        logoutButton.putClientProperty(FlatClientProperties.STYLE_CLASS, "danger");
        logoutButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logoutButton.addActionListener(e -> {
            if (onLogout != null) {
                onLogout.run();
            }
        });

        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.add(textStack, BorderLayout.CENTER);
        row.add(logoutButton, BorderLayout.EAST);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height));

        card.add(row);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, card.getPreferredSize().height));
        return card;
    }

    private static JComponent fieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.putClientProperty(FlatClientProperties.STYLE, "font: $semibold.font");
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }
}