package csc207.g2.framework.tasks;

import com.formdev.flatlaf.FlatClientProperties;
import csc207.g2.adapters.dashboard.DashboardViewModel;
import csc207.g2.adapters.pomodoro.PomodoroState;
import csc207.g2.adapters.pomodoro.PomodoroViewModel;
import csc207.g2.adapters.tasks.TaskDetailData;
import csc207.g2.framework.components.Card;
import csc207.g2.framework.components.Toast;
import csc207.g2.framework.components.UiBadge;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JTextArea;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Desktop;
import java.awt.GridLayout;
import java.net.URI;
import java.time.format.DateTimeFormatter;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import javax.swing.JSpinner;
import javax.swing.SpinnerDateModel;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Date;
import java.awt.FlowLayout;

/**
 * Right-hand detail pane displaying either a Canvas assignment or a custom task.
 */
public class TaskDetailPanel extends JPanel {

    private static final String MUTED = "foreground: $Label.disabledForeground";
    private static final String EMPTY = "empty";
    private static final String CONTENT = "content";
    private static final DateTimeFormatter DUE_FORMAT = DateTimeFormatter.ofPattern("EEEE, MMM d, yyyy 'at' h:mm a");
    private static final DateTimeFormatter COMPACT_DUE = DateTimeFormatter.ofPattern("MMM d, yyyy • h:mm a");

    private final BiConsumer<TaskDetailData, Boolean> onToggleComplete;
    private final Consumer<TaskDetailData> onDeleteTask;
    private Consumer<TaskDetailData> onReopen;
    private BiConsumer<TaskDetailData, LocalDateTime> onSetDueDate;
    private Consumer<TaskDetailData> onAiBreakdown;

    public void setReopenHandler(Consumer<TaskDetailData> handler) {
        this.onReopen = handler;
    }

    /** Called with the new date, or null to go back to the original, when the student changes a due date. */
    public void setDueDateHandler(BiConsumer<TaskDetailData, LocalDateTime> handler) {
        this.onSetDueDate = handler;
    }

    /** Called when the student clicks "AI Break Down" for the displayed task. */
    public void setAiBreakdownHandler(Consumer<TaskDetailData> handler) {
        this.onAiBreakdown = handler;
    }

    private final PomodoroViewModel pomodoroViewModel;
    private final Consumer<TaskDetailData> onFocusTask;

    private final CardLayout rootCards = new CardLayout();
    private final JPanel contentWrapper = new JPanel(new BorderLayout());

    private TaskDetailData currentTask;
    private JButton focusButton;

    public TaskDetailPanel(DashboardViewModel viewModel,
                           BiConsumer<TaskDetailData, Boolean> onToggleComplete,
                           Consumer<TaskDetailData> onDeleteTask) {
        this(viewModel, onToggleComplete, onDeleteTask, null, null);
    }

    public TaskDetailPanel(DashboardViewModel viewModel,
                           BiConsumer<TaskDetailData, Boolean> onToggleComplete,
                           Consumer<TaskDetailData> onDeleteTask,
                           PomodoroViewModel pomodoroViewModel,
                           Consumer<TaskDetailData> onFocusTask) {
        setLayout(rootCards);
        viewModel.addPropertyChangeListener(event -> {
            if (DashboardViewModel.STATE_CHANGED.equals(event.getPropertyName())) {
                if (SwingUtilities.isEventDispatchThread()) {
                    refresh(viewModel);
                } else {
                    SwingUtilities.invokeLater(() -> refresh(viewModel));
                }
            }
        });

        this.pomodoroViewModel = pomodoroViewModel;
        this.onFocusTask = onFocusTask;
        if (this.pomodoroViewModel != null) {
            this.pomodoroViewModel.addPropertyChangeListener(event -> {
                if (PomodoroViewModel.STATE_CHANGED.equals(event.getPropertyName())) {
                    if (SwingUtilities.isEventDispatchThread()) {
                        updateFocusButtonState();
                    } else {
                        SwingUtilities.invokeLater(this::updateFocusButtonState);
                    }
                }
            });
        }

        add(buildEmptyState(), EMPTY);
        add(contentWrapper, CONTENT);

        this.onToggleComplete = onToggleComplete;
        this.onDeleteTask = onDeleteTask;

        clearSelection();
    }

    /** Redraws the selected task from the latest rows, or clears the pane if it is gone. */
    private void refresh(DashboardViewModel viewModel) {
        if (currentTask == null) {
            return;
        }
        setTask(viewModel.getTaskRows().stream()
                .filter(row -> row.id().equals(currentTask.id()))
                .findFirst()
                .map(TaskDetailData::from)
                .orElse(null));
    }

