package csc207.g2.framework.dashboard;

import com.formdev.flatlaf.FlatClientProperties;
import csc207.g2.framework.components.UiBadge;
import csc207.g2.framework.tasks.TaskListPanel.TaskRowData;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.function.Supplier;

/** Landing page: overdue count and the next few outstanding deadlines. */
public class HomePanel extends JPanel {

    private static final DateTimeFormatter DUE = DateTimeFormatter.ofPattern("MMM d, h:mm a");

    private final Supplier<List<TaskRowData>> tasks;
    private final JLabel overdueLabel = new JLabel();
    private final JPanel deadlines = new JPanel();

    public HomePanel(Supplier<List<TaskRowData>> tasks, Runnable onAddTask) {
        super(new BorderLayout());
        this.tasks = tasks;
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JLabel title = new JLabel("Home");
        title.putClientProperty(FlatClientProperties.STYLE_CLASS, "h1");

        JButton addButton = new JButton("Add Task");
        addButton.putClientProperty(FlatClientProperties.STYLE_CLASS, "primary");
        addButton.addActionListener(e -> onAddTask.run());

        JPanel top = new JPanel(new BorderLayout());
        top.add(title, BorderLayout.WEST);
        top.add(addButton, BorderLayout.EAST);

        JLabel header = new JLabel("Next deadlines");
        header.putClientProperty(FlatClientProperties.STYLE_CLASS, "h3");
        deadlines.setLayout(new BoxLayout(deadlines, BoxLayout.Y_AXIS));

        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBorder(BorderFactory.createEmptyBorder(16, 0, 0, 0));
        body.add(overdueLabel);
        body.add(Box.createVerticalStrut(16));
        body.add(header);
        body.add(Box.createVerticalStrut(8));
        body.add(deadlines);

        JPanel north = new JPanel(new BorderLayout());
        north.add(top, BorderLayout.NORTH);
        north.add(body, BorderLayout.CENTER);
        add(north, BorderLayout.NORTH);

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
        List<TaskRowData> open = tasks.get().stream()
                .filter(t -> !t.completed() && !t.submitted())
                .toList();

        long overdue = open.stream()
                .filter(t -> t.dueAt() != null && t.dueAt().isBefore(now))
                .count();
        overdueLabel.setText(overdue + " overdue");

        List<TaskRowData> next = open.stream()
                .filter(t -> t.dueAt() != null && !t.dueAt().isBefore(now))
                .sorted(Comparator.comparing(TaskRowData::dueAt))
                .limit(5)
                .toList();

        deadlines.removeAll();
        if (next.isEmpty()) {
            deadlines.add(new JLabel("Nothing due soon."));
        }
        for (TaskRowData t : next) {
            deadlines.add(new JLabel("<html>" + UiBadge.escapeHtml(t.title())
                    + " &middot; " + t.dueAt().format(DUE) + "</html>"));
        }
        revalidate();
        repaint();
    }
}