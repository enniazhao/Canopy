package csc207.g2.framework.tasks;

import com.formdev.flatlaf.FlatClientProperties;
import csc207.g2.adapters.dashboard.DashboardViewModel;
import csc207.g2.adapters.tasks.TaskRowData;
import csc207.g2.framework.components.ScrollableStackPanel;
import csc207.g2.framework.components.UiBadge;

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
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * Center-left task list view with live search, sorting, completion checkboxes,
 * due-date urgency indicators, and row selection.
 */
public class TaskListPanel extends JPanel implements PropertyChangeListener {
    public enum SortOption {
        DUE_DATE("Due Date"),
        WEIGHT("Weight"),
        NAME("Name");

        private final String label;

        SortOption(String label) {
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    private static final String MUTED = "foreground: $Label.disabledForeground";
    private static final DateTimeFormatter DUE_FORMAT = DateTimeFormatter.ofPattern("MMM d, h:mm a");

    private final Consumer<TaskRowData> onSelectTask;
    private final BiConsumer<TaskRowData, Boolean> onToggleComplete;
    private final Runnable onAddTask;

    private final JTextField searchField = new JTextField();
    private final JComboBox<SortOption> sortBox = new JComboBox<>(SortOption.values());
    private final ScrollableStackPanel listContainer = new ScrollableStackPanel(12, 16, 16, 12);

    private List<TaskRowData> allTasks = new ArrayList<>();
    private String selectedTaskId;
    private Predicate<TaskRowData> viewFilter;
    private DashboardViewModel viewModel;

    public TaskListPanel(DashboardViewModel viewModel,
                         Consumer<TaskRowData> onSelectTask,
                         BiConsumer<TaskRowData, Boolean> onToggleComplete,
                         Runnable onAddTask) {
        super(new BorderLayout());
        this.viewModel = viewModel;
        this.viewModel.addPropertyChangeListener(this);
        this.onSelectTask = onSelectTask;
        this.onToggleComplete = onToggleComplete;
        this.onAddTask = onAddTask;

        add(buildToolbar(), BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(listContainer);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        add(scroll, BorderLayout.CENTER);

        renderVisibleTasks();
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
            this.setTasks(viewModel.getTaskRows());
        }
    }

    public void setTasks(List<TaskRowData> tasks) {
        this.allTasks = tasks != null ? new ArrayList<>(tasks) : new ArrayList<>();
        renderVisibleTasks();
    }

    public void setViewFilter(Predicate<TaskRowData> filter) {
        this.viewFilter = filter;
        renderVisibleTasks();
    }

    public List<TaskRowData> getTasks() {
        return List.copyOf(allTasks);
    }

    public void selectTask(String id) {
        selectedTaskId = id;
        renderVisibleTasks();
    }

    private JPanel buildToolbar() {
        searchField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Search assignments...");
        searchField.putClientProperty(FlatClientProperties.TEXT_FIELD_SHOW_CLEAR_BUTTON, true);
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { renderVisibleTasks(); }

            @Override
            public void removeUpdate(DocumentEvent e) { renderVisibleTasks(); }

            @Override
            public void changedUpdate(DocumentEvent e) { renderVisibleTasks(); }
        });

        sortBox.setToolTipText("Sort tasks by");
        sortBox.addActionListener(e -> renderVisibleTasks());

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

        JPanel header = new JPanel(new BorderLayout());
        header.add(bar, BorderLayout.CENTER);
        header.add(new JSeparator(), BorderLayout.SOUTH);
        return header;
    }

    private void renderVisibleTasks() {
        listContainer.removeAll();

        String query = searchField.getText().strip().toLowerCase(Locale.ROOT);
        SortOption sort = (SortOption) sortBox.getSelectedItem();

        List<TaskRowData> filtered = allTasks.stream()
                .filter(t -> viewFilter == null || viewFilter.test(t))
                .filter(t -> matchesQuery(t, query))
                .sorted(comparatorFor(sort != null ? sort : SortOption.DUE_DATE))
                .toList();

        if (filtered.isEmpty()) {
            listContainer.add(buildEmptyState(!query.isEmpty()));
        } else {
            for (int i = 0; i < filtered.size(); i++) {
                if (i > 0) {
                    listContainer.add(Box.createVerticalStrut(6));
                }
                listContainer.add(buildTaskRow(filtered.get(i)));
            }
        }

        listContainer.revalidate();
        listContainer.repaint();
    }

    private JPanel buildEmptyState(boolean hasSearch) {
        JPanel empty = new JPanel(new BorderLayout());
        empty.setOpaque(false);
        empty.setBorder(BorderFactory.createEmptyBorder(48, 20, 48, 20));

        String msg = hasSearch
                ? "No assignments match \"" + searchField.getText().strip() + "\"."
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
                if (bg == null) bg = getBackground();
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);

                Color border = isSelected
                        ? UIManager.getColor("Component.accentColor")
                        : UIManager.getColor("Component.borderColor");
                if (border == null) border = Color.GRAY;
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
                renderVisibleTasks();
            }
        });

        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height));
        return row;
    }

    private JCheckBox buildCheckbox(TaskRowData task) {
        JCheckBox checkbox = new JCheckBox();
        checkbox.setSelected(task.completed());
        checkbox.setOpaque(false);
        checkbox.setFocusable(false);
        checkbox.setVerticalAlignment(SwingConstants.TOP);
        checkbox.addActionListener(e -> {
            boolean checked = checkbox.isSelected();
            TaskRowData updated = task.withCompleted(checked);
            for (int i = 0; i < allTasks.size(); i++) {
                if (Objects.equals(allTasks.get(i).id(), task.id())) {
                    allTasks.set(i, updated);
                    break;
                }
            }
            if (onToggleComplete != null) {
                onToggleComplete.accept(updated, checked);
            }
            renderVisibleTasks();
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

        String tagText = (task.courseCode() == null || task.courseCode().isBlank())
                ? "Personal"
                : task.courseCode();
        metaRow.add(UiBadge.pill(tagText, null, 2, 7, "mini"));

        if (task.dueAt() != null) {
            metaRow.add(buildDueLabel(task.dueAt(), task.completed()));
        }
        if (task.submitted()) {
            metaRow.add(UiBadge.pill("Submitted", "Component.success.focusedBorderColor", 2, 7, "mini"));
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
        content.add(Box.createVerticalStrut(5));
        content.add(metaRow);
        return content;
    }

    private static JLabel buildDueLabel(LocalDateTime dueAt, boolean completed) {
        LocalDateTime now = LocalDateTime.now();
        JLabel dueLabel = new JLabel("Due " + dueAt.format(DUE_FORMAT));
        dueLabel.putClientProperty(FlatClientProperties.STYLE_CLASS, "small");

        if (completed) {
            dueLabel.putClientProperty(FlatClientProperties.STYLE, MUTED);
            return dueLabel;
        }
        if (dueAt.isBefore(now)) {
            dueLabel.setText("Overdue • " + dueAt.format(DUE_FORMAT));
            dueLabel.putClientProperty(FlatClientProperties.STYLE,
                    "font: $semibold.font; foreground: $Component.error.focusedBorderColor");
        } else if (Duration.between(now, dueAt).toHours() <= 24) {
            dueLabel.putClientProperty(FlatClientProperties.STYLE,
                    "font: $semibold.font; foreground: $Component.warning.focusedBorderColor");
        } else {
            dueLabel.putClientProperty(FlatClientProperties.STYLE, MUTED);
        }
        return dueLabel;
    }

    private static boolean matchesQuery(TaskRowData task, String query) {
        if (query.isEmpty()) return true;
        String title = task.title() != null ? task.title().toLowerCase(Locale.ROOT) : "";
        String course = task.courseCode() != null ? task.courseCode().toLowerCase(Locale.ROOT) : "personal";
        return title.contains(query) || course.contains(query);
    }

    private static Comparator<TaskRowData> comparatorFor(SortOption option) {
        return switch (option) {
            case DUE_DATE -> Comparator.comparing(
                    TaskRowData::dueAt,
                    Comparator.nullsLast(Comparator.naturalOrder()));
            case WEIGHT -> Comparator.comparingDouble(TaskRowData::weightPercent).reversed()
                    .thenComparing(TaskRowData::title, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER));
            case NAME -> Comparator.comparing(
                    TaskRowData::title,
                    Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER));
        };
    }
}