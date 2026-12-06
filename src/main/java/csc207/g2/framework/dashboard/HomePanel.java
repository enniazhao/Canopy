package csc207.g2.framework.dashboard;

import com.formdev.flatlaf.FlatClientProperties;
import csc207.g2.adapters.settings.OverdueCutoffOption;
import csc207.g2.framework.components.UiBadge;
import csc207.g2.adapters.tasks.TaskRowData;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.UIManager;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import java.util.Map;
import java.util.TreeMap;
import csc207.g2.adapters.dashboard.CourseGroup;
import java.util.function.Function;

/** Landing page: summary cards and the next few outstanding deadlines (click one to open it). */
public class HomePanel extends JPanel {

    private static final String MUTED = "foreground: $Label.disabledForeground";
    private static final String ERROR = "foreground: $Component.error.focusedBorderColor";
    private static final DateTimeFormatter DUE = DateTimeFormatter.ofPattern("MMM d, h:mm a");

    private final Supplier<List<TaskRowData>> tasks;
    private final Supplier<OverdueCutoffOption> overdueCutoff;
    private final Consumer<TaskRowData> onOpenTask;
    private Supplier<List<String>> courseCodes = List::of;
    private Function<String, CourseGroup> groupOf = code -> CourseGroup.ACTIVE;
    private final JLabel overdueValue = new JLabel("0");
    private final JLabel weekValue = new JLabel("0");
    private final JLabel todoValue = new JLabel("0");
    private final JPanel deadlines = new JPanel(new GridLayout(0, 1, 0, 8));
    private static final DateTimeFormatter SYNCED = DateTimeFormatter.ofPattern("MMM d, yyyy h:mm a");

    private final JLabel lastSyncedLabel = new JLabel("Last synced: never");
    private final JPanel courses = new JPanel(new GridLayout(0, 2, 12, 12));
    private Consumer<String> onOpenCourse;
    private LocalDateTime lastSynced;

