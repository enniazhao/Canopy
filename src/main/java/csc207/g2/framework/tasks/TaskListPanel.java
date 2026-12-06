package csc207.g2.framework.tasks;

import com.formdev.flatlaf.FlatClientProperties;
import csc207.g2.adapters.dashboard.DashboardViewModel;
import csc207.g2.adapters.dashboard.TaskFilter;
import csc207.g2.adapters.search.SearchTasksController;
import csc207.g2.adapters.search.SortOption;
import csc207.g2.adapters.search.TaskListState;
import csc207.g2.adapters.search.TaskListViewModel;
import csc207.g2.adapters.settings.OverdueCutoffOption;
import csc207.g2.adapters.tasks.TaskRowData;
import csc207.g2.framework.components.PreferredHeight;
import csc207.g2.framework.components.ScrollableStackPanel;
import csc207.g2.framework.components.UiBadge;
import csc207.g2.framework.dashboard.SidebarPanel;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JTextField;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;
import csc207.g2.adapters.dashboard.CourseGroup;

/**
 * Center-left task list view with live search, sorting, completion checkboxes,
 * due-date urgency indicators, and row selection.
 */
public class TaskListPanel extends JPanel implements PropertyChangeListener {
    private static final String MUTED = "foreground: $Label.disabledForeground";
    private static final DateTimeFormatter DUE_FORMAT = DateTimeFormatter.ofPattern("MMM d, h:mm a");

    private final Consumer<TaskRowData> onSelectTask;
    private final BiConsumer<TaskRowData, Boolean> onToggleComplete;
    private final Runnable onAddTask;

    private final JTextField searchField = new JTextField();
    private final JComboBox<SortOption> sortBox = new JComboBox<>(SortOption.values());
    private final ScrollableStackPanel listContainer = new ScrollableStackPanel(12, 16, 16, 12);

    private String selectedTaskId;
    private final JPanel courseRow = new JPanel(new BorderLayout());
    private final JLabel courseLabel = new JLabel();
    private String courseContext;
    private java.util.function.Predicate<String> hiddenCourse = code -> false;
    private BiConsumer<String, CourseGroup> onMoveCourse;
    private Consumer<String> onOpenSummary;
    private final JButton summaryButton = new JButton("Course summary");
    private final JButton moveButton = new JButton("Move to...");
    private boolean summaryAvailable = true;
    private TaskFilter filter = TaskFilter.of(TaskFilter.Kind.TODO);
    private final DashboardViewModel viewModel;
    private final TaskListViewModel listViewModel;
    private final SearchTasksController searchController;

    public TaskListPanel(DashboardViewModel viewModel,
                         TaskListViewModel listViewModel,
                         SearchTasksController searchController,
                         Consumer<TaskRowData> onSelectTask,
                         BiConsumer<TaskRowData, Boolean> onToggleComplete,
                         Runnable onAddTask) {
        super(new BorderLayout());
        this.viewModel = viewModel;
        this.listViewModel = listViewModel;
        this.searchController = searchController;
        this.onSelectTask = onSelectTask;
        this.onToggleComplete = onToggleComplete;
        this.onAddTask = onAddTask;

        add(buildToolbar(), BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(listContainer);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        add(scroll, BorderLayout.CENTER);

        viewModel.addPropertyChangeListener(this);
        listViewModel.addPropertyChangeListener(event -> {
            if (SwingUtilities.isEventDispatchThread()) {
                render(listViewModel.getState());
            } else {
                SwingUtilities.invokeLater(() -> render(listViewModel.getState()));
            }
        });
        search();
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        // Use cases report from background threads; Swing may only be updated on the event dispatch thread.
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(() -> propertyChange(evt));
            return;
        }
        // Errors are shown by DashboardView, so only state changes matter here.
        if (DashboardViewModel.STATE_CHANGED.equals(evt.getPropertyName())) {
            search();
        }
    }

