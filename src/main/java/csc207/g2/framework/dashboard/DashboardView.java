package csc207.g2.framework.dashboard;

import csc207.g2.adapters.dashboard.DashboardViewModel;
import csc207.g2.adapters.dashboard.TaskFilter;
import csc207.g2.framework.components.BackgroundTask;
import csc207.g2.framework.components.SplitPane;
import csc207.g2.framework.components.Toast;
import csc207.g2.framework.tasks.TaskListPanel;
import csc207.g2.framework.tasks.WeeklyCalendarPanel;

import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.function.Consumer;
import csc207.g2.adapters.dashboard.CourseGroup;

/**
 * Shell of the signed-in dashboard: a responsive sidebar on the left and a
 * multi-view content area on the right.
 */
public class DashboardView extends JPanel implements PropertyChangeListener {

    private static final String TASKS = "tasks";
    private static final String CALENDAR = "calendar";
    private static final String SUMMARY = "summary";
    private static final String SETTINGS = "settings";
    private static final String HOME = "home";
    private static final String NOTEPAD = "notepad";

    private static final int SIDEBAR_MIN = 160;
    private static final int SIDEBAR_MAX = 260;
    private static final int CONTENT_MIN = 360;

    private final DashboardViewModel viewModel;
    private final SidebarPanel sidebar;
    private final Runnable onTasksChanged;
    private final Runnable onSync;
    private final CardLayout pages = new CardLayout();
    private final JPanel pageHost = new JPanel(pages);
    private final CardLayout taskPages = new CardLayout();
    private final JPanel taskPageHost = new JPanel(taskPages);
    private final WeeklyCalendarPanel weeklyCalendar;
    private final JComponent weeklyProgress;
    private final SplitPane taskSplit;
    private int listDivider = 460;
    private int calendarDivider = -1;

    public DashboardView(DashboardViewModel viewModel,
                         Consumer<TaskFilter> onFilter,
                         Runnable onSync,
                         Runnable onCourseSummary,
                         TaskListPanel taskList,
                         JComponent taskDetail,
                         CourseSummaryPanel courseSummary,
                         JComponent settings,
                         HomePanel home,
                         WeeklyCalendarPanel weeklyCalendar,
                         Runnable onTasksChanged,
                         JComponent notepad) {
        this(viewModel, onFilter, onSync, onCourseSummary, taskList, taskDetail,
                courseSummary, settings, home, weeklyCalendar, onTasksChanged, notepad, null);
    }

    public DashboardView(DashboardViewModel viewModel,
                         Consumer<TaskFilter> onFilter,
                         Runnable onSync,
                         Runnable onCourseSummary,
                         TaskListPanel taskList,
                         JComponent taskDetail,
                         CourseSummaryPanel courseSummary,
                         JComponent settings,
                         HomePanel home,
                         WeeklyCalendarPanel weeklyCalendar,
                         Runnable onTasksChanged,
                         JComponent notepad,
                         JComponent pomodoroBar) {
        super(new BorderLayout());
        this.onTasksChanged = onTasksChanged;
        this.onSync = onSync;
        this.viewModel = viewModel;
        this.weeklyCalendar = weeklyCalendar;
        weeklyProgress = weeklyCalendar.progressComponent();
        weeklyProgress.setVisible(false);

        JPanel detailColumn = new JPanel(new BorderLayout());
        detailColumn.add(weeklyProgress, BorderLayout.NORTH);
        detailColumn.add(taskDetail, BorderLayout.CENTER);

        taskPageHost.add(taskList, TASKS);
        taskPageHost.add(weeklyCalendar, CALENDAR);
        taskSplit = buildTasksCard(taskPageHost, detailColumn);
        this.viewModel.addPropertyChangeListener(this);

        sidebar = new SidebarPanel(
                filter -> {
                    showTaskPage(false);
                    String context = filter.kind() == TaskFilter.Kind.COURSE ? filter.courseCode()
                            : filter.kind() == TaskFilter.Kind.PERSONAL ? SidebarPanel.PERSONAL : null;
                    taskList.setCourseContext(context);
                    taskList.setSummaryAvailable(context == null || !isArchived(context));
                    onFilter.accept(filter);
                },
                this::startSync,
                () -> {
                    pages.show(pageHost, SUMMARY);
                    onCourseSummary.run();
                },
                () -> pages.show(pageHost, SETTINGS),
                () -> pages.show(pageHost, HOME),
                () -> showTaskPage(true),
                () -> pages.show(pageHost, NOTEPAD),
                () -> refreshCourseGroups(taskList, courseSummary, home));
        taskList.setCourseMover(sidebar::moveCourse);

        taskList.setSummaryOpener(code -> {
            pages.show(pageHost, SUMMARY);
            courseSummary.showCourse(code);
        });

        taskList.setHiddenCourse(c -> sidebar.groupOf(c) == CourseGroup.ARCHIVED);
        courseSummary.setGroupLookup(sidebar::groupOf);
        home.setGroupLookup(sidebar::groupOf);

        pageHost.add(taskSplit, TASKS);
        pageHost.add(courseSummary, SUMMARY);
        pageHost.add(settings, SETTINGS);
        pageHost.add(home, HOME);
        pages.show(pageHost, HOME);
        pageHost.add(notepad, NOTEPAD);
        pages.show(pageHost, HOME);

        JPanel workspace = new JPanel(new BorderLayout());
        workspace.add(pageHost, BorderLayout.CENTER);
        if (pomodoroBar != null) {
            workspace.add(pomodoroBar, BorderLayout.SOUTH);
        }

        add(sidebar, BorderLayout.WEST);
        add(workspace, BorderLayout.CENTER);
        onFilter.accept(TaskFilter.of(TaskFilter.Kind.TODO));

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                resizeSidebar();
            }
        });
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        // Use cases report from background threads; Swing may only be updated on the event dispatch thread.
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(() -> propertyChange(evt));
            return;
        }
        if (DashboardViewModel.ERROR_CHANGED.equals(evt.getPropertyName())) {
            String msg = viewModel.getErrorMessage();
            if (msg != null && !msg.isBlank()) {
                Toast.error(msg);
            }
        } else if (DashboardViewModel.STATE_CHANGED.equals(evt.getPropertyName())) {
            sidebar.setDefaultGroups(viewModel.getDefaultGroups());
            sidebar.setCourses(viewModel.getCourses());
            sidebar.setSyncing(viewModel.isSyncing());
            onTasksChanged.run();
            if (weeklyCalendar.isShowing()) {
                weeklyCalendar.refresh();
            }
        } else if (DashboardViewModel.SUMMARY_CHANGED.equals(evt.getPropertyName())) {
            sidebar.setCounts(viewModel.getCounts());
        }
    }

    /**
     * Starts a Canvas sync off the UI thread, exactly as clicking the Sync button does.
     * Call from the event dispatch thread.
     */
    public void startSync() {
        sidebar.setSyncing(true);
        // The presenter normally clears the syncing state; re-read it here in case this sync was skipped.
        BackgroundTask.run(onSync, () -> sidebar.setSyncing(viewModel.isSyncing()), failure -> {
            sidebar.setSyncing(false);
            Toast.error("Couldn't sync with Canvas: " + failure.getMessage());
        });
    }

    public void selectCourse(String code) {
        sidebar.selectCourse(code);
    }

    public boolean isArchived(String code) {
        return sidebar.groupOf(code) == CourseGroup.ARCHIVED;
    }

    private void refreshCourseGroups(TaskListPanel taskList, CourseSummaryPanel courseSummary, HomePanel home) {
        taskList.setHiddenCourse(this::isArchived);
        courseSummary.setGroupLookup(sidebar::groupOf);
        home.setGroupLookup(sidebar::groupOf);
        onTasksChanged.run();
    }

    private void showTaskPage(boolean calendar) {
        pages.show(pageHost, TASKS);
        if (calendar != weeklyCalendar.isVisible()) {
            if (calendar) {
                listDivider = taskSplit.getDividerLocation();
                taskSplit.setResizeWeight(1);
                if (calendarDivider < 0) {
                    calendarDivider = pageHost.getWidth() - 300;
                }
                taskSplit.setDividerLocation(clampDivider(calendarDivider));
            } else {
                calendarDivider = taskSplit.getDividerLocation();
                taskSplit.setResizeWeight(0.44);
                taskSplit.setDividerLocation(clampDivider(listDivider));
            }
        }
        taskPages.show(taskPageHost, calendar ? CALENDAR : TASKS);
        weeklyProgress.setVisible(calendar);
        if (calendar) {
            weeklyCalendar.refresh();
        }
    }

    private int clampDivider(int location) {
        int min = taskPageHost.getMinimumSize().width;
        int max = Math.max(min, pageHost.getWidth() - taskSplit.getRightComponent().getMinimumSize().width
                - taskSplit.getDividerSize());
        return Math.max(min, Math.min(location, max));
    }

    private static SplitPane buildTasksCard(JComponent list, JComponent detail) {
        list.setMinimumSize(new Dimension(260, 0));
        detail.setMinimumSize(new Dimension(280, 0));
        return new SplitPane(list, detail, 0.44, 460);
    }

    public void openTasks() {
        sidebar.selectTodo();
    }

    private void resizeSidebar() {
        int available = getWidth() - CONTENT_MIN;
        int w = Math.max(SIDEBAR_MIN, Math.min(SIDEBAR_MAX, Math.min((int) (getWidth() * 0.22), available)));
        if (sidebar.getPreferredSize().width != w) {
            sidebar.setPreferredSize(new Dimension(w, 0));
            revalidate();
        }
    }
}
