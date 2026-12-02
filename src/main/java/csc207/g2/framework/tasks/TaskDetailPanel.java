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
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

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

    /** Redraws the selected task from the latest rows, or clears the pane if it is gone or its course was hidden. */
    private void refresh(DashboardViewModel viewModel) {
        if (currentTask == null) {
            return;
        }
        Set<String> hidden = viewModel.getHiddenCourses();
        setTask(viewModel.getTaskRows().stream()
                .filter(row -> row.id().equals(currentTask.id()))
                .filter(row -> row.courseCode() == null || !hidden.contains(row.courseCode()))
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
        page.add(buildActionBar(task), BorderLayout.SOUTH);
        return page;
    }

    private JPanel buildHeader(TaskDetailData task) {
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);

        String badgeText = task.isCanvasAssignment()
                ? (task.courseCode() != null && !task.courseCode().isBlank() ? task.courseCode() : "Canvas")
                : "Personal Task";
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

        JLabel titleLabel = new JLabel("<html><body style='width: 100%'>" + UiBadge.escapeHtml(task.title()) + "</body></html>");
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
        Card bodyCard = new Card(new BorderLayout(0, 8));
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
        String pointsStr = task.pointsPossible() != null
                ? UiBadge.formatNumber(task.pointsPossible()) + " pts"
                : "Ungraded";
        String weightStr = task.weightPercent() > 0
                ? UiBadge.formatNumber(task.weightPercent()) + "%"
                : "N/A";
        String statusStr = task.submitted() ? "Submitted"
                : task.graded() ? "Graded"
                : "Not submitted";

        grid.add(metaItem("Due Date", dueStr, null));
        grid.add(metaItem("Submission", statusStr,
                (task.submitted() || task.graded()) ? "Component.success.focusedBorderColor" : MUTED));
        grid.add(metaItem("Points Possible", pointsStr, null));
        grid.add(metaItem("Group Weight", weightStr, null));

        return wrapMetadata(grid);
    }

    private JPanel buildCustomTaskMetadata(TaskDetailData task) {
        String dueStr = task.dueAt() != null ? task.dueAt().format(DUE_FORMAT) : "No due date";
        return wrapMetadata(metaItem("Due Date", dueStr, null));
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

        JLabel v = new JLabel(value);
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

        if (task.isCanvasAssignment()) {
            JButton openCanvasBtn = new JButton("Open in Canvas");
            openCanvasBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            openCanvasBtn.addActionListener(e -> openInBrowser(task.htmlUrl()));
            bar.add(openCanvasBtn, BorderLayout.WEST);
        } else {
            JButton deleteBtn = new JButton("Delete Task");
            deleteBtn.putClientProperty(FlatClientProperties.STYLE_CLASS, "danger");
            deleteBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            deleteBtn.addActionListener(e -> {
                if (onDeleteTask != null) {
                    onDeleteTask.accept(task);
                }
            });
            bar.add(deleteBtn, BorderLayout.WEST);
        }

        JButton toggleCompleteBtn = new JButton(task.completed() ? "Mark Incomplete" : "Mark Complete");
        toggleCompleteBtn.putClientProperty(FlatClientProperties.STYLE_CLASS, "primary");
        toggleCompleteBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        toggleCompleteBtn.addActionListener(e -> {
            if (currentTask == null) {
                return;
            }
            if (onToggleComplete != null) {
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