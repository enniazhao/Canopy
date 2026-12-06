package csc207.g2.framework.tasks;

import com.formdev.flatlaf.FlatClientProperties;
import csc207.g2.adapters.ai.AddBreakdownTasksController;
import csc207.g2.adapters.ai.AiBreakdownState;
import csc207.g2.adapters.ai.AiBreakdownViewModel;
import csc207.g2.adapters.ai.GenerateBreakdownController;
import csc207.g2.adapters.ai.SubtaskSuggestionView;
import csc207.g2.adapters.tasks.TaskDetailData;
import csc207.g2.framework.components.BackgroundTask;
import csc207.g2.framework.components.Card;
import csc207.g2.framework.components.PreferredHeight;
import csc207.g2.framework.components.ScrollableStackPanel;
import csc207.g2.framework.components.Toast;
import csc207.g2.framework.components.UiBadge;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Window;
import java.beans.PropertyChangeListener;
import java.util.ArrayList;
import java.util.List;

/**
 * Modal dialog displaying AI-suggested study subtasks for an assignment and letting the student
 * add any checked steps as persistent custom tasks.
 */
public class AiBreakdownDialog extends JDialog {

    private static final String MUTED = "foreground: $Label.disabledForeground";
    private static final String LOADING_CARD = "loading";
    private static final String ERROR_CARD = "error";
    private static final String RESULTS_CARD = "results";

    private final TaskDetailData task;
    private final AiBreakdownViewModel viewModel;
    private final GenerateBreakdownController generateController;
    private final AddBreakdownTasksController addTasksController;

    private final CardLayout bodyCards = new CardLayout();
    private final JPanel bodyPanel = new JPanel(bodyCards);
    private final JLabel errorMessageLabel = new JLabel("", SwingConstants.CENTER);
    private final JLabel saveErrorLabel = new JLabel();
    private final JPanel resultsContainer = new JPanel(new BorderLayout(0, 12));
    private final JButton regenerateButton = new JButton("Regenerate");
    private final JButton addTasksButton = new JButton("Add as Custom Tasks");

    private final List<SubtaskCheckRow> checkRows = new ArrayList<>();
    private final PropertyChangeListener stateListener;

    public AiBreakdownDialog(Component owner,
                             TaskDetailData task,
                             AiBreakdownViewModel viewModel,
                             GenerateBreakdownController generateController,
                             AddBreakdownTasksController addTasksController) {
        this(owner, task, viewModel, generateController, addTasksController, true);
    }

    AiBreakdownDialog(Component owner,
                      TaskDetailData task,
                      AiBreakdownViewModel viewModel,
                      GenerateBreakdownController generateController,
                      AddBreakdownTasksController addTasksController,
                      boolean autoStart) {
        super(owner != null ? SwingUtilities.getWindowAncestor(owner) : (Window) null,
                "AI Study Assistant",
                ModalityType.APPLICATION_MODAL);
        this.task = task;
        this.viewModel = viewModel;
        this.generateController = generateController;
        this.addTasksController = addTasksController;

        setContentPane(buildContent());
        setMinimumSize(new Dimension(540, 440));
        setPreferredSize(new Dimension(580, 520));
        pack();
        setLocationRelativeTo(owner);

        this.stateListener = evt -> {
            AiBreakdownState state = viewModel.getState();
            if (SwingUtilities.isEventDispatchThread()) {
                render(state);
            } else {
                SwingUtilities.invokeLater(() -> render(state));
            }
        };
        viewModel.addPropertyChangeListener(stateListener);

        if (autoStart) {
            requestBreakdown();
        } else {
            render(viewModel.getState());
        }
    }

    @Override
    public void dispose() {
        viewModel.removePropertyChangeListener(stateListener);
        super.dispose();
    }

    private JPanel buildContent() {
        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        root.add(buildHeader(), BorderLayout.NORTH);

        bodyPanel.add(buildLoadingPanel(), LOADING_CARD);
        bodyPanel.add(buildErrorPanel(), ERROR_CARD);
        bodyPanel.add(resultsContainer, RESULTS_CARD);
        root.add(bodyPanel, BorderLayout.CENTER);

        root.add(buildFooter(), BorderLayout.SOUTH);
        return root;
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);

        String badgeText = task != null && task.courseCode() != null && !task.courseCode().isBlank()
                ? task.courseCode()
                : "Study Breakdown";
        JLabel badge = UiBadge.pill(badgeText, "Component.accentColor", 3, 9, "small");
        badge.setAlignmentX(Component.LEFT_ALIGNMENT);