    /** Asks for the tasks matching the search box, in the chosen order. The list redraws with the answer. */
    private void search() {
        searchController.execute(searchField.getText(), (SortOption) sortBox.getSelectedItem(), filter);
    }

    /** Shows the tasks belonging to the chosen sidebar filter. */
    public void setViewFilter(TaskFilter filter) {
        this.filter = filter;
        search();
    }

    public void selectTask(String id) {
        selectedTaskId = id;
        search();
    }

    public void setCourseMover(BiConsumer<String, CourseGroup> mover) {
        this.onMoveCourse = mover;
    }

    /** Called with the course code when the "Course summary" button is pressed. */
    public void setSummaryOpener(Consumer<String> opener) {
        this.onOpenSummary = opener;
    }

    /** The button only shows for courses that have a card on the Course Summary page (not Archived or Personal). */
    public void setSummaryAvailable(boolean available) {
        this.summaryAvailable = available;
        summaryButton.setVisible(available && courseContext != null
                && !SidebarPanel.PERSONAL.equals(courseContext));
    }

    /** Courses whose tasks are hidden everywhere except when that course itself is selected. */
    public void setHiddenCourse(java.util.function.Predicate<String> hiddenCourse) {
        this.hiddenCourse = hiddenCourse;
        setSummaryAvailable(courseContext == null || !hiddenCourse.test(courseContext));
        search();
    }

    /** Shows the course row for a selected course; null hides it. */
    public void setCourseContext(String code) {
        this.courseContext = code;
        courseLabel.setText(code);
        courseLabel.setToolTipText(code);
        courseRow.setVisible(code != null);
        // Personal tasks are not a course, so they can't be moved between course sections.
        moveButton.setVisible(!SidebarPanel.PERSONAL.equals(code));
        summaryButton.setVisible(summaryAvailable && code != null
                && !SidebarPanel.PERSONAL.equals(code));
        revalidate();
        repaint();
    }

    private JPanel buildCourseRow() {
        courseLabel.putClientProperty(FlatClientProperties.STYLE, "font: $semibold.font");

        JPopupMenu menu = new JPopupMenu();
        for (CourseGroup group : CourseGroup.values()) {
            JMenuItem item = new JMenuItem(group.toString());
            item.addActionListener(e -> {
                if (onMoveCourse != null && courseContext != null) {
                    onMoveCourse.accept(courseContext, group);
                }
            });
            menu.add(item);
        }
        moveButton.addActionListener(e -> menu.show(moveButton, 0, moveButton.getHeight()));

        summaryButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        summaryButton.addActionListener(e -> {
            if (onOpenSummary != null && courseContext != null) {
                onOpenSummary.accept(courseContext);
            }
        });

        // Both buttons sit together on the right. The name gets the space that's left and is trimmed with "…".
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        buttons.setOpaque(false);
        buttons.add(summaryButton);
        buttons.add(moveButton);

        courseLabel.setMinimumSize(new java.awt.Dimension(0, 0));
        courseRow.setBorder(BorderFactory.createEmptyBorder(0, 16, 12, 12));
        courseRow.add(courseLabel, BorderLayout.CENTER);
        courseRow.add(buttons, BorderLayout.EAST);
        courseRow.setVisible(false);
        return courseRow;
    }

    private JPanel buildToolbar() {
        searchField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Search assignments...");
        searchField.putClientProperty(FlatClientProperties.TEXT_FIELD_SHOW_CLEAR_BUTTON, true);
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                search();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                search();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                search();
            }
        });

        sortBox.setToolTipText("Sort tasks by");
        sortBox.addActionListener(e -> search());

        JButton addButton = new JButton("Add Task");
        addButton.putClientProperty(FlatClientProperties.STYLE_CLASS, "primary");
        addButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addButton.addActionListener(e -> onAddTask.run());

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        controls.setOpaque(false);
        controls.add(sortBox);
        controls.add(addButton);

        JPanel bar = new JPanel(new BorderLayout(8, 0));
        bar.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 12));
        bar.add(searchField, BorderLayout.CENTER);
        bar.add(controls, BorderLayout.EAST);

        JPanel rows = new JPanel(new BorderLayout());
        rows.add(bar, BorderLayout.NORTH);
        rows.add(buildCourseRow(), BorderLayout.CENTER);

        JPanel header = new JPanel(new BorderLayout());
        header.add(rows, BorderLayout.CENTER);
        header.add(new JSeparator(), BorderLayout.SOUTH);
        return header;
    }

    private void render(TaskListState state) {
        listContainer.removeAll();

        java.util.List<TaskRowData> rows = state.rows().stream()
                .filter(t -> t.courseCode() == null
                        || !hiddenCourse.test(t.courseCode())
                        || (filter.kind() == TaskFilter.Kind.COURSE && t.courseCode().equals(filter.courseCode())))
                .toList();

        if (rows.isEmpty()) {
            listContainer.add(buildEmptyState(state.query()));
        } else {
            for (int i = 0; i < rows.size(); i++) {
                if (i > 0) {
                    listContainer.add(Box.createVerticalStrut(6));
                }
                listContainer.add(buildTaskRow(rows.get(i)));
            }
        }

        listContainer.revalidate();
        listContainer.repaint();
    }

    private JPanel buildEmptyState(String query) {
        JPanel empty = new JPanel(new BorderLayout());
        empty.setOpaque(false);
        empty.setBorder(BorderFactory.createEmptyBorder(48, 20, 48, 20));

        String msg = !query.isEmpty()
                ? "No assignments match \"" + query + "\"."
                : "No tasks in this view. Click \"Add Task\" to create one.";
        JLabel label = new JLabel(msg, SwingConstants.CENTER);
        label.putClientProperty(FlatClientProperties.STYLE, MUTED);
        empty.add(label, BorderLayout.CENTER);
        return empty;
    }

    private JPanel buildTaskRow(TaskRowData task) {
        boolean isSelected = Objects.equals(task.id(), selectedTaskId);

        JPanel row = new JPanel(new BorderLayout(10, 0)) {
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

                Color border = isSelected
                        ? UIManager.getColor("Component.accentColor")
                        : UIManager.getColor("Component.borderColor");
                if (border == null) {
                    border = Color.GRAY;
                }
                g2.setColor(border);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);

                g2.dispose();
                super.paintComponent(g);
            }
        };
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        row.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        row.add(buildCheckbox(task), BorderLayout.WEST);
        row.add(buildRowBody(task), BorderLayout.CENTER);
        row.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                selectedTaskId = task.id();
                if (onSelectTask != null) {
                    onSelectTask.accept(task);
                }
                search();
            }
        });

        PreferredHeight.cap(row);
        return row;
    }

    private JCheckBox buildCheckbox(TaskRowData task) {
        JCheckBox checkbox = new JCheckBox();
        checkbox.setSelected(task.completed());
        checkbox.setOpaque(false);
        checkbox.setFocusable(false);
        checkbox.setVerticalAlignment(SwingConstants.TOP);
        checkbox.addActionListener(e -> {
            if (onToggleComplete != null) {
                // The row redraws from the view model once the change is saved.
                onToggleComplete.accept(task, checkbox.isSelected());
            }
        });
        return checkbox;
    }

    private JPanel buildRowBody(TaskRowData task) {
        JLabel titleLabel = new JLabel();
        if (task.completed()) {
            titleLabel.setText("<html><s>" + UiBadge.escapeHtml(task.title()) + "</s></html>");
        } else {
            // Show the title exactly as typed, even if it looks like HTML.
            titleLabel.putClientProperty("html.disable", Boolean.TRUE);
            titleLabel.setText(task.title());
        }
        titleLabel.putClientProperty(FlatClientProperties.STYLE,
                task.completed() ? MUTED : "font: $semibold.font");

        JPanel metaRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        metaRow.setOpaque(false);
        metaRow.setBorder(BorderFactory.createEmptyBorder(0, -6, 0, 0));

        addOriginBadges(metaRow, task);

        if (task.dueAt() != null) {
            metaRow.add(buildDueLabel(task.dueAt(), task.isDone(),
                    task.reopened() ? null : viewModel.getOverdueCutoff()));
        }
        if (task.submitted()) {
            metaRow.add(UiBadge.pill("Submitted", "Component.success.focusedBorderColor", 2, 7, "mini"));
        } else if (task.graded()) {
            metaRow.add(UiBadge.pill("Graded", "Component.success.focusedBorderColor", 2, 7, "mini"));
        }
        if (task.weightPercent() > 0) {
            metaRow.add(UiBadge.pill(UiBadge.formatNumber(task.weightPercent()) + "%", null, 2, 7, "mini"));
        }

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        metaRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(titleLabel);
        if (task.hasParentTask()) {
            JLabel parentLabel = new JLabel();
            parentLabel.putClientProperty("html.disable", Boolean.TRUE);
            String caption = "↳ Subtask of " + task.parentTaskTitle();
            parentLabel.setText(caption);
            parentLabel.setToolTipText(caption);
            parentLabel.putClientProperty(FlatClientProperties.STYLE_CLASS, "small");
            parentLabel.putClientProperty(FlatClientProperties.STYLE, MUTED);
            parentLabel.setMinimumSize(new java.awt.Dimension(0, 0));
            parentLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            content.add(Box.createVerticalStrut(2));
            content.add(parentLabel);
        }
        content.add(Box.createVerticalStrut(5));
        content.add(metaRow);
        return content;
    }

    private static void addOriginBadges(JPanel metaRow, TaskRowData task) {
        boolean hasCourse = task.courseCode() != null && !task.courseCode().isBlank();
        if (task.canvasAssignment()) {
            metaRow.add(UiBadge.pill(hasCourse ? task.courseCode() : "Canvas", null, 2, 7, "mini"));
            return;
        }
        if (hasCourse) {
            metaRow.add(UiBadge.pill(task.courseCode(), null, 2, 7, "mini"));
        }
        String personalLabel = task.hasParentTask() ? "Subtask" : "Personal";
        metaRow.add(UiBadge.pill(personalLabel, "Component.accentColor", 2, 7, "mini"));
    }

    private static JLabel buildDueLabel(LocalDateTime dueAt, boolean done, OverdueCutoffOption overdueCutoff) {
        LocalDateTime now = LocalDateTime.now();
        JLabel dueLabel = new JLabel("Due " + dueAt.format(DUE_FORMAT));
        dueLabel.putClientProperty(FlatClientProperties.STYLE_CLASS, "small");

        if (done) {
            dueLabel.putClientProperty(FlatClientProperties.STYLE, MUTED);
            return dueLabel;
        }
        if (dueAt.isBefore(now)) {
            if (overdueCutoff != null && overdueCutoff.isHidden(dueAt, now)) {
                dueLabel.putClientProperty(FlatClientProperties.STYLE, MUTED);
            } else {
                dueLabel.setText("Overdue • " + dueAt.format(DUE_FORMAT));
                dueLabel.putClientProperty(FlatClientProperties.STYLE,
                        "font: $semibold.font; foreground: $Component.error.focusedBorderColor");
            }
        } else if (!dueAt.isAfter(now.plusHours(24))) {
            dueLabel.putClientProperty(FlatClientProperties.STYLE,
                    "font: $semibold.font; foreground: $Component.warning.focusedBorderColor");
        } else {
            dueLabel.putClientProperty(FlatClientProperties.STYLE, MUTED);
        }
        return dueLabel;
    }

}
