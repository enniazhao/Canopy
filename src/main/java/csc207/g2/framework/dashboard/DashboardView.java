package csc207.g2.framework.dashboard;

import csc207.g2.adapters.dashboard.DashboardViewModel;
import csc207.g2.adapters.dashboard.TaskFilter;
import csc207.g2.framework.components.BackgroundTask;
import csc207.g2.framework.components.SplitPane;
import csc207.g2.framework.components.Toast;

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
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * Shell of the signed-in dashboard: a responsive sidebar on the left and a
 * multi-view content area on the right.
 */
public class DashboardView extends JPanel implements PropertyChangeListener {

    private static final String TASKS = "tasks";
    private static final String SUMMARY = "summary";
    private static final String SETTINGS = "settings";
    private static final String HOME = "home";

    private static final int SIDEBAR_MIN = 160;
    private static final int SIDEBAR_MAX = 260;
    private static final int CONTENT_MIN = 360;

    private final DashboardViewModel viewModel;
    private final SidebarPanel sidebar;
    private final Runnable onTasksChanged;
    private final Runnable onSync;
    private final CardLayout pages = new CardLayout();
    private final JPanel pageHost = new JPanel(pages);

    public DashboardView(DashboardViewModel viewModel,
                         Consumer<TaskFilter> onFilter,
                         Runnable onSync,
                         Runnable onCourseSummary,
                         JComponent taskList,
                         JComponent taskDetail,
                         JComponent courseSummary,
                         JComponent settings,
                         JComponent home,
                         Runnable onTasksChanged,
                         BiConsumer<String, Boolean> onSetCourseHidden) {
        super(new BorderLayout());
        this.onTasksChanged = onTasksChanged;
        this.onSync = onSync;
        this.viewModel = viewModel;
        this.viewModel.addPropertyChangeListener(this);

        sidebar = new SidebarPanel(
                filter -> {
                    pages.show(pageHost, TASKS);
                    onFilter.accept(filter);
                },
                this::startSync,
                () -> {
                    pages.show(pageHost, SUMMARY);
                    onCourseSummary.run();
                },
                () -> pages.show(pageHost, SETTINGS),
                () -> pages.show(pageHost, HOME),
                onSetCourseHidden);

        pageHost.add(buildTasksCard(taskList, taskDetail), TASKS);
        pageHost.add(courseSummary, SUMMARY);
        pageHost.add(settings, SETTINGS);
        pageHost.add(home, HOME);
        pages.show(pageHost, TASKS);

        add(sidebar, BorderLayout.WEST);
        add(pageHost, BorderLayout.CENTER);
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
            sidebar.setCourses(viewModel.getCourses(), viewModel.getHiddenCourses());
            sidebar.setSyncing(viewModel.isSyncing());
            onTasksChanged.run();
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