package csc207.g2.framework.dashboard;

import com.formdev.flatlaf.FlatClientProperties;
import csc207.g2.adapters.dashboard.TaskFilter;
import csc207.g2.adapters.dashboard.TaskFilter.Kind;
import csc207.g2.framework.components.PreferredHeight;
import csc207.g2.framework.components.ScrollableStackPanel;
import csc207.g2.framework.components.ThemeToggle;
import csc207.g2.framework.design.Theme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JToggleButton;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * Responsive navigation sidebar for the main dashboard.
 */
public class SidebarPanel extends JPanel {

    private static final String MUTED = "foreground: $Label.disabledForeground";
    private static final String NAV_STYLE = "margin: 5,0,5,0";
    private static final int MIN_WIDTH = 220;
    private static final int MAX_WIDTH = 280;
    /** Extra width per point of larger-than-standard text, so labels and the sync button still fit. */
    private static final int WIDTH_PER_TEXT_POINT = 12;
    private static final int HORIZONTAL_MARGIN = 12;

    private final Consumer<TaskFilter> onFilter;
    private final Runnable onSync;
    private final Runnable onOpenSummary;
    private final Runnable onOpenSettings;
    private final Runnable onOpenHome;
    private final Runnable onOpenCalendar;
    private final BiConsumer<String, Boolean> onSetCourseHidden;

    private final ButtonGroup navGroup = new ButtonGroup();
    private final Map<Kind, JLabel> counts = new EnumMap<>(Kind.class);
    private final JPanel courseList = new JPanel();
    /** Course buttons by course code, in the order they are shown. */
    private final Map<String, JToggleButton> courseButtons = new LinkedHashMap<>();
    private Set<String> shownHidden = Set.of();
    private final JButton syncButton = new JButton("Sync Courses");

    private JToggleButton todoButton;
    private JToggleButton personalButton;

    public SidebarPanel(Consumer<TaskFilter> onFilter,
                        Runnable onSync,
                        Runnable onOpenSummary,
                        Runnable onOpenSettings,
                        Runnable onOpenHome,
                        Runnable onOpenCalendar,
                        BiConsumer<String, Boolean> onSetCourseHidden) {
        super(new BorderLayout());
        this.onFilter = onFilter;
        this.onSync = onSync;
        this.onOpenSummary = onOpenSummary;
        this.onOpenSettings = onOpenSettings;
        this.onOpenHome = onOpenHome;
        this.onOpenCalendar = onOpenCalendar;
        this.onSetCourseHidden = onSetCourseHidden;

        putClientProperty(FlatClientProperties.STYLE,
                "background: darken($Panel.background, 4%);"
                        + "border: 0,0,0,1,$Component.borderColor");

        add(buildNav(), BorderLayout.CENTER);
        add(buildFooter(), BorderLayout.SOUTH);

        todoButton.setSelected(true);
    }

    @Override
    public Dimension getPreferredSize() {
        Container parent = getParent();
        int extra = Math.max(0, Theme.getFontSizeOffset()) * WIDTH_PER_TEXT_POINT;
        int width = MIN_WIDTH + extra;
        if (parent != null && parent.getWidth() > 0) {
            width = Math.max(MIN_WIDTH, Math.min(MAX_WIDTH, (int) (parent.getWidth() * 0.18))) + extra;
        }
        return new Dimension(width, super.getPreferredSize().height);
    }

    // ---- public API ----

    /**
     * Replaces the course buttons: the courses shown normally, then the hidden ones in grey, then
     * "Personal Tasks", which always stays last. Right-clicking a course offers to hide or show it.
     *
     * @param codes  every course, in Canvas order
     * @param hidden the codes of the courses the user hid
     */
    public void setCourses(List<String> codes, Set<String> hidden) {
        // Hidden courses go to the back; the sort is stable, so both groups keep Canvas order.
        List<String> ordered = new ArrayList<>(codes);
        ordered.sort(Comparator.comparing(hidden::contains));
        // Task changes also notify the sidebar; rebuilding then would lose the selected course.
        if (courseList.getComponentCount() > 0
                && ordered.equals(List.copyOf(courseButtons.keySet()))
                && hidden.equals(shownHidden)) {
            return;
        }
        String selected = courseButtons.entrySet().stream()
                .filter(entry -> entry.getValue().isSelected())
                .map(Map.Entry::getKey)
                .findFirst()
                .orElse(null);
        courseButtons.values().forEach(navGroup::remove);
        courseButtons.clear();
        courseList.removeAll();
        for (String code : ordered) {
            JToggleButton b = courseButton(code, hidden.contains(code));
            courseButtons.put(code, b);
            courseList.add(b);
        }
        courseList.add(personalButton);
        shownHidden = Set.copyOf(hidden);
        if (selected != null && hidden.contains(selected)) {
            // The open course was just hidden, and a hidden course can't be viewed.
            selectTodo();
        } else if (selected != null && courseButtons.containsKey(selected)) {
            // Showing another course moves this one; keep it selected so the task list still matches.
            courseButtons.get(selected).setSelected(true);
        }
        courseList.revalidate();
        courseList.repaint();
    }

    /** Programmatically selects a course button in the sidebar and triggers its filter. Hidden courses stay shut. */
    public void selectCourse(String code) {
        JToggleButton b = courseButtons.get(code);
        if (b != null && !shownHidden.contains(code)) {
            b.setSelected(true);
            onFilter.accept(new TaskFilter(Kind.COURSE, code));
        }
    }

    public void selectTodo() {
        todoButton.setSelected(true);
        onFilter.accept(TaskFilter.of(Kind.TODO));
    }

    public void setCounts(Map<Kind, Integer> values) {
        values.forEach((kind, n) -> {
            JLabel label = counts.get(kind);
            if (label != null) {
                label.setText(String.valueOf(n));
            }
        });
    }

    public void setSyncing(boolean syncing) {
        syncButton.setEnabled(!syncing);
        syncButton.setText(syncing ? "Syncing..." : "Sync Courses");
    }

    // ---- building the UI ----

    private JScrollPane buildNav() {
        ScrollableStackPanel nav = new ScrollableStackPanel(12, HORIZONTAL_MARGIN, 4, HORIZONTAL_MARGIN);

        nav.add(navButton("Home", onOpenHome));
        nav.add(Box.createVerticalStrut(12));

        nav.add(buildSectionHeader("TASKS"));
        nav.add(Box.createVerticalStrut(4));

        todoButton = addQuick(nav, "To Do", Kind.TODO);
        addQuick(nav, "All Tasks", Kind.ALL);
        addQuick(nav, "Upcoming", Kind.UPCOMING);
        addQuick(nav, "Overdue", Kind.OVERDUE);
        addQuick(nav, "Completed", Kind.COMPLETED);
        nav.add(navButton("This Week", onOpenCalendar));

        nav.add(Box.createVerticalStrut(16));
        nav.add(buildSectionHeader("COURSES"));
        nav.add(Box.createVerticalStrut(4));

        courseList.setLayout(new BoxLayout(courseList, BoxLayout.Y_AXIS));
        courseList.setOpaque(false);
        courseList.setAlignmentX(Component.LEFT_ALIGNMENT);
        personalButton = navButton("Personal Tasks", () -> onFilter.accept(new TaskFilter(Kind.PERSONAL, null)));
        setCourses(List.of(), Set.of());
        nav.add(courseList);

        JScrollPane scroll = new JScrollPane(nav);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        return scroll;
    }

    private JPanel buildSectionHeader(String text) {
        JLabel label = new JLabel(text);
        label.putClientProperty(FlatClientProperties.STYLE_CLASS, "small");
        label.putClientProperty(FlatClientProperties.STYLE, MUTED);
        label.setBorder(BorderFactory.createEmptyBorder(0, 0, 6, 0));

        JSeparator line = new JSeparator();

        JPanel section = new JPanel(new BorderLayout());
        section.setOpaque(false);
        section.setAlignmentX(Component.LEFT_ALIGNMENT);
        section.add(label, BorderLayout.NORTH);
        section.add(line, BorderLayout.SOUTH);
        PreferredHeight.cap(section);
        return section;
    }

    private JPanel buildFooter() {
        JPanel footer = new JPanel();
        footer.setLayout(new BoxLayout(footer, BoxLayout.Y_AXIS));
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createEmptyBorder(8, HORIZONTAL_MARGIN, 12, HORIZONTAL_MARGIN));

        footer.add(navButton("Course Summary", onOpenSummary));
        footer.add(navButton("Settings", onOpenSettings));
        footer.add(Box.createVerticalStrut(10));

        syncButton.putClientProperty(FlatClientProperties.STYLE_CLASS, "primary");
        syncButton.addActionListener(e -> onSync.run());

        JPanel actionRow = new JPanel(new BorderLayout(8, 0));
        actionRow.setOpaque(false);
        actionRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        actionRow.add(syncButton, BorderLayout.CENTER);
        actionRow.add(new ThemeToggle(), BorderLayout.EAST);
        PreferredHeight.cap(actionRow);

        footer.add(actionRow);
        return footer;
    }

    // ---- helpers ----

    private JToggleButton addQuick(JPanel into, String text, Kind kind) {
        JToggleButton b = navButton(text, () -> onFilter.accept(new TaskFilter(kind, null)));
        JLabel count = new JLabel("0");
        count.putClientProperty(FlatClientProperties.STYLE_CLASS, "small");
        count.putClientProperty(FlatClientProperties.STYLE, MUTED);
        b.setLayout(new BorderLayout());
        b.add(count, BorderLayout.EAST);
        counts.put(kind, count);
        into.add(b);
        return b;
    }

    /**
     * A course's button, with a right-click menu to hide or show the course. A hidden course's button is grey
     * and can't be clicked, so the course can't be opened until it is shown again.
     */
    private JToggleButton courseButton(String code, boolean hidden) {
        JToggleButton b;
        if (hidden) {
            b = new JToggleButton(code);
            // Not disabled: Swing shows no right-click menu on a disabled button.
            b.setModel(new UnclickableModel());
            b.setFocusable(false);
            style(b);
            b.putClientProperty(FlatClientProperties.STYLE, NAV_STYLE + "; " + MUTED);
            b.setToolTipText("Hidden. Right-click to show it again.");
        } else {
            b = navButton(code, () -> onFilter.accept(new TaskFilter(Kind.COURSE, code)));
        }
        JMenuItem toggle = new JMenuItem(hidden ? "Show Course" : "Hide Course");
        toggle.addActionListener(e -> onSetCourseHidden.accept(code, !hidden));
        JPopupMenu menu = new JPopupMenu();
        menu.add(toggle);
        b.setComponentPopupMenu(menu);
        return b;
    }

    private JToggleButton navButton(String text, Runnable action) {
        JToggleButton b = new JToggleButton(text);
        style(b);
        b.addActionListener(e -> action.run());
        navGroup.add(b);
        return b;
    }

    /** Gives a sidebar button its flat, left-aligned look. */
    private static void style(JToggleButton b) {
        b.putClientProperty(FlatClientProperties.BUTTON_TYPE, FlatClientProperties.BUTTON_TYPE_TOOLBAR_BUTTON);
        b.putClientProperty(FlatClientProperties.STYLE, NAV_STYLE);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        PreferredHeight.cap(b);
    }

    /** Ignores hovering, pressing and selecting, so a click on the button does nothing. */
    private static final class UnclickableModel extends JToggleButton.ToggleButtonModel {

        @Override
        public void setRollover(boolean rollover) {
            // stays flat
        }

        @Override
        public void setArmed(boolean armed) {
            // never fires
        }

        @Override
        public void setPressed(boolean pressed) {
            // never fires
        }

        @Override
        public void setSelected(boolean selected) {
            // never opens
        }
    }
}