    public void clearSelection() {
        this.currentTask = null;
        this.focusButton = null;
        rootCards.show(this, EMPTY);
    }

    public void setTask(TaskDetailData task) {
        if (task == null) {
            clearSelection();
            return;
        }
        this.currentTask = task;
        contentWrapper.removeAll();
        contentWrapper.add(buildDetailView(task), BorderLayout.CENTER);
        contentWrapper.revalidate();
        contentWrapper.repaint();
        rootCards.show(this, CONTENT);
    }

    private JPanel buildEmptyState() {
        JPanel empty = new JPanel(new BorderLayout());
        empty.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JLabel label = new JLabel("Select an assignment to view details", SwingConstants.CENTER);
        label.putClientProperty(FlatClientProperties.STYLE, MUTED);
        empty.add(label, BorderLayout.CENTER);
        return empty;
    }

    private JPanel buildDetailView(TaskDetailData task) {
        JPanel page = new JPanel(new BorderLayout(0, 12));
        page.setBorder(BorderFactory.createEmptyBorder(16, 12, 16, 16));

        page.add(buildHeader(task), BorderLayout.NORTH);
        page.add(buildBodyCard(task), BorderLayout.CENTER);
        JPanel south = new JPanel(new BorderLayout(0, 8));
        south.setOpaque(false);
        south.add(buildDueDateEditor(task), BorderLayout.NORTH);
        south.add(buildActionBar(task), BorderLayout.SOUTH);
        page.add(south, BorderLayout.SOUTH);
        return page;
    }

    private JPanel buildDueDateEditor(TaskDetailData task) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        row.setOpaque(false);

        LocalDateTime start = task.dueAt() != null ? task.dueAt() : LocalDateTime.now().withHour(23).withMinute(59);
        SpinnerDateModel model = new SpinnerDateModel(
                Date.from(start.atZone(ZoneId.systemDefault()).toInstant()), null, null, Calendar.MINUTE);
        JSpinner spinner = new JSpinner(model);
        String datePattern = task.isCanvasAssignment() ? "MMM d, yyyy h:mm a" : "MMM d, yyyy";
        spinner.setEditor(new JSpinner.DateEditor(spinner, datePattern));

        JButton set = new JButton("Set my due date");
        set.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        set.addActionListener(e -> {
            if (onSetDueDate != null && currentTask != null) {
                LocalDateTime chosen = ((Date) spinner.getValue()).toInstant()
                        .atZone(ZoneId.systemDefault()).toLocalDateTime();
                onSetDueDate.accept(currentTask, chosen);
            }
        });

        JButton reset = new JButton(task.isCanvasAssignment() ? "Reset to Canvas date" : "Clear due date");
        reset.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        reset.setEnabled(task.isCanvasAssignment() ? task.customDate() : task.dueAt() != null);
        reset.addActionListener(e -> {
            if (onSetDueDate != null && currentTask != null) {
                onSetDueDate.accept(currentTask, null);
            }
        });

        row.add(spinner);
        row.add(set);
        row.add(reset);
        return row;
    }

    private JPanel buildHeader(TaskDetailData task) {
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);

        String badgeText = task.isCanvasAssignment()
                ? (task.courseCode() != null && !task.courseCode().isBlank() ? task.courseCode() : "Canvas")
                : (task.hasParentTask() ? "Personal Subtask" : "Personal Task");
        JLabel badge = UiBadge.pill(badgeText,
                task.isCanvasAssignment() ? "Component.accentColor" : null, 3, 9, "small");

        JPanel topRow = new JPanel(new BorderLayout(8, 0));
        topRow.setOpaque(false);
        topRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        topRow.add(badge, BorderLayout.WEST);

        if (onFocusTask != null) {
            focusButton = new JButton("Focus");
            focusButton.putClientProperty(FlatClientProperties.STYLE_CLASS, "small");
            focusButton.putClientProperty(FlatClientProperties.STYLE, "margin: 3,10,3,10");
            focusButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            focusButton.addActionListener(e -> {
                if (currentTask != null) {
                    onFocusTask.accept(currentTask);
                }
            });
            updateFocusButtonState();
            topRow.add(focusButton, BorderLayout.EAST);
        } else {
            focusButton = null;
        }

        header.add(topRow);
        header.add(Box.createVerticalStrut(8));

        JLabel titleLabel = new JLabel(
                "<html><body style='width: 100%'>" + UiBadge.escapeHtml(task.title()) + "</body></html>");
        titleLabel.putClientProperty(FlatClientProperties.STYLE_CLASS, "h2");
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.add(titleLabel);
        header.add(Box.createVerticalStrut(12));

        header.add(task.isCanvasAssignment() ? buildAssignmentMetadata(task) : buildCustomTaskMetadata(task));
        return header;
    }

    private void updateFocusButtonState() {
        if (focusButton == null || currentTask == null) {
            return;
        }
        PomodoroState state = pomodoroViewModel != null ? pomodoroViewModel.getState() : null;
        boolean focused = state != null && state.isFocusedOn(currentTask.id());
        focusButton.setText(focused ? "Focusing" : "Focus");
        focusButton.setEnabled(!focused);
        focusButton.setToolTipText(focused
                ? "Linked to the Pomodoro focus timer"
                : "Link this task to the Pomodoro timer");
    }

    private Card buildBodyCard(TaskDetailData task) {
        final Card bodyCard = new Card(new BorderLayout(0, 8));
        JLabel sectionHeading = new JLabel(task.isCanvasAssignment() ? "Description" : "Notes");
        sectionHeading.putClientProperty(FlatClientProperties.STYLE, "font: $semibold.font");

        String rawText = task.descriptionOrNotes();
        String cleanText = task.isCanvasAssignment()
                ? stripHtml(rawText)
                : (rawText != null ? rawText.strip() : "");
        if (cleanText.isEmpty()) {
            cleanText = task.isCanvasAssignment()
                    ? "No description provided for this assignment."
                    : "No notes added.";
        }

        JTextArea textArea = new JTextArea(cleanText);
        textArea.setEditable(false);
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        textArea.setOpaque(false);
        textArea.setBorder(BorderFactory.createEmptyBorder());
        if (rawText == null || rawText.isBlank()) {
            textArea.putClientProperty(FlatClientProperties.STYLE, MUTED);
        }

        JScrollPane scroll = new JScrollPane(textArea);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        bodyCard.add(sectionHeading, BorderLayout.NORTH);
        bodyCard.add(scroll, BorderLayout.CENTER);
        return bodyCard;
    }

    private JPanel buildAssignmentMetadata(TaskDetailData task) {
        JPanel grid = new JPanel(new GridLayout(0, 2, 12, 10));
        grid.setOpaque(false);
        grid.setAlignmentX(Component.LEFT_ALIGNMENT);

        String dueStr = task.dueAt() != null ? task.dueAt().format(COMPACT_DUE) : "No due date";
        if (task.customDate()) {
            String canvas = task.originalDueAt() != null ? task.originalDueAt().format(COMPACT_DUE) : "none";
            dueStr = dueStr + "  (Canvas: " + canvas + ")";
        }
        String pointsStr = task.pointsPossible() != null
                ? UiBadge.formatNumber(task.pointsPossible()) + " pts"
                : "Ungraded";
        String weightStr = task.weightPercent() > 0
                ? UiBadge.formatNumber(task.weightPercent()) + "%"
                : "N/A";
        String statusStr = task.submitted() ? "Submitted"
                : task.graded() ? "Graded"
                : "Not submitted";

        grid.add(metaItem(task.customDate() ? "My Due Date" : "Due Date", dueStr, null));
        grid.add(metaItem("Submission", statusStr,
                (task.submitted() || task.graded()) ? "Component.success.focusedBorderColor" : MUTED));
        grid.add(metaItem("Points Possible", pointsStr, null));
        grid.add(metaItem("Group Weight", weightStr, null));

        return wrapMetadata(grid);
    }

    private JPanel buildCustomTaskMetadata(TaskDetailData task) {
        String dueStr = task.dueAt() != null ? task.dueAt().format(DUE_FORMAT) : "No due date";
        JPanel box = new JPanel();
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.setOpaque(false);
        box.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel dueItem = metaItem("Due Date", dueStr, null);
        dueItem.setAlignmentX(Component.LEFT_ALIGNMENT);
        box.add(dueItem);

        if (task.courseCode() != null && !task.courseCode().isBlank()) {
            box.add(Box.createVerticalStrut(8));
            JPanel courseItem = metaItem("Course", task.courseCode(), null);
            courseItem.setAlignmentX(Component.LEFT_ALIGNMENT);
            box.add(courseItem);
        }
        if (task.hasParentTask()) {
            box.add(Box.createVerticalStrut(8));
            JPanel parentItem = metaItem("Subtask of", task.parentTaskTitle(), null);
            parentItem.setAlignmentX(Component.LEFT_ALIGNMENT);
            box.add(parentItem);
        }
        return wrapMetadata(box);
    }

    private static JPanel wrapMetadata(JPanel content) {
        JPanel wrapper = new JPanel(new BorderLayout(0, 10));
        wrapper.setOpaque(false);
        wrapper.setAlignmentX(Component.LEFT_ALIGNMENT);
        wrapper.add(content, BorderLayout.CENTER);
        wrapper.add(new JSeparator(), BorderLayout.SOUTH);
        return wrapper;
    }

    private JPanel metaItem(String label, String value, String valueStyleOrColorKey) {
        JPanel box = new JPanel();
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.setOpaque(false);

        JLabel k = new JLabel(label);
        k.putClientProperty(FlatClientProperties.STYLE_CLASS, "small");
        k.putClientProperty(FlatClientProperties.STYLE, MUTED);

        JLabel v = new JLabel();
        v.putClientProperty("html.disable", Boolean.TRUE);
        v.setText(value);
        v.setToolTipText(value);
        if (valueStyleOrColorKey != null) {
            if (valueStyleOrColorKey.startsWith("foreground:")) {
                v.putClientProperty(FlatClientProperties.STYLE, valueStyleOrColorKey);
            } else {
                v.putClientProperty(FlatClientProperties.STYLE,
                        "font: $semibold.font; foreground:$" + valueStyleOrColorKey);
            }
        } else {
            v.putClientProperty(FlatClientProperties.STYLE, "font: $semibold.font");
        }

        box.add(k);
        box.add(Box.createVerticalStrut(2));
        box.add(v);
        return box;
    }

    private JPanel buildActionBar(TaskDetailData task) {
        JPanel bar = new JPanel(new BorderLayout(8, 0));
        bar.setOpaque(false);

        JPanel leftActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        leftActions.setOpaque(false);

        if (task.isCanvasAssignment()) {
            JButton openCanvasBtn = new JButton("Open in Canvas");
            openCanvasBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            openCanvasBtn.addActionListener(e -> openInBrowser(task.htmlUrl()));
            leftActions.add(openCanvasBtn);
        } else {
            JButton deleteBtn = new JButton("Delete Task");
            deleteBtn.putClientProperty(FlatClientProperties.STYLE_CLASS, "danger");
            deleteBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            deleteBtn.addActionListener(e -> {
                if (onDeleteTask != null) {
                    onDeleteTask.accept(task);
                }
            });
            leftActions.add(deleteBtn);
        }

        if (onAiBreakdown != null) {
            JButton aiBreakdownBtn = new JButton("AI Break Down");
            aiBreakdownBtn.setToolTipText("Break this assignment into study subtasks with AI");
            aiBreakdownBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            aiBreakdownBtn.addActionListener(e -> {
                if (currentTask != null) {
                    onAiBreakdown.accept(currentTask);
                }
            });
            leftActions.add(aiBreakdownBtn);
        }

        bar.add(leftActions, BorderLayout.WEST);

        // The explicit Move to To Do action keeps even older assignments visible past the overdue cutoff.
        boolean canReopen = onReopen != null && task.isCanvasAssignment() && !task.reopened()
                && (task.completed() || task.submitted() || task.graded());
        String buttonText = canReopen ? "Move to To Do" : task.completed() ? "Mark Incomplete" : "Mark Complete";
        JButton toggleCompleteBtn = new JButton(buttonText);
        if (canReopen) {
            toggleCompleteBtn.setToolTipText("Reopen in Canopy without changing your Canvas submission");
        }
        toggleCompleteBtn.putClientProperty(FlatClientProperties.STYLE_CLASS, "primary");
        toggleCompleteBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        toggleCompleteBtn.addActionListener(e -> {
            if (currentTask == null) {
                return;
            }
            if (canReopen) {
                onReopen.accept(currentTask);
            } else if (onToggleComplete != null) {
                onToggleComplete.accept(currentTask, !currentTask.completed());
            }
        });
        bar.add(toggleCompleteBtn, BorderLayout.EAST);

        return bar;
    }

    private static void openInBrowser(String url) {
        if (url == null || url.isBlank()) {
            Toast.error("No Canvas URL available for this assignment.");
            return;
        }
        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(new URI(url));
            } else {
                Toast.error("Opening links is not supported on this system.");
            }
        } catch (Exception ex) {
            Toast.error("Couldn't open Canvas link: " + ex.getMessage());
        }
    }

    private static String stripHtml(String html) {
        if (html == null || html.isBlank()) {
            return "";
        }
        String text = html
                .replaceAll("(?is)<(script|style)[^>]*>.*?</\1>", "")
                .replaceAll("(?i)<br\\s*/?>", "\n")
                .replaceAll("(?i)</p>", "\n\n")
                .replaceAll("(?i)</div>", "\n")
                .replaceAll("(?i)</li>", "\n")
                .replaceAll("(?i)<li[^>]*>", "• ")
                .replaceAll("<[^>]+>", "")
                .replace("&nbsp;", " ")
                .replace("&amp;", "&")
                .replace("&lt;", "<")
                .replace("&gt;", ">")
                .replace("&quot;", "\"")
                .replace("&#39;", "'");
        return text.replaceAll("\n{3,}", "\n\n").strip();
    }
}
