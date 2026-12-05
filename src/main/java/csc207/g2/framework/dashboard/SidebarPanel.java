package csc207.g2.framework.dashboard;

import com.formdev.flatlaf.FlatClientProperties;
import csc207.g2.adapters.dashboard.CourseGroup;
import csc207.g2.adapters.dashboard.TaskFilter;
import csc207.g2.adapters.dashboard.TaskFilter.Kind;
import csc207.g2.framework.components.PreferredHeight;
import csc207.g2.framework.components.ScrollableStackPanel;
import csc207.g2.framework.components.SidebarIcon;
import csc207.g2.framework.components.SidebarIcon.Glyph;
import csc207.g2.framework.components.ThemeToggle;
import csc207.g2.framework.components.Toast;
import csc207.g2.framework.design.Theme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JToggleButton;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.GridBagLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.HashMap;

import csc207.g2.framework.storage.JsonCourseGroupDataAccess;
import javax.swing.JOptionPane;
import java.awt.Cursor;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.EnumSet;
import java.util.Set;

/**
 * Responsive navigation sidebar for the main dashboard.
 */
public class SidebarPanel extends JPanel {

    private static final String MUTED = "foreground: $Label.disabledForeground";
    private static final String OVERDUE = "foreground: #D64541; font: $semibold.font";
    /** Pale accent tint behind the selected item. */
    private static final String SELECTED = "toolbar.selectedBackground: $Canopy.sidebar.selectedBackground;";
    private static final int ICON_SIZE = 16;
    private static final int FOOTER_ICON_SIZE = 18;
    private static final int ICON_GAP = 10;
    /** Space between an item's rounded highlight and its icon or text. */
    private static final int ITEM_PADDING = 8;
    /** Course names line up with the labels of the icon items above them. */
    private static final int COURSE_INDENT = ITEM_PADDING + ICON_SIZE + ICON_GAP;
    private static final int SPIN_INTERVAL_MS = 30;
    private static final double SPIN_STEP = 0.18;
    private static final int MIN_WIDTH = 220;
    private static final int MAX_WIDTH = 280;
    /** Extra width per point of larger-than-standard text, so labels and the sync button still fit. */
    private static final int WIDTH_PER_TEXT_POINT = 12;
    private static final int HORIZONTAL_MARGIN = 12;
    public static final String PERSONAL = "Personal Tasks";

    private final Consumer<TaskFilter> onFilter;
    private final Runnable onSync;
    private final Runnable onOpenSummary;
    private final Runnable onOpenSettings;
    private final Runnable onOpenHome;
    private final Runnable onOpenCalendar;
    private final Runnable onOpenNotepad;
    private final Runnable onCourseGroupsChanged;

    private final ButtonGroup navGroup = new ButtonGroup();
    private final Map<Kind, JLabel> counts = new EnumMap<>(Kind.class);
    private final JPanel courseList = new JPanel();
    private final List<JToggleButton> courseButtons = new ArrayList<>();
    private final JsonCourseGroupDataAccess groupStorage;
    /** Sections the user has moved courses into; these win over {@link #defaultGroups}. */
    private final Map<String, CourseGroup> groups;
    /** Where each course goes until the user moves it: finished courses are archived. */
    private volatile Map<String, CourseGroup> defaultGroups = Map.of();
    private final Set<CourseGroup> collapsed = EnumSet.of(CourseGroup.ARCHIVED);
    private List<String> allCourses = List.of();
    private final SidebarIcon syncIcon = new SidebarIcon(Glyph.SYNC, FOOTER_ICON_SIZE);
    private final JButton syncButton = new JButton(syncIcon);
    private final JButton manageCoursesButton = new JButton(new SidebarIcon(Glyph.GEAR, 14));
    private final Timer syncSpinner = new Timer(SPIN_INTERVAL_MS, null);
    private double syncAngle;

    private JToggleButton todoButton;
    private JToggleButton personalButton;
    private JToggleButton homeButton;

    public SidebarPanel(Consumer<TaskFilter> onFilter,
                        Runnable onSync,
                        Runnable onOpenSummary,
                        Runnable onOpenSettings,
                        Runnable onOpenHome,
                        Runnable onOpenCalendar,
                        Runnable onOpenNotepad,
                        Runnable onCourseGroupsChanged) {
        this(onFilter, onSync, onOpenSummary, onOpenSettings, onOpenHome, onOpenCalendar, onOpenNotepad,
                onCourseGroupsChanged, new JsonCourseGroupDataAccess());
    }

    SidebarPanel(Consumer<TaskFilter> onFilter,
                 Runnable onSync,
                 Runnable onOpenSummary,
                 Runnable onOpenSettings,
                 Runnable onOpenHome,
                 Runnable onOpenCalendar,
                 Runnable onOpenNotepad,
                 Runnable onCourseGroupsChanged,
                 JsonCourseGroupDataAccess groupStorage) {
        super(new BorderLayout());
        this.onFilter = onFilter;
        this.onSync = onSync;
        this.onOpenSummary = onOpenSummary;
        this.onOpenSettings = onOpenSettings;
        this.onOpenHome = onOpenHome;
        this.onOpenCalendar = onOpenCalendar;
        this.onOpenNotepad = onOpenNotepad;
        this.onCourseGroupsChanged = onCourseGroupsChanged;
        this.groupStorage = groupStorage;
        this.groups = new HashMap<>(groupStorage.load());

        putClientProperty(FlatClientProperties.STYLE,
                "background: darken($Panel.background, 4%);"
                        + "border: 0,0,0,1,$Component.borderColor");

        add(buildNav(), BorderLayout.CENTER);
        add(buildFooter(), BorderLayout.SOUTH);

        homeButton.setSelected(true);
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

    /** Replaces the course buttons, grouped Active / Miscellaneous / Archived. */
    public void setCourses(List<String> codes) {
        // Remember what is highlighted: rebuilding the buttons would otherwise clear it.
        String selected = null;
        for (JToggleButton b : courseButtons) {
            if (b.isSelected()) {
                selected = b.getText();
            }
        }

        allCourses = new ArrayList<>(codes);
        manageCoursesButton.setEnabled(!allCourses.isEmpty());
        for (JToggleButton b : courseButtons) {
            navGroup.remove(b);
        }
        courseButtons.clear();
        courseList.removeAll();

        for (CourseGroup group : CourseGroup.values()) {
            List<String> inGroup = codes.stream()
                    .filter(c -> groupOf(c) == group)
                    .toList();
            if (inGroup.isEmpty()) {
                continue;
            }
            boolean isCollapsed = collapsed.contains(group);
            JLabel heading = new JLabel(group + "  " + inGroup.size(),
                    new SidebarIcon(isCollapsed ? Glyph.CHEVRON_RIGHT : Glyph.CHEVRON_DOWN, ICON_SIZE),
                    SwingConstants.LEFT);
            heading.setIconTextGap(ICON_GAP);
            heading.putClientProperty(FlatClientProperties.STYLE_CLASS, "small");
            heading.putClientProperty(FlatClientProperties.STYLE, MUTED + "; font: $semibold.font");
            heading.setAlignmentX(Component.LEFT_ALIGNMENT);
            heading.setBorder(BorderFactory.createEmptyBorder(10, ITEM_PADDING, 4, 0));
            heading.setToolTipText(isCollapsed ? "Show " + group + " courses" : "Hide " + group + " courses");
            heading.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            heading.addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    if (!collapsed.remove(group)) {
                        collapsed.add(group);
                    }
                    setCourses(allCourses);
                }
            });
            courseList.add(heading);
            if (isCollapsed) {
                continue;
            }
            for (String code : inGroup) {
                JToggleButton b = courseButton(code);
                courseButtons.add(b);
                courseList.add(b);
            }
        }

        if (selected != null) {
            for (JToggleButton b : courseButtons) {
                if (b.getText().equals(selected)) {
                    b.setSelected(true);
                }
            }
        }
        courseList.revalidate();
        courseList.repaint();
    }

    /** Programmatically selects a course button in the sidebar and triggers its filter. */
    public void selectCourse(String code) {
        for (JToggleButton b : courseButtons) {
            if (b.getText().equals(code)) {
                b.setSelected(true);
                onFilter.accept(new TaskFilter(Kind.COURSE, code));
                return;
            }
        }
    }

    /** Saves a course's new section and returns to To Do if the open course is archived. */
    public void moveCourse(String code, CourseGroup group) {
        moveCourses(List.of(code), group);
    }

    boolean moveCourses(List<String> codes, CourseGroup group) {
        Map<String, CourseGroup> updatedGroups = new HashMap<>(groups);
        for (String code : codes) {
            if (groupOf(code) != group) {
                updatedGroups.put(code, group);
            }
        }
        if (updatedGroups.equals(groups)) {
            return false;
        }
        try {
            groupStorage.save(updatedGroups);
        } catch (UncheckedIOException e) {
            Toast.error("Couldn't save course groups. Try again.");
            return false;
        }

        boolean selectedCourseMoved = courseButtons.stream()
                .anyMatch(button -> button.isSelected()
                        && codes.contains(button.getText()) && groupOf(button.getText()) != group);
        groups.clear();
        groups.putAll(updatedGroups);
        if (selectedCourseMoved && group == CourseGroup.ARCHIVED) {
            selectTodo();
        } else if (selectedCourseMoved) {
            collapsed.remove(group);
        }
        setCourses(allCourses);
        onCourseGroupsChanged.run();
        return true;
    }

    /**
     * Sets the section each course is listed under until the user moves it. Call before
     * {@link #setCourses(List)}.
     */
    public void setDefaultGroups(Map<String, CourseGroup> defaults) {
        this.defaultGroups = Map.copyOf(defaults);
    }

    /** The section a course is in: where the user put it, or else where its Canvas term places it. */
    public CourseGroup groupOf(String code) {
        if (PERSONAL.equals(code)) {
            // Personal tasks are not a course; they are never archived (even by an old saved choice).
            return CourseGroup.ACTIVE;
        }
        CourseGroup chosen = groups.get(code);
        return chosen != null ? chosen : defaultGroups.getOrDefault(code, CourseGroup.ACTIVE);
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
                if (kind == Kind.OVERDUE) {
                    label.putClientProperty(FlatClientProperties.STYLE, n > 0 ? OVERDUE : MUTED);
                }
            }
        });
    }

    public void setSyncing(boolean syncing) {
        syncButton.setEnabled(!syncing);
        syncButton.setToolTipText(syncing ? "Syncing courses..." : "Sync courses");
        syncIcon.setActive(syncing);
        if (syncing) {
            syncSpinner.start();
        } else {
            syncSpinner.stop();
            syncAngle = 0;
            syncIcon.setRotation(0);
        }
        syncButton.repaint();
    }

    // ---- building the UI ----

    private JScrollPane buildNav() {
        ScrollableStackPanel nav = new ScrollableStackPanel(12, HORIZONTAL_MARGIN, 4, HORIZONTAL_MARGIN);

        homeButton = navButton("Home", Glyph.HOME, onOpenHome);
        nav.add(homeButton);
        nav.add(navButton("Notepad", Glyph.NOTEPAD, onOpenNotepad));
        nav.add(Box.createVerticalStrut(16));

        nav.add(buildSectionHeader("TASKS", null));
        nav.add(Box.createVerticalStrut(4));

        todoButton = addQuick(nav, "To Do", Glyph.INBOX, Kind.TODO);
        addQuick(nav, "All Tasks", Glyph.LIST, Kind.ALL);
        addQuick(nav, "Upcoming", Glyph.CLOCK, Kind.UPCOMING);
        addQuick(nav, "Overdue", Glyph.ALERT, Kind.OVERDUE);
        addQuick(nav, "Completed", Glyph.CHECK_CIRCLE, Kind.COMPLETED);
        nav.add(navButton("This Week", Glyph.CALENDAR, onOpenCalendar));
        personalButton = navButton(PERSONAL, Glyph.USER, () -> onFilter.accept(new TaskFilter(Kind.PERSONAL, null)));
        nav.add(personalButton);

        nav.add(Box.createVerticalStrut(16));
        manageCoursesButton.putClientProperty(FlatClientProperties.BUTTON_TYPE,
                FlatClientProperties.BUTTON_TYPE_TOOLBAR_BUTTON);
        manageCoursesButton.putClientProperty(FlatClientProperties.STYLE, "toolbar.margin: 3,3,3,3");
        manageCoursesButton.setToolTipText("Manage courses");
        manageCoursesButton.getAccessibleContext().setAccessibleName("Manage courses");
        manageCoursesButton.setFocusable(false);
        manageCoursesButton.addActionListener(event -> openCourseManager());
        nav.add(buildSectionHeader("COURSES", manageCoursesButton));

        courseList.setLayout(new BoxLayout(courseList, BoxLayout.Y_AXIS));
        courseList.setOpaque(false);
        courseList.setAlignmentX(Component.LEFT_ALIGNMENT);
        setCourses(List.of());
        nav.add(courseList);

        JScrollPane scroll = new JScrollPane(nav);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        return scroll;
    }

    private void openCourseManager() {
        JOptionPane.showOptionDialog(this, buildCourseManager(), "Manage Courses",
                JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, new String[]{"Done"}, "Done");
    }

    JPanel buildCourseManager() {
        JPanel sections = new JPanel(new GridLayout(1, CourseGroup.values().length, 12, 0));
        Map<CourseGroup, CourseSection> byGroup = new EnumMap<>(CourseGroup.class);
        for (CourseGroup group : CourseGroup.values()) {
            CourseSection section = new CourseSection(group);
            byGroup.put(group, section);
            sections.add(section);
        }
        Runnable refresh = () -> {
            List<String> codes = allCourses.stream().distinct().toList();
            byGroup.forEach((group, section) ->
                    section.setCourses(codes.stream().filter(code -> groupOf(code) == group).toList()));
        };
        byGroup.values().forEach(section -> section.moveButton.addActionListener(event -> {
            CourseGroup target = (CourseGroup) section.destination.getSelectedItem();
            if (moveCourses(section.selectedCourses(), target)) {
                refresh.run();
            }
        }));
        refresh.run();
        return sections;
    }

    private final class CourseSection extends JPanel {
        private final String emptyMessage;
        private final ScrollableStackPanel choices = new ScrollableStackPanel(4, 4, 4, 4);
        private final Map<String, JCheckBox> checkboxes = new LinkedHashMap<>();
        private final JButton moveButton = new JButton("Move selected");
        private final JComboBox<CourseGroup> destination;

        CourseSection(CourseGroup group) {
            super(new BorderLayout(0, 8));
            emptyMessage = "No " + group.toString().toLowerCase(Locale.ROOT) + " courses";
            JLabel heading = new JLabel(group + " courses");
            heading.putClientProperty(FlatClientProperties.STYLE, "font: $semibold.font");
            JScrollPane scroll = new JScrollPane(choices);
            scroll.setPreferredSize(new Dimension(230, 260));

            destination = new JComboBox<>(Arrays.stream(CourseGroup.values())
                    .filter(target -> target != group).toArray(CourseGroup[]::new));
            destination.setSelectedItem(group == CourseGroup.ARCHIVED ? CourseGroup.ACTIVE : CourseGroup.ARCHIVED);
            JLabel moveTo = new JLabel("Move to");
            moveTo.setLabelFor(destination);
            JPanel actions = new JPanel(new BorderLayout(6, 6));
            actions.add(moveTo, BorderLayout.WEST);
            actions.add(destination, BorderLayout.CENTER);
            actions.add(moveButton, BorderLayout.SOUTH);

            add(heading, BorderLayout.NORTH);
            add(scroll, BorderLayout.CENTER);
            add(actions, BorderLayout.SOUTH);
        }

        void setCourses(List<String> codes) {
            List<String> previouslySelected = selectedCourses();
            checkboxes.clear();
            choices.removeAll();
            for (String code : codes) {
                JCheckBox checkbox = new JCheckBox();
                checkbox.putClientProperty("html.disable", Boolean.TRUE);
                checkbox.setText(code);
                checkbox.setAlignmentX(Component.LEFT_ALIGNMENT);
                checkbox.setSelected(previouslySelected.contains(code));
                checkbox.addItemListener(event -> moveButton.setEnabled(!selectedCourses().isEmpty()));
                checkboxes.put(code, checkbox);
                choices.add(checkbox);
            }
            if (codes.isEmpty()) {
                choices.add(new JLabel(emptyMessage));
            }
            moveButton.setEnabled(!selectedCourses().isEmpty());
            choices.revalidate();
            choices.repaint();
        }

        List<String> selectedCourses() {
            return checkboxes.entrySet().stream().filter(entry -> entry.getValue().isSelected())
                    .map(Map.Entry::getKey)
                    .toList();
        }
    }

    /** A small all-caps heading over a divider, with an optional action button at its right end. */
    private JPanel buildSectionHeader(String text, JButton action) {
        JLabel label = new JLabel(text);
        label.putClientProperty(FlatClientProperties.STYLE_CLASS, "small");
        label.putClientProperty(FlatClientProperties.STYLE, MUTED + "; font: $semibold.font");
        label.setBorder(BorderFactory.createEmptyBorder(0, ITEM_PADDING, 0, 0));

        JPanel title = new JPanel(new BorderLayout());
        title.setOpaque(false);
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 4, 0));
        title.add(label, BorderLayout.WEST);
        if (action != null) {
            title.add(action, BorderLayout.EAST);
        }

        JPanel section = new JPanel(new BorderLayout());
        section.setOpaque(false);
        section.setAlignmentX(Component.LEFT_ALIGNMENT);
        section.add(title, BorderLayout.CENTER);
        section.add(new JSeparator(), BorderLayout.SOUTH);
        PreferredHeight.cap(section);
        return section;
    }

    private JPanel buildFooter() {
        syncButton.putClientProperty(FlatClientProperties.BUTTON_TYPE,
                FlatClientProperties.BUTTON_TYPE_TOOLBAR_BUTTON);
        syncButton.putClientProperty(FlatClientProperties.STYLE, "toolbar.margin: 6,6,6,6");
        syncButton.setToolTipText("Sync courses");
        syncButton.getAccessibleContext().setAccessibleName("Sync courses");
        syncButton.addActionListener(e -> onSync.run());
        syncSpinner.addActionListener(e -> {
            syncAngle = (syncAngle + SPIN_STEP) % (2 * Math.PI);
            syncIcon.setRotation(syncAngle);
            syncButton.repaint();
        });

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 2, 0));
        actions.setOpaque(false);
        actions.add(footerButton("Course summary", Glyph.CHART, onOpenSummary));
        actions.add(footerButton("Settings", Glyph.GEAR, onOpenSettings));
        actions.add(syncButton);

        JPanel toggleHolder = new JPanel(new GridBagLayout());
        toggleHolder.setOpaque(false);
        toggleHolder.add(new ThemeToggle());

        JPanel footer = new JPanel(new BorderLayout(8, 0));
        footer.setOpaque(false);
        footer.putClientProperty(FlatClientProperties.STYLE,
                "border: 8," + (HORIZONTAL_MARGIN - 2) + ",10," + HORIZONTAL_MARGIN + ";"
                        + " background: darken($Panel.background, 4%)");
        footer.add(actions, BorderLayout.CENTER);
        footer.add(toggleHolder, BorderLayout.EAST);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(new JSeparator(), BorderLayout.NORTH);
        wrapper.add(footer, BorderLayout.CENTER);
        return wrapper;
    }

    // ---- helpers ----

    private JToggleButton addQuick(JPanel into, String text, Glyph glyph, Kind kind) {
        JToggleButton b = navButton(text, glyph, () -> onFilter.accept(new TaskFilter(kind, null)));
        JLabel count = new JLabel("0");
        count.putClientProperty(FlatClientProperties.STYLE_CLASS, "small");
        count.putClientProperty(FlatClientProperties.STYLE, MUTED);
        b.setLayout(new BorderLayout());
        b.add(count, BorderLayout.EAST);
        counts.put(kind, count);
        into.add(b);
        return b;
    }

    /** A main navigation item: icon, label and a tinted highlight when selected. */
    private JToggleButton navButton(String text, Glyph glyph, Runnable action) {
        JToggleButton b = new JToggleButton(text, new SidebarIcon(glyph, ICON_SIZE));
        b.setIconTextGap(ICON_GAP);
        return setUpItem(b, "toolbar.margin: 5," + ITEM_PADDING + ",5," + ITEM_PADDING + "; " + SELECTED, action);
    }

    /** A course: just its name, indented under the section's icons, and a little more compact. */
    private JToggleButton courseButton(String code) {
        JToggleButton b = new JToggleButton(code);
        b.putClientProperty("html.disable", Boolean.TRUE);
        b.setToolTipText(code);
        return setUpItem(b, "toolbar.margin: 3," + COURSE_INDENT + ",3," + ITEM_PADDING + "; " + SELECTED,
                () -> onFilter.accept(new TaskFilter(Kind.COURSE, code)));
    }

    /** An icon-only item in the footer, selectable like the items above it. */
    private JToggleButton footerButton(String name, Glyph glyph, Runnable action) {
        JToggleButton b = new JToggleButton(new SidebarIcon(glyph, FOOTER_ICON_SIZE));
        b.putClientProperty(FlatClientProperties.BUTTON_TYPE, FlatClientProperties.BUTTON_TYPE_TOOLBAR_BUTTON);
        b.putClientProperty(FlatClientProperties.STYLE, "toolbar.margin: 6,6,6,6; " + SELECTED);
        b.setToolTipText(name);
        b.getAccessibleContext().setAccessibleName(name);
        b.addActionListener(e -> action.run());
        navGroup.add(b);
        return b;
    }

    private JToggleButton setUpItem(JToggleButton b, String style, Runnable action) {
        b.putClientProperty(FlatClientProperties.BUTTON_TYPE, FlatClientProperties.BUTTON_TYPE_TOOLBAR_BUTTON);
        b.putClientProperty(FlatClientProperties.STYLE, style);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        PreferredHeight.cap(b);
        b.addActionListener(e -> action.run());
        navGroup.add(b);
        return b;
    }
}