        String titleText = task != null && task.title() != null ? task.title() : "Assignment";
        JLabel title = new JLabel(
                "<html><body style='width: 100%'>" + UiBadge.escapeHtml(titleText) + "</body></html>");
        title.putClientProperty(FlatClientProperties.STYLE_CLASS, "h2");
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        header.add(badge);
        header.add(Box.createVerticalStrut(6));
        header.add(title);
        return header;
    }

    private JPanel buildLoadingPanel() {
        JPanel center = new JPanel();
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setOpaque(false);

        JProgressBar progress = new JProgressBar();
        progress.setIndeterminate(true);
        progress.setMaximumSize(new Dimension(260, 12));
        progress.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = new JLabel("Breaking down assignment into study subtasks...");
        title.putClientProperty(FlatClientProperties.STYLE, "font: $semibold.font");
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel hint = new JLabel("Estimating effort and ordering actionable steps via OpenRouter.");
        hint.putClientProperty(FlatClientProperties.STYLE_CLASS, "small");
        hint.putClientProperty(FlatClientProperties.STYLE, MUTED);
        hint.setAlignmentX(Component.CENTER_ALIGNMENT);

        center.add(Box.createVerticalGlue());
        center.add(progress);
        center.add(Box.createVerticalStrut(14));
        center.add(title);
        center.add(Box.createVerticalStrut(4));
        center.add(hint);
        center.add(Box.createVerticalGlue());
        return center;
    }

    private JPanel buildErrorPanel() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);

        final Card card = new Card();
        JLabel heading = new JLabel("Couldn't generate study breakdown");
        heading.putClientProperty(FlatClientProperties.STYLE_CLASS, "h3");
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        errorMessageLabel.setHorizontalAlignment(SwingConstants.LEFT);
        errorMessageLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton retryBtn = new JButton("Try Again");
        retryBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        retryBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        retryBtn.addActionListener(e -> requestBreakdown());

        card.add(heading);
        card.add(Box.createVerticalStrut(8));
        card.add(errorMessageLabel);
        card.add(Box.createVerticalStrut(14));
        card.add(retryBtn);
        PreferredHeight.cap(card);

        wrapper.add(card, BorderLayout.NORTH);
        return wrapper;
    }

    private JPanel buildFooter() {
        JPanel wrapper = new JPanel(new BorderLayout(0, 8));
        wrapper.setOpaque(false);

        saveErrorLabel.putClientProperty(FlatClientProperties.STYLE_CLASS, "small");
        saveErrorLabel.putClientProperty(FlatClientProperties.STYLE, "foreground: $Component.error.focusedBorderColor");
        saveErrorLabel.setVisible(false);
        wrapper.add(saveErrorLabel, BorderLayout.NORTH);

        JPanel footer = new JPanel(new BorderLayout(8, 0));
        footer.setOpaque(false);
        wrapper.add(footer, BorderLayout.CENTER);

        regenerateButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        regenerateButton.addActionListener(e -> requestBreakdown());
        footer.add(regenerateButton, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);

        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        cancelBtn.addActionListener(e -> dispose());

        addTasksButton.putClientProperty(FlatClientProperties.STYLE_CLASS, "primary");
        addTasksButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addTasksButton.setEnabled(false);
        addTasksButton.addActionListener(e -> addSelectedSubtasks());

        right.add(cancelBtn);
        right.add(addTasksButton);
        footer.add(right, BorderLayout.EAST);
        return wrapper;
    }

    private void requestBreakdown() {
        String title = task != null ? task.title() : "";
        String courseCode = task != null ? task.courseCode() : null;
        String dueDate = task != null && task.dueAt() != null ? task.dueAt().toLocalDate().toString() : null;
        viewModel.update(AiBreakdownState.loading(title, courseCode, dueDate));
        BackgroundTask.run(
                () -> generateController.execute(task),
                () -> {},
                failure -> viewModel.update(viewModel.getState()
                        .failed("AI breakdown failed: " + failure.getMessage())));
    }

    private void render(AiBreakdownState state) {
        if (state == null) {
            return;
        }
        if (state.savedNotice() != null) {
            Toast.success(state.savedNotice());
            dispose();
            return;
        }
        if (state.saveError() != null) {
            // Saving failed: keep the current results and checkbox selections so the student can retry.
            showSaveError(state.saveError());
            regenerateButton.setEnabled(true);
            updateAddButtonState();
            return;
        }
        showSaveError(null);
        if (state.loading()) {
            regenerateButton.setEnabled(false);
            addTasksButton.setEnabled(false);
            addTasksButton.setText("Add as Custom Tasks");
            bodyCards.show(bodyPanel, LOADING_CARD);
            return;
        }
        regenerateButton.setEnabled(true);
        if (state.errorMessage() != null) {
            errorMessageLabel.setText("<html><body style='width: 440px'>"
                    + UiBadge.escapeHtml(state.errorMessage()) + "</body></html>");
            addTasksButton.setEnabled(false);
            addTasksButton.setText("Add as Custom Tasks");
            bodyCards.show(bodyPanel, ERROR_CARD);
            return;
        }
        populateResults(state);
        bodyCards.show(bodyPanel, RESULTS_CARD);
    }

    private void populateResults(AiBreakdownState state) {
        resultsContainer.removeAll();
        checkRows.clear();

        if (!state.summary().isBlank() || state.totalEstimatedMinutes() > 0) {
            final Card summaryCard = new Card(new BorderLayout(10, 6));
            JPanel top = new JPanel(new BorderLayout(8, 0));
            top.setOpaque(false);

            JLabel overviewTitle = new JLabel("Study Plan Overview");
            overviewTitle.putClientProperty(FlatClientProperties.STYLE, "font: $semibold.font");
            top.add(overviewTitle, BorderLayout.WEST);

            String totalEffort = state.formattedTotalEffort();
            if (!totalEffort.isEmpty()) {
                JLabel effortBadge = UiBadge.pill("Est. " + totalEffort, "Component.accentColor", 3, 9, "small");
                top.add(effortBadge, BorderLayout.EAST);
            }
            summaryCard.add(top, BorderLayout.NORTH);

            if (!state.summary().isBlank()) {
                JTextArea summaryText = readOnlyText(state.summary());
                summaryCard.add(summaryText, BorderLayout.CENTER);
            }
            resultsContainer.add(summaryCard, BorderLayout.NORTH);
        }

        ScrollableStackPanel list = new ScrollableStackPanel(2, 2, 2, 2);
        for (SubtaskSuggestionView subtask : state.subtasks()) {
            JCheckBox checkBox = new JCheckBox("", true);
            checkBox.setOpaque(false);
            checkBox.addActionListener(e -> updateAddButtonState());
            checkRows.add(new SubtaskCheckRow(checkBox, subtask));

            Card stepCard = new Card(new BorderLayout(10, 4));
            stepCard.add(checkBox, BorderLayout.WEST);

            JPanel textStack = new JPanel();
            textStack.setLayout(new BoxLayout(textStack, BoxLayout.Y_AXIS));
            textStack.setOpaque(false);

            JPanel titleRow = new JPanel(new BorderLayout(8, 0));
            titleRow.setOpaque(false);
            titleRow.setAlignmentX(Component.LEFT_ALIGNMENT);

            JLabel stepTitle = new JLabel("<html><body style='width: 340px'>"
                    + UiBadge.escapeHtml(subtask.title()) + "</body></html>");
            stepTitle.putClientProperty(FlatClientProperties.STYLE, "font: $semibold.font");
            titleRow.add(stepTitle, BorderLayout.CENTER);

            String stepEffort = subtask.formattedEffort();
            if (!stepEffort.isEmpty()) {
                titleRow.add(UiBadge.pill(stepEffort, null, 2, 8, "small"), BorderLayout.EAST);
            }
            textStack.add(titleRow);

            if (subtask.notes() != null && !subtask.notes().isBlank()) {
                textStack.add(Box.createVerticalStrut(4));
                JTextArea notes = readOnlyText(subtask.notes());
                notes.putClientProperty(FlatClientProperties.STYLE, MUTED);
                notes.setAlignmentX(Component.LEFT_ALIGNMENT);
                textStack.add(notes);
            }

            stepCard.add(textStack, BorderLayout.CENTER);
            PreferredHeight.cap(stepCard);
            list.add(stepCard);
            list.add(Box.createVerticalStrut(8));
        }

        JScrollPane scroll = new JScrollPane(list);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        resultsContainer.add(scroll, BorderLayout.CENTER);

        updateAddButtonState();
        resultsContainer.revalidate();
        resultsContainer.repaint();
    }

    private void showSaveError(String message) {
        boolean visible = message != null && !message.isBlank();
        saveErrorLabel.setText(visible ? "<html>" + UiBadge.escapeHtml(message) + "</html>" : "");
        saveErrorLabel.setVisible(visible);
    }

    private void updateAddButtonState() {
        long selectedCount = checkRows.stream().filter(row -> row.checkBox().isSelected()).count();
        addTasksButton.setEnabled(selectedCount > 0);
        addTasksButton.setText(selectedCount > 0
                ? "Add as Custom Tasks (" + selectedCount + ")"
                : "Add as Custom Tasks");
    }

    private void addSelectedSubtasks() {
        List<SubtaskSuggestionView> selected = checkRows.stream()
                .filter(row -> row.checkBox().isSelected())
                .map(SubtaskCheckRow::subtask)
                .toList();
        AiBreakdownState current = viewModel.getState();
        addTasksController.execute(selected, current.courseCode(), current.dueDate(), current.assignmentTitle());
    }

    private static JTextArea readOnlyText(String text) {
        JTextArea area = new JTextArea(text);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setOpaque(false);
        area.setBorder(BorderFactory.createEmptyBorder());
        return area;
    }

    private record SubtaskCheckRow(JCheckBox checkBox, SubtaskSuggestionView subtask) {
    }
}
