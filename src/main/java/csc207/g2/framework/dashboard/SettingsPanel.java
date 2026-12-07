package csc207.g2.framework.dashboard;

import com.formdev.flatlaf.FlatClientProperties;
import csc207.g2.adapters.login.LoginController;
import csc207.g2.adapters.logout.LogoutController;
import csc207.g2.adapters.settings.AiModelOption;
import csc207.g2.adapters.settings.OverdueCutoffOption;
import csc207.g2.adapters.settings.SettingsState;
import csc207.g2.adapters.settings.SettingsViewModel;
import csc207.g2.adapters.settings.TextSizeOption;
import csc207.g2.adapters.settings.UpdateAiSettingsController;
import csc207.g2.adapters.settings.UpdateOverdueLimitController;
import csc207.g2.adapters.settings.UpdateTextSizeController;
import csc207.g2.framework.components.BackgroundTask;
import csc207.g2.framework.components.Card;
import csc207.g2.framework.components.PreferredHeight;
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
import javax.swing.JSlider;
import javax.swing.JTextField;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * Settings screen for managing the Canvas connection, task preferences, text size, and logout.
 */
public class SettingsPanel extends JPanel {

    private static final String MUTED = "foreground: $Label.disabledForeground";
    private static final TextSizeOption[] TEXT_SIZES = TextSizeOption.values();

    private final JLabel currentConnectionLabel = new JLabel();
    private final JTextField domainField = new JTextField(26);
    private final JPasswordField apiKeyField = new JPasswordField(26);
    private final JButton saveButton = new JButton("Save Changes");
    private final JLabel currentAiStatusLabel = new JLabel();
    private final JComboBox<AiModelOption> aiModelBox = new JComboBox<>(AiModelOption.values());
    private final JPasswordField openRouterKeyField = new JPasswordField(26);
    private final JButton saveAiButton = new JButton("Save AI Settings");
    private final JButton clearAiKeyButton = new JButton("Clear Key");
    private final JComboBox<OverdueCutoffOption> overdueCutoffBox = new JComboBox<>(OverdueCutoffOption.values());
    private final JSlider textSizeSlider = new JSlider(0, TEXT_SIZES.length - 1, TextSizeOption.DEFAULT.ordinal());
    private final JLabel textSizeValue = new JLabel();
    private final JButton logoutButton = new JButton("Log Out");

    private boolean syncingOverdueBox;
    /** The text size last saved or asked for, so the slider only saves real changes. */
    private TextSizeOption chosenTextSize = TextSizeOption.DEFAULT;

    /**
     * Creates the settings panel without AI assistant controls.
     *
     * @param viewModel              the saved settings and the latest result
     * @param saveController         checks and saves new credentials
     * @param overdueLimitController saves the overdue-hiding preference
     * @param textSizeController     saves the text size preference
     * @param logout                 logs the user out
     */
    public SettingsPanel(SettingsViewModel viewModel,
                         LoginController saveController,
                         UpdateOverdueLimitController overdueLimitController,
                         UpdateTextSizeController textSizeController,
                         LogoutController logout) {
        this(viewModel, saveController, overdueLimitController, textSizeController, null, logout);
    }

    /**
     * Creates the settings panel with full Canvas, task, appearance, AI, and account controls.
     *
     * @param viewModel              the saved settings and the latest result
     * @param saveController         checks and saves new credentials
     * @param overdueLimitController saves the overdue-hiding preference
     * @param textSizeController     saves the text size preference
     * @param aiSettingsController   saves the AI Study Assistant model and OpenRouter API key
     * @param logout                 logs the user out
     */
    public SettingsPanel(SettingsViewModel viewModel,
                         LoginController saveController,
                         UpdateOverdueLimitController overdueLimitController,
                         UpdateTextSizeController textSizeController,
                         UpdateAiSettingsController aiSettingsController,
                         LogoutController logout) {
        super(new BorderLayout());

        add(buildHeader(), BorderLayout.NORTH);

        ScrollableStackPanel page = new ScrollableStackPanel(4, 24, 24, 24);
        page.add(buildConnectionCard((domain, token) -> save(saveController, domain, token)));
        page.add(Box.createVerticalStrut(16));
        page.add(buildAiAssistantCard((model, key) -> {
            if (aiSettingsController != null) {
                aiSettingsController.execute(model, key);
            }
        }));
        page.add(Box.createVerticalStrut(16));
        page.add(buildTaskPreferencesCard(option -> {
            if (overdueLimitController != null) {
                overdueLimitController.execute(option);
            }
        }));
        page.add(Box.createVerticalStrut(16));
        page.add(buildAppearanceCard(option -> {
            if (textSizeController != null) {
                textSizeController.execute(option);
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
        setAiSettings(initial.effectiveAiModel(), initial.safeOpenRouterApiKey());
        setOverdueCutoff(initial.effectiveOverdueCutoff());
        setTextSize(initial.effectiveTextSize());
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
            setTextSize(state.effectiveTextSize());
            Toast.error(state.error());
            return;
        }
        setConnectionInfo(state.canvasDomain(), state.apiKey());
        setAiSettings(state.effectiveAiModel(), state.safeOpenRouterApiKey());
        setOverdueCutoff(state.effectiveOverdueCutoff());
        setTextSize(state.effectiveTextSize());
        if (state.notice() != null) {
            Toast.success(state.notice());
        }
    }

    private void setAiSettings(AiModelOption model, String openRouterKey) {
        AiModelOption safeModel = model != null ? model : AiModelOption.DEFAULT;
        String safeKey = openRouterKey != null ? openRouterKey.strip() : "";
        aiModelBox.setSelectedItem(safeModel);
        openRouterKeyField.setText(safeKey);
        clearAiKeyButton.setEnabled(!safeKey.isEmpty());
        if (safeKey.isEmpty()) {
            currentAiStatusLabel.setText("Not configured — add an OpenRouter API key to use AI Break Down");
        } else {
            currentAiStatusLabel.setText("OpenRouter ready  •  " + safeModel + "  •  Key: " + maskToken(safeKey));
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

    private void setTextSize(TextSizeOption option) {
        chosenTextSize = option != null ? option : TextSizeOption.DEFAULT;
        textSizeSlider.setValue(chosenTextSize.ordinal());
        textSizeValue.setText(chosenTextSize.toString());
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

        JLabel subtitle = new JLabel(
                "Manage your Canvas API credentials, AI study assistant, task display, text size, and account.");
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
        final Card card = new Card();

        JLabel heading = new JLabel("Canvas Connection");
        heading.putClientProperty(FlatClientProperties.STYLE_CLASS, "h3");
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        currentConnectionLabel.putClientProperty(FlatClientProperties.STYLE_CLASS, "small");
        currentConnectionLabel.putClientProperty(FlatClientProperties.STYLE, MUTED);
        currentConnectionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        domainField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "q.utoronto.ca");
        domainField.setAlignmentX(Component.LEFT_ALIGNMENT);
        PreferredHeight.cap(domainField, 440);

        apiKeyField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Paste your access token");
        apiKeyField.putClientProperty(FlatClientProperties.STYLE, "showRevealButton: true");
        apiKeyField.setAlignmentX(Component.LEFT_ALIGNMENT);
        PreferredHeight.cap(apiKeyField, 440);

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

        PreferredHeight.cap(card);
        return card;
    }

    private JPanel buildAiAssistantCard(BiConsumer<AiModelOption, String> onSave) {
        final Card card = new Card();

        JLabel heading = new JLabel("AI Study Assistant (OpenRouter)");
        heading.putClientProperty(FlatClientProperties.STYLE_CLASS, "h3");
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        currentAiStatusLabel.putClientProperty(FlatClientProperties.STYLE_CLASS, "small");
        currentAiStatusLabel.putClientProperty(FlatClientProperties.STYLE, MUTED);
        currentAiStatusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        aiModelBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        PreferredHeight.cap(aiModelBox, 300);

        openRouterKeyField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "sk-or-v1-...");
        openRouterKeyField.putClientProperty(FlatClientProperties.STYLE, "showRevealButton: true");
        openRouterKeyField.setAlignmentX(Component.LEFT_ALIGNMENT);
        PreferredHeight.cap(openRouterKeyField, 440);

        saveAiButton.putClientProperty(FlatClientProperties.STYLE_CLASS, "primary");
        saveAiButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        saveAiButton.addActionListener(e -> {
            AiModelOption model = (AiModelOption) aiModelBox.getSelectedItem();
            String key = new String(openRouterKeyField.getPassword()).strip();
            if (onSave != null) {
                onSave.accept(model, key);
            }
        });

        clearAiKeyButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        clearAiKeyButton.addActionListener(e -> {
            AiModelOption model = (AiModelOption) aiModelBox.getSelectedItem();
            if (onSave != null) {
                onSave.accept(model, "");
            }
        });

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttonRow.setOpaque(false);
        buttonRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        buttonRow.add(saveAiButton);
        buttonRow.add(clearAiKeyButton);
        PreferredHeight.cap(buttonRow);

        card.add(heading);
        card.add(Box.createVerticalStrut(4));
        card.add(currentAiStatusLabel);
        card.add(Box.createVerticalStrut(14));
        card.add(fieldLabel("Model"));
        card.add(Box.createVerticalStrut(6));
        card.add(aiModelBox);
        card.add(Box.createVerticalStrut(12));
        card.add(fieldLabel("OpenRouter API Key"));
        card.add(Box.createVerticalStrut(6));
        card.add(openRouterKeyField);
        card.add(Box.createVerticalStrut(16));
        card.add(buttonRow);

        PreferredHeight.cap(card);
        return card;
    }

    private JPanel buildTaskPreferencesCard(Consumer<OverdueCutoffOption> onChange) {
        final Card card = new Card();

        JLabel heading = new JLabel("Tasks");
        heading.putClientProperty(FlatClientProperties.STYLE_CLASS, "h3");
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel desc = new JLabel(
                "Hide overdue tasks older than this from Overdue, To Do, All Tasks, and Home.");
        desc.putClientProperty(FlatClientProperties.STYLE_CLASS, "small");
        desc.putClientProperty(FlatClientProperties.STYLE, MUTED);
        desc.setAlignmentX(Component.LEFT_ALIGNMENT);

        overdueCutoffBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        PreferredHeight.cap(overdueCutoffBox, 240);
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

        PreferredHeight.cap(card);
        return card;
    }

    private JPanel buildAppearanceCard(Consumer<TextSizeOption> onChange) {
        final Card card = new Card();

        JLabel heading = new JLabel("Appearance");
        heading.putClientProperty(FlatClientProperties.STYLE_CLASS, "h3");
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel desc = new JLabel("Make text larger or smaller across Canopy.");
        desc.putClientProperty(FlatClientProperties.STYLE_CLASS, "small");
        desc.putClientProperty(FlatClientProperties.STYLE, MUTED);
        desc.setAlignmentX(Component.LEFT_ALIGNMENT);

        textSizeValue.putClientProperty(FlatClientProperties.STYLE, MUTED);
        JPanel labelRow = new JPanel();
        labelRow.setLayout(new BoxLayout(labelRow, BoxLayout.X_AXIS));
        labelRow.setOpaque(false);
        labelRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        labelRow.add(fieldLabel("Text size"));
        labelRow.add(Box.createHorizontalStrut(8));
        labelRow.add(textSizeValue);
        PreferredHeight.cap(labelRow);

        textSizeSlider.setMajorTickSpacing(1);
        textSizeSlider.setSnapToTicks(true);
        textSizeSlider.setPaintTicks(true);
        textSizeSlider.setOpaque(false);
        textSizeSlider.getAccessibleContext().setAccessibleName("Text size");
        textSizeSlider.addChangeListener(e -> {
            TextSizeOption chosen = TEXT_SIZES[textSizeSlider.getValue()];
            textSizeValue.setText(chosen.toString());
            // Save only once the thumb is let go: redrawing every window mid-drag would end the drag.
            if (!textSizeSlider.getValueIsAdjusting() && chosen != chosenTextSize && onChange != null) {
                chosenTextSize = chosen;
                SwingUtilities.invokeLater(() -> onChange.accept(chosen));
            }
        });

        JLabel smaller = new JLabel("A");
        smaller.putClientProperty(FlatClientProperties.STYLE, "font: $small.font; " + MUTED);
        JLabel larger = new JLabel("A");
        larger.putClientProperty(FlatClientProperties.STYLE, "font: $h2.regular.font; " + MUTED);

        JPanel sliderRow = new JPanel();
        sliderRow.setLayout(new BoxLayout(sliderRow, BoxLayout.X_AXIS));
        sliderRow.setOpaque(false);
        sliderRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        sliderRow.add(smaller);
        sliderRow.add(Box.createHorizontalStrut(10));
        sliderRow.add(textSizeSlider);
        sliderRow.add(Box.createHorizontalStrut(10));
        sliderRow.add(larger);
        PreferredHeight.cap(sliderRow, 360);

        card.add(heading);
        card.add(Box.createVerticalStrut(4));
        card.add(desc);
        card.add(Box.createVerticalStrut(14));
        card.add(labelRow);
        card.add(Box.createVerticalStrut(6));
        card.add(sliderRow);

        PreferredHeight.cap(card);
        return card;
    }

    private JPanel buildAccountCard(Runnable onLogout) {
        final Card card = new Card();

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
        PreferredHeight.cap(row);

        card.add(row);
        PreferredHeight.cap(card);
        return card;
    }

    private static JComponent fieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.putClientProperty(FlatClientProperties.STYLE, "font: $semibold.font");
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }
}