    public HomePanel(Supplier<List<TaskRowData>> tasks,
                     Supplier<OverdueCutoffOption> overdueCutoff,
                     Runnable onAddTask,
                     Consumer<TaskRowData> onOpenTask) {
        super(new BorderLayout(0, 16));
        this.tasks = tasks;
        this.overdueCutoff = overdueCutoff;
        this.onOpenTask = onOpenTask;
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JLabel title = new JLabel("Home");
        title.putClientProperty(FlatClientProperties.STYLE_CLASS, "h1");
        JButton addButton = new JButton("Add Task");
        addButton.putClientProperty(FlatClientProperties.STYLE_CLASS, "primary");
        addButton.addActionListener(e -> onAddTask.run());
        JPanel top = new JPanel(new BorderLayout());
        top.add(title, BorderLayout.WEST);
        top.add(addButton, BorderLayout.EAST);
        lastSyncedLabel.putClientProperty(FlatClientProperties.STYLE_CLASS, "small");
        lastSyncedLabel.putClientProperty(FlatClientProperties.STYLE, MUTED);
        top.add(lastSyncedLabel, BorderLayout.SOUTH);

        overdueValue.putClientProperty(FlatClientProperties.STYLE, ERROR);
        JPanel stats = new JPanel(new GridLayout(1, 3, 12, 0));
        stats.add(statCard("Overdue", overdueValue));
        stats.add(statCard("Due this week", weekValue));
        stats.add(statCard("To do", todoValue));

        JLabel header = new JLabel("Next deadlines");
        header.putClientProperty(FlatClientProperties.STYLE_CLASS, "h3");
        JPanel listHolder = new JPanel(new BorderLayout());
        listHolder.add(deadlines, BorderLayout.NORTH);
        JPanel section = new JPanel(new BorderLayout(0, 8));
        section.add(header, BorderLayout.NORTH);
        section.add(listHolder, BorderLayout.CENTER);

        JLabel coursesHeader = new JLabel("Course progress");
        coursesHeader.putClientProperty(FlatClientProperties.STYLE_CLASS, "h3");
        JPanel coursesHolder = new JPanel(new BorderLayout());
        coursesHolder.add(courses, BorderLayout.NORTH);
        JPanel coursesSection = new JPanel(new BorderLayout(0, 8));
        coursesSection.add(coursesHeader, BorderLayout.NORTH);
        coursesSection.add(coursesHolder, BorderLayout.CENTER);

        JPanel lower = new JPanel(new BorderLayout(0, 16));
        lower.add(section, BorderLayout.NORTH);
        lower.add(coursesSection, BorderLayout.CENTER);

        JPanel content = new JPanel(new BorderLayout(0, 16));
        content.add(stats, BorderLayout.NORTH);
        content.add(lower, BorderLayout.CENTER);

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        add(top, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                refresh();
            }
        });
        refresh();
    }

    public void refresh() {
        LocalDateTime now = LocalDateTime.now();
        OverdueCutoffOption cutoff = overdueCutoff != null && overdueCutoff.get() != null
                ? overdueCutoff.get()
                : OverdueCutoffOption.DEFAULT;
        List<TaskRowData> open = tasks.get().stream()
                .filter(t -> !t.isDone())
                .filter(t -> t.reopened() || t.dueAt() == null || !t.dueAt().isBefore(now)
                        || !cutoff.isHidden(t.dueAt(), now))
                .toList();

        overdueValue.setText(String.valueOf(open.stream()
                .filter(t -> t.dueAt() != null && t.dueAt().isBefore(now)).count()));
        weekValue.setText(String.valueOf(open.stream()
                .filter(t -> t.dueAt() != null && !t.dueAt().isBefore(now)
                        && t.dueAt().isBefore(now.plusDays(7))).count()));
        todoValue.setText(String.valueOf(open.size()));

        List<TaskRowData> next = open.stream()
                .filter(t -> t.dueAt() != null)
                .sorted(Comparator.comparing(TaskRowData::dueAt))
                .limit(5)
                .toList();

        deadlines.removeAll();
        if (next.isEmpty()) {
            JLabel empty = new JLabel("Nothing due soon.");
            empty.putClientProperty(FlatClientProperties.STYLE, MUTED);
            deadlines.add(empty);
        }
        for (TaskRowData t : next) {
            deadlines.add(deadlineRow(t));
        }
        refreshCourses();
        revalidate();
        repaint();
    }

    public void setOnOpenCourse(Consumer<String> handler) {
        this.onOpenCourse = handler;
    }

    public void setCourseCodes(Supplier<List<String>> courseCodes) {
        this.courseCodes = courseCodes;
    }

    /** Where each course sits: only Active courses get a progress card on Home. */
    public void setGroupLookup(Function<String, CourseGroup> groupOf) {
        this.groupOf = groupOf;
        refresh();
    }

    public void setLastSynced(LocalDateTime time) {
        this.lastSynced = time;
        lastSyncedLabel.setText("Last synced: " + (time == null ? "never" : time.format(SYNCED)));
    }

    public void setSyncing(boolean syncing) {
        if (syncing) {
            lastSyncedLabel.setText("Syncing...");
        } else {
            setLastSynced(lastSynced);
        }
    }

    private void refreshCourses() {
        // course code -> {done, total}; includes every task, so progress ignores the overdue cutoff
        Map<String, int[]> progress = new TreeMap<>();
        courseCodes.get().forEach(code -> progress.putIfAbsent(code, new int[2]));
        for (TaskRowData t : tasks.get()) {
            if (t.courseCode() == null || t.courseCode().isBlank()) {
                continue;
            }
            int[] p = progress.computeIfAbsent(t.courseCode(), k -> new int[2]);
            p[1]++;
            if (t.isDone()) {
                p[0]++;
            }
        }

        // Archived and Miscellaneous courses don't get a progress card on Home.
        progress.keySet().removeIf(code -> groupOf.apply(code) != CourseGroup.ACTIVE);

        courses.removeAll();
        if (progress.isEmpty()) {
            JLabel empty = new JLabel("No courses yet. Sync to load them.");
            empty.putClientProperty(FlatClientProperties.STYLE, MUTED);
            courses.add(empty);
        }
        progress.forEach((code, p) -> courses.add(courseCard(code, p[0], p[1])));
    }

    private Card courseCard(String code, int done, int total) {
        JLabel name = new JLabel(code);
        name.putClientProperty(FlatClientProperties.STYLE, "font: $semibold.font");
        JLabel count = new JLabel(done + " of " + total + " done");
        count.putClientProperty(FlatClientProperties.STYLE_CLASS, "small");
        count.putClientProperty(FlatClientProperties.STYLE, MUTED);
        JProgressBar bar = new JProgressBar(0, Math.max(total, 1));
        bar.setValue(done);

        JPanel text = new JPanel(new GridLayout(3, 1, 0, 4));
        text.setOpaque(false);
        text.add(name);
        text.add(count);
        text.add(bar);

        Card card = new Card(new BorderLayout());
        card.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        card.add(text, BorderLayout.CENTER);
        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (onOpenCourse != null) {
                    onOpenCourse.accept(code);
                }
            }
        });
        return card;
    }

    private Card statCard(String caption, JLabel value) {
        value.putClientProperty(FlatClientProperties.STYLE_CLASS, "h1");
        JLabel label = new JLabel(caption);
        label.putClientProperty(FlatClientProperties.STYLE_CLASS, "small");
        label.putClientProperty(FlatClientProperties.STYLE, MUTED);
        Card card = new Card(new BorderLayout(0, 4));
        card.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        card.add(value, BorderLayout.CENTER);
        card.add(label, BorderLayout.SOUTH);
        return card;
    }

    private Card deadlineRow(TaskRowData t) {
        JLabel title = new JLabel(t.title());
        title.putClientProperty(FlatClientProperties.STYLE, "font: $semibold.font");

        boolean late = t.dueAt().isBefore(LocalDateTime.now());
        JLabel due = new JLabel((late ? "Overdue • " : "Due ") + t.dueAt().format(DUE));
        due.putClientProperty(FlatClientProperties.STYLE_CLASS, "small");
        due.putClientProperty(FlatClientProperties.STYLE, MUTED);
        JPanel meta = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        meta.setOpaque(false);
        addOriginBadges(meta, t);
        meta.add(due);

        JPanel text = new JPanel(new GridLayout(2, 1, 0, 4));
        text.setOpaque(false);
        text.add(title);
        text.add(meta);

        JLabel arrow = new JLabel("›");
        arrow.putClientProperty(FlatClientProperties.STYLE, MUTED);

        Card row = new Card(new BorderLayout(10, 0));
        row.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        row.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        row.add(text, BorderLayout.CENTER);
        row.add(arrow, BorderLayout.EAST);
        row.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                onOpenTask.accept(t);
            }
        });
        return row;
    }

    private static void addOriginBadges(JPanel meta, TaskRowData task) {
        boolean hasCourse = task.courseCode() != null && !task.courseCode().isBlank();
        if (task.canvasAssignment()) {
            meta.add(UiBadge.pill(hasCourse ? task.courseCode() : "Canvas", null, 2, 7, "mini"));
            return;
        }
        if (hasCourse) {
            meta.add(UiBadge.pill(task.courseCode(), null, 2, 7, "mini"));
        }
        meta.add(UiBadge.pill(task.hasParentTask() ? "Subtask" : "Personal", "Component.accentColor", 2, 7, "mini"));
    }

    /** Rounded card, painted like the task list rows. */
    private static class Card extends JPanel {
        Card(LayoutManager layout) {
            super(layout);
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color bg = UIManager.getColor("TextField.background");
            if (bg == null) {
                bg = getBackground();
            }
            g2.setColor(bg);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            Color border = UIManager.getColor("Component.borderColor");
            if (border == null) {
                border = Color.GRAY;
            }
            g2.setColor(border);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            g2.dispose();
            super.paintComponent(g);
        }
    }
}