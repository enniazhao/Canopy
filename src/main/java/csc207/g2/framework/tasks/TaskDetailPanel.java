package csc207.g2.framework.tasks;

import com.formdev.flatlaf.FlatClientProperties;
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
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Desktop;
import java.awt.GridLayout;
import java.net.URI;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * Right-hand detail pane displaying either a Canvas assignment or a custom task.
 */
public class TaskDetailPanel extends JPanel {

    public record TaskDetailData(String id,
                                 boolean isCanvasAssignment,
                                 String title,
                                 String courseCode,
                                 LocalDateTime dueAt,
                                 Double pointsPossible,
                                 double weightPercent,
                                 boolean submitted,
                                 boolean completed,
                                 String descriptionOrNotes,
                                 String htmlUrl) {

        public TaskDetailData withCompleted(boolean newCompleted) {
            return new TaskDetailData(id, isCanvasAssignment, title, courseCode, dueAt,
                    pointsPossible, weightPercent, submitted, newCompleted, descriptionOrNotes, htmlUrl);
        }
    }

    private static final String MUTED = "foreground: $Label.disabledForeground";
    private static final String EMPTY = "empty";
    private static final String CONTENT = "content";
    private static final DateTimeFormatter DUE_FORMAT = DateTimeFormatter.ofPattern("EEEE, MMM d, yyyy 'at' h:mm a");
    private static final DateTimeFormatter COMPACT_DUE = DateTimeFormatter.ofPattern("MMM d, yyyy • h:mm a");

    private final BiConsumer<TaskDetailData, Boolean> onToggleComplete;
    private final Consumer<TaskDetailData> onDeleteTask;

    private final CardLayout rootCards = new CardLayout();
    private final JPanel contentWrapper = new JPanel(new BorderLayout());

    private TaskDetailData currentTask;

    public TaskDetailPanel(BiConsumer<TaskDetailData, Boolean> onToggleComplete,
                           Consumer<TaskDetailData> onDeleteTask) {
        setLayout(rootCards);

        add(buildEmptyState(), EMPTY);
        add(contentWrapper, CONTENT);

        this.onToggleComplete = onToggleComplete;
        this.onDeleteTask = onDeleteTask;

        clearSelection();
    }

    public void clearSelection() {
        this.currentTask = null;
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
        badge.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.add(badge);
        header.add(Box.createVerticalStrut(8));

        JLabel titleLabel = new JLabel("<html><body style='width: 100%'>" + UiBadge.escapeHtml(task.title()) + "</body></html>");
        titleLabel.putClientProperty(FlatClientProperties.STYLE_CLASS, "h2");
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.add(titleLabel);
        header.add(Box.createVerticalStrut(12));

        header.add(task.isCanvasAssignment() ? buildAssignmentMetadata(task) : buildCustomTaskMetadata(task));
        return header;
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
        String statusStr = task.submitted() ? "Submitted" : "Not submitted";

        grid.add(metaItem("Due Date", dueStr, null));
        grid.add(metaItem("Submission", statusStr,
                task.submitted() ? "Component.success.focusedBorderColor" : MUTED));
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
            deleteBtn.putClientProperty(FlatClientProperties.STYLE,
                    "foreground: $Component.error.focusedBorderColor;"
                            + "borderColor: $Component.error.focusedBorderColor");
            deleteBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            deleteBtn.addActionListener(e -> {
                if (onDeleteTask != null) {
                    onDeleteTask.accept(task);
                }
                clearSelection();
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
            boolean nextState = !currentTask.completed();
            TaskDetailData updated = currentTask.withCompleted(nextState);
            setTask(updated);
            if (onToggleComplete != null) {
                onToggleComplete.accept(updated, nextState);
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