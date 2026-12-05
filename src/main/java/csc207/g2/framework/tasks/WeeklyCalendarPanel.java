package csc207.g2.framework.tasks;

import com.formdev.flatlaf.FlatClientProperties;
import csc207.g2.adapters.tasks.TaskRowData;
import csc207.g2.framework.components.Card;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JToggleButton;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/** Monday-to-Sunday view of pending Canvas assignments and personal tasks. */
public class WeeklyCalendarPanel extends JPanel {
    private static final int DAYS_PER_WEEK = 7;
    private static final int DAY_WIDTH = 96;
    private static final DateTimeFormatter DAY_FORMAT = DateTimeFormatter.ofPattern("EEE, MMM d");
    private static final DateTimeFormatter WEEK_FORMAT = DateTimeFormatter.ofPattern("MMM d, uuuu");
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("h:mm a");

    private final Clock clock;
    private final Supplier<List<TaskRowData>> taskRows;
    private final Consumer<TaskRowData> onSelectTask;
    private final JLabel weekRange = new JLabel();
    private final JLabel progressText = new JLabel();
    private final JProgressBar progressBar = new JProgressBar();
    private final JPanel progressPanel = buildProgressPanel();
    private final JPanel days = new JPanel(new GridLayout(1, DAYS_PER_WEEK, 6, 0));
    private final Map<String, JToggleButton> chips = new HashMap<>();

    private LocalDate weekStart;
    private String selectedTaskId;
    private ButtonGroup chipGroup = new ButtonGroup();

    public WeeklyCalendarPanel(Clock clock, Supplier<List<TaskRowData>> taskRows, Consumer<TaskRowData> onSelectTask) {
        super(new BorderLayout(0, 10));
        this.clock = clock;
        this.taskRows = taskRows;
        this.onSelectTask = onSelectTask;
        this.weekStart = mondayOf(LocalDate.now(clock));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel navigation = new JPanel(new FlowLayout(FlowLayout.LEADING, 6, 0));
        navigation.add(navigationButton("‹ Previous", () -> showWeek(weekStart.minusWeeks(1))));
        navigation.add(navigationButton("Today", () -> showWeek(LocalDate.now(clock))));
        navigation.add(navigationButton("Next ›", () -> showWeek(weekStart.plusWeeks(1))));

        weekRange.putClientProperty(FlatClientProperties.STYLE, "font: $semibold.font");
        JPanel header = new JPanel(new BorderLayout(0, 8));
        header.add(weekRange, BorderLayout.NORTH);
        header.add(navigation, BorderLayout.CENTER);
        add(header, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(days);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.getHorizontalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);
        refresh();
    }

    /** Refreshes the currently displayed week with the latest dashboard tasks. */
    public void refresh() {
        LocalDate today = LocalDate.now(clock);
        List<TaskRowData> tasks = taskRows.get();
        updateProgress(tasks, mondayOf(today));

        LocalDate nextWeek = weekStart.plusWeeks(1);
        final Map<LocalDate, List<TaskRowData>> tasksByDay = tasks.stream()
                .filter(task -> !task.isDone() && isDueInWeek(task, weekStart, nextWeek))
                .sorted(Comparator.comparing(TaskRowData::dueAt))
                .collect(Collectors.groupingBy(task -> task.dueAt().toLocalDate()));

        weekRange.setText(weekStart.format(WEEK_FORMAT) + " – " + nextWeek.minusDays(1).format(WEEK_FORMAT));
        days.removeAll();
        chips.clear();
        chipGroup = new ButtonGroup();
        for (int offset = 0; offset < DAYS_PER_WEEK; offset++) {
            LocalDate date = weekStart.plusDays(offset);
            days.add(buildDay(date, date.equals(today), tasksByDay.getOrDefault(date, List.of())));
        }
        selectTask(selectedTaskId);
        days.revalidate();
        days.repaint();
    }

    /** The dashboard places this card above the shared detail pane. */
    public JComponent progressComponent() {
        return progressPanel;
    }

    private JPanel buildProgressPanel() {
        JLabel heading = new JLabel("This week's progress");
        heading.putClientProperty(FlatClientProperties.STYLE, "font: $semibold.font");
        progressText.putClientProperty(FlatClientProperties.STYLE, "foreground: $Label.disabledForeground");
        progressBar.getAccessibleContext().setAccessibleName(heading.getText());

        JPanel summary = new JPanel(new BorderLayout(0, 4));
        summary.setOpaque(false);
        summary.add(heading, BorderLayout.NORTH);
        summary.add(progressText, BorderLayout.SOUTH);

        Card card = new Card(new BorderLayout(0, 8), new Insets(10, 12, 10, 12));
        card.add(summary, BorderLayout.NORTH);
        card.add(progressBar, BorderLayout.CENTER);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 0, 16));
        panel.add(card, BorderLayout.CENTER);
        return panel;
    }

    private void updateProgress(List<TaskRowData> tasks, LocalDate currentMonday) {
        LocalDate nextMonday = currentMonday.plusWeeks(1);
        List<TaskRowData> dueThisWeek = tasks.stream()
                .filter(task -> isDueInWeek(task, currentMonday, nextMonday))
                .toList();
        int total = dueThisWeek.size();
        int done = (int) dueThisWeek.stream().filter(TaskRowData::isDone).count();
        String text = total == 0 ? "No tasks due this week" : done + " of " + total + " tasks done";
        progressText.setText(text);
        progressBar.setMaximum(Math.max(1, total));
        progressBar.setValue(done);
        progressBar.setVisible(total > 0);
    }

    private static boolean isDueInWeek(TaskRowData task, LocalDate monday, LocalDate nextMonday) {
        if (task.dueAt() == null) {
            return false;
        }
        LocalDate dueDate = task.dueAt().toLocalDate();
        return !dueDate.isBefore(monday) && dueDate.isBefore(nextMonday);
    }

    /** Keeps the selection in sync with the task detail pane. */
    public void selectTask(String id) {
        selectedTaskId = id;
        JToggleButton chip = chips.get(id);
        if (chip == null) {
            chipGroup.clearSelection();
        } else {
            chip.setSelected(true);
        }
    }

    private JPanel buildDay(LocalDate date, boolean today, List<TaskRowData> tasks) {
        JPanel column = new JPanel();
        column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS));
        column.putClientProperty(FlatClientProperties.STYLE, today
                ? "border: 8,4,8,4,$Component.accentColor,2"
                : "border: 8,4,8,4,$Component.borderColor");

        JLabel dateLabel = new JLabel(date.format(DAY_FORMAT));
        dateLabel.putClientProperty(FlatClientProperties.STYLE, "font: $semibold.font");
        dateLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        if (today) {
            dateLabel.getAccessibleContext().setAccessibleName("Today, " + dateLabel.getText());
        }
        column.add(dateLabel);
        column.add(Box.createVerticalStrut(8));

        for (TaskRowData task : tasks) {
            column.add(buildTaskChip(task));
            column.add(Box.createVerticalStrut(4));
        }
        column.setPreferredSize(new Dimension(DAY_WIDTH, column.getPreferredSize().height));
        return column;
    }

    private JToggleButton buildTaskChip(TaskRowData task) {
        JToggleButton chip = new JToggleButton();
        chip.putClientProperty("html.disable", Boolean.TRUE);
        chip.setText(task.title());
        chip.putClientProperty(FlatClientProperties.STYLE, "margin: 4,6,4,6");
        chip.setHorizontalAlignment(SwingConstants.LEADING);
        chip.setAlignmentX(Component.LEFT_ALIGNMENT);
        int height = chip.getPreferredSize().height;
        chip.setMinimumSize(new Dimension(0, height));
        chip.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));

        String course = task.courseCode() == null || task.courseCode().isBlank()
                ? (task.canvasAssignment() ? "Canvas" : "Personal")
                : task.courseCode();
        String description = task.title() + " — " + course + " · " + task.dueAt().format(TIME_FORMAT);
        chip.setToolTipText(description);
        chip.getAccessibleContext().setAccessibleName(description);
        chipGroup.add(chip);
        chips.put(task.id(), chip);
        chip.addActionListener(event -> {
            selectTask(task.id());
            onSelectTask.accept(task);
        });
        return chip;
    }

    private static JButton navigationButton(String label, Runnable action) {
        JButton button = new JButton(label);
        button.addActionListener(event -> action.run());
        return button;
    }

    private void showWeek(LocalDate date) {
        weekStart = mondayOf(date);
        refresh();
    }

    private static LocalDate mondayOf(LocalDate date) {
        return date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }
}
