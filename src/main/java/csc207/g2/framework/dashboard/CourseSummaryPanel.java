package csc207.g2.framework.dashboard;

import com.formdev.flatlaf.FlatClientProperties;
import csc207.g2.adapters.coursesummary.CourseCardData;
import csc207.g2.adapters.coursesummary.GroupRow;
import csc207.g2.adapters.dashboard.DashboardViewModel;
import csc207.g2.framework.components.Card;
import csc207.g2.framework.components.PreferredHeight;
import csc207.g2.framework.components.ScrollableStackPanel;
import csc207.g2.framework.components.UiBadge;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;
import java.util.function.Consumer;
import csc207.g2.adapters.dashboard.CourseGroup;
import java.util.function.Function;

/**
 * Displays per-course completion progress and assignment group weight breakdowns.
 */
public class CourseSummaryPanel extends JPanel {

    private static final String MUTED = "foreground: $Label.disabledForeground";

    private final Consumer<String> onViewCourseTasks;
    private final ScrollableStackPanel cardsContainer = new ScrollableStackPanel(4, 24, 24, 24);
    private Function<String, CourseGroup> groupOf = code -> CourseGroup.ACTIVE;
    private List<CourseCardData> latestCards = List.of();
    private final java.util.Map<String, JPanel> cardsByCode = new java.util.HashMap<>();
    private JScrollPane scrollPane;

    public CourseSummaryPanel(DashboardViewModel viewModel, Consumer<String> onViewCourseTasks) {
        super(new BorderLayout());
        viewModel.addPropertyChangeListener(event -> {
            if (DashboardViewModel.SUMMARY_CHANGED.equals(event.getPropertyName())) {
                if (SwingUtilities.isEventDispatchThread()) {
                    setCourses(viewModel.getCourseCards());
                } else {
                    SwingUtilities.invokeLater(() -> setCourses(viewModel.getCourseCards()));
                }
            }
        });
        this.onViewCourseTasks = onViewCourseTasks;

        add(buildHeader(), BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(cardsContainer);
        this.scrollPane = scroll;
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        add(scroll, BorderLayout.CENTER);

        setCourses(List.of());
    }

    /** Where each course sits: Archived courses are left out, and Miscellaneous ones are listed last. */
    public void setGroupLookup(Function<String, CourseGroup> groupOf) {
        this.groupOf = groupOf;
        setCourses(latestCards);
    }

    /** Scrolls to a course's card so it is at the top of the page. */
    public void showCourse(String code) {
        SwingUtilities.invokeLater(() -> {
            JPanel card = cardsByCode.get(code);
            if (card == null || scrollPane == null) {
                return;
            }
            cardsContainer.revalidate();
            scrollPane.validate();
            java.awt.Rectangle bounds = SwingUtilities.convertRectangle(
                    card.getParent(), card.getBounds(), cardsContainer);
            bounds.height = Math.max(bounds.height, scrollPane.getViewport().getHeight());
            cardsContainer.scrollRectToVisible(bounds);
        });
    }

    private void setCourses(List<CourseCardData> allCourses) {
        latestCards = allCourses == null ? List.of() : allCourses;
        List<CourseCardData> courses = latestCards.stream()
                .filter(c -> groupOf.apply(c.code()) != CourseGroup.ARCHIVED)
                .sorted(java.util.Comparator.comparingInt(
                        (CourseCardData c) -> groupOf.apply(c.code()) == CourseGroup.MISC ? 1 : 0))
                .toList();
        cardsContainer.removeAll();
        cardsByCode.clear();

        if (courses == null || courses.isEmpty()) {
            JLabel empty = new JLabel(
                    "No courses synced yet. Click the sync button at the bottom of the sidebar to load them.");
            empty.putClientProperty(FlatClientProperties.STYLE, MUTED);
            empty.setAlignmentX(Component.LEFT_ALIGNMENT);
            cardsContainer.add(empty);
        } else {
            for (int i = 0; i < courses.size(); i++) {
                if (i > 0) {
                    cardsContainer.add(Box.createVerticalStrut(16));
                }
                JPanel card = buildCourseCard(courses.get(i));
                cardsByCode.put(courses.get(i).code(), card);
                cardsContainer.add(card);
            }
        }

        cardsContainer.revalidate();
        cardsContainer.repaint();
    }

    private JPanel buildHeader() {
        JLabel title = new JLabel("Course Summary");
        title.putClientProperty(FlatClientProperties.STYLE_CLASS, "h2");

        JLabel subtitle = new JLabel("Assignment group weights and task completion across your courses.");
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

    private JPanel buildCourseCard(CourseCardData course) {
        final Card card = new Card();

        JLabel codeLabel = new JLabel(course.code());
        codeLabel.putClientProperty(FlatClientProperties.STYLE_CLASS, "h3");

        JLabel titleLabel = new JLabel(course.title() != null ? course.title() : "");
        titleLabel.putClientProperty(FlatClientProperties.STYLE, MUTED);

        JPanel titleStack = new JPanel();
        titleStack.setLayout(new BoxLayout(titleStack, BoxLayout.Y_AXIS));
        titleStack.setOpaque(false);
        titleStack.add(codeLabel);
        if (course.title() != null && !course.title().isBlank()) {
            titleStack.add(Box.createVerticalStrut(2));
            titleStack.add(titleLabel);
        }

        JButton viewTasksBtn = new JButton("View course tasks →");
        viewTasksBtn.putClientProperty(FlatClientProperties.BUTTON_TYPE, FlatClientProperties.BUTTON_TYPE_BORDERLESS);
        viewTasksBtn.putClientProperty(
                FlatClientProperties.STYLE, "font: $semibold.font; foreground: $Component.accentColor");
        viewTasksBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        viewTasksBtn.addActionListener(e -> onViewCourseTasks.accept(course.code()));

        JPanel topRow = new JPanel(new BorderLayout(12, 0));
        topRow.setOpaque(false);
        topRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        topRow.add(titleStack, BorderLayout.CENTER);
        topRow.add(viewTasksBtn, BorderLayout.EAST);
        PreferredHeight.cap(topRow);
        card.add(topRow);

        card.add(Box.createVerticalStrut(14));

        int total = Math.max(0, course.totalCount());
        int completed = Math.max(0, Math.min(course.completedCount(), total));
        int pct = total == 0 ? 0 : (int) Math.round((completed * 100.0) / total);

        JProgressBar progressBar = new JProgressBar(0, 100);
        progressBar.setValue(pct);
        progressBar.setAlignmentX(Component.LEFT_ALIGNMENT);
        progressBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 10));

        JLabel progressText = new JLabel(completed + " of " + total + " completed (" + pct + "%)");
        progressText.putClientProperty(FlatClientProperties.STYLE_CLASS, "small");
        progressText.putClientProperty(FlatClientProperties.STYLE, MUTED);
        progressText.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(progressBar);
        card.add(Box.createVerticalStrut(6));
        card.add(progressText);

        if (course.groups() != null && !course.groups().isEmpty()) {
            card.add(Box.createVerticalStrut(14));
            JSeparator sep = new JSeparator();
            sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
            sep.setAlignmentX(Component.LEFT_ALIGNMENT);
            card.add(sep);
            card.add(Box.createVerticalStrut(10));
            card.add(buildGroupTable(course.groups()));
        }

        PreferredHeight.cap(card);
        return card;
    }

    private JPanel buildGroupTable(List<GroupRow> groups) {
        JPanel table = new JPanel(new GridBagLayout());
        table.setOpaque(false);
        table.setAlignmentX(Component.LEFT_ALIGNMENT);

        GridBagConstraints c = new GridBagConstraints();
        c.gridy = 0;
        c.insets = new Insets(2, 0, 6, 12);

        c.gridx = 0;
        c.weightx = 1.0;
        c.anchor = GridBagConstraints.WEST;
        table.add(headerCell("Assignment Group", SwingConstants.LEFT), c);

        c.gridx = 1;
        c.weightx = 0.0;
        c.anchor = GridBagConstraints.EAST;
        table.add(headerCell("Weight", SwingConstants.RIGHT), c);

        c.gridx = 2;
        c.insets = new Insets(2, 0, 6, 0);
        table.add(headerCell("Tasks", SwingConstants.RIGHT), c);

        for (GroupRow g : groups) {
            c.gridy++;
            c.insets = new Insets(4, 0, 4, 12);

            c.gridx = 0;
            c.weightx = 1.0;
            c.anchor = GridBagConstraints.WEST;
            table.add(new JLabel(g.name()), c);

            c.gridx = 1;
            c.weightx = 0.0;
            c.anchor = GridBagConstraints.EAST;
            JLabel weightLbl = new JLabel(UiBadge.formatNumber(g.weightPercent()) + "%");
            weightLbl.putClientProperty(FlatClientProperties.STYLE, "font: $semibold.font");
            table.add(weightLbl, c);

            c.gridx = 2;
            c.insets = new Insets(4, 0, 4, 0);
            JLabel countLbl = new JLabel(String.valueOf(g.taskCount()));
            countLbl.putClientProperty(FlatClientProperties.STYLE, MUTED);
            table.add(countLbl, c);
        }

        PreferredHeight.cap(table);
        return table;
    }

    private static JLabel headerCell(String text, int alignment) {
        JLabel label = new JLabel(text, alignment);
        label.putClientProperty(FlatClientProperties.STYLE_CLASS, "small");
        label.putClientProperty(FlatClientProperties.STYLE, MUTED);
        return label;
    }
}