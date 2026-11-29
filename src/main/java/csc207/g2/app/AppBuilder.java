package csc207.g2.app;

import csc207.g2.adapters.ViewManagerModel;
import csc207.g2.adapters.dashboard.DashboardViewModel;
import csc207.g2.adapters.login.LoginController;
import csc207.g2.adapters.login.LoginPresenter;
import csc207.g2.adapters.login.LoginViewModel;
import csc207.g2.adapters.settings.SettingsPresenter;
import csc207.g2.adapters.settings.SettingsViewModel;
import csc207.g2.adapters.sync.SyncController;
import csc207.g2.adapters.sync.SyncPresenter;
import csc207.g2.adapters.tasks.TaskDetailData;
import csc207.g2.adapters.tasks.TaskRowData;
import csc207.g2.entities.Configuration;
import csc207.g2.framework.canvas.CanvasDataAccess;
import csc207.g2.framework.components.BackgroundTask;
import csc207.g2.framework.components.Toast;
import csc207.g2.framework.dashboard.CourseSummaryPanel;
import csc207.g2.framework.dashboard.DashboardView;
import csc207.g2.framework.dashboard.SettingsPanel;
import csc207.g2.framework.design.DesignSystemView;
import csc207.g2.framework.login.LoginView;
import csc207.g2.framework.storage.JsonConfigDataAccess;
import csc207.g2.framework.tasks.AddTaskDialog;
import csc207.g2.framework.tasks.TaskDetailPanel;
import csc207.g2.framework.tasks.TaskListPanel;
import csc207.g2.usecase.ConfigDataAccessInterface;
import csc207.g2.usecase.gateway.CanvasDataAccessInterface;
import csc207.g2.usecase.login.LoginInputBoundary;
import csc207.g2.usecase.login.LoginInteractor;
import csc207.g2.usecase.login.LoginOutputBoundary;
import csc207.g2.usecase.sync.SyncCoursesInputBoundary;
import csc207.g2.usecase.sync.SyncCoursesInteractor;
import csc207.g2.usecase.sync.SyncCoursesOutputBoundary;
import csc207.g2.entities.TaskFilter;
import csc207.g2.framework.dashboard.HomePanel;

import java.time.LocalDateTime;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.util.List;
import java.util.Optional;

/**
 * Composition root for Canopy.
 * Wires views, view models, controllers, and use case interactors together.
 */
public class AppBuilder {

    private enum Page {
        LOGIN,
        DESIGN_SYSTEM,
        DASHBOARD
    }

    private final JFrame frame = new JFrame("Canopy");
    private final CardLayout cards = new CardLayout();
    private final JPanel pages = new JPanel(cards);

    private final ConfigDataAccessInterface configDataAccess = new JsonConfigDataAccess();
    private final CanvasDataAccessInterface canvasDataAccess = new CanvasDataAccess(configDataAccess);
    private final ViewManagerModel viewManagerModel = new ViewManagerModel();
    private final DashboardViewModel dashboardViewModel = new DashboardViewModel();

    private DashboardView dashboardView;
    private TaskListPanel taskListPanel;
    private TaskDetailPanel taskDetailPanel;
    private CourseSummaryPanel courseSummaryPanel;
    private SettingsPanel settingsPanel;
    private SyncController syncController;
    private LoginController loginController;
    private LoginController settingsController;
    private LoginView loginView;
    private Page currentPage;

    public AppBuilder() {
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.setContentPane(pages);
        frame.setMinimumSize(new Dimension(640, 480));
        Toast.install(frame.getRootPane());

        viewManagerModel.addPropertyChangeListener(evt -> {
            String viewName = (String) evt.getNewValue();
            Runnable navigate = () -> handleViewChange(viewName);
            if (SwingUtilities.isEventDispatchThread()) {
                navigate.run();
            } else {
                SwingUtilities.invokeLater(navigate);
            }
        });
    }

    public AppBuilder addSyncUseCase() {

        SyncCoursesOutputBoundary syncPresenter = new SyncPresenter(dashboardViewModel);
        SyncCoursesInputBoundary syncInteractor = new SyncCoursesInteractor(syncPresenter, canvasDataAccess);
        this.syncController = new SyncController(syncInteractor);
        return this;
    }

    public AppBuilder addLoginView() {
        LoginViewModel loginViewModel = new LoginViewModel();
        LoginOutputBoundary loginPresenter = new LoginPresenter(loginViewModel, viewManagerModel);
        LoginInputBoundary loginInteractor = new LoginInteractor(loginPresenter, configDataAccess, canvasDataAccess);
        this.loginController = new LoginController(loginInteractor);

        loginView = new LoginView(
                loginViewModel,
                this.loginController,
                () -> showPage(Page.DESIGN_SYSTEM)
        );
        pages.add(loginView, Page.LOGIN.name());
        return this;
    }

    public AppBuilder addDesignSystemView() {
        DesignSystemView designView = new DesignSystemView(() -> showPage(Page.LOGIN));
        pages.add(designView, Page.DESIGN_SYSTEM.name());
        return this;
    }

    public AppBuilder addDashboardView() {
        if (syncController == null) {
            addSyncUseCase();
        }

        List<String> initialCourses = List.of("CSC207", "MAT223");

        courseSummaryPanel = new CourseSummaryPanel(courseCode -> dashboardView.selectCourse(courseCode));
        settingsPanel = buildSettingsPanel();
        taskDetailPanel = new TaskDetailPanel(
                (task, completed) -> Toast.info((completed ? "Completed: " : "Reopened: ") + task.title()),
                task -> Toast.info("Deleted: " + task.title())
        );
        taskListPanel = new TaskListPanel(
                dashboardViewModel,
                this::onTaskSelected,
                (task, completed) -> Toast.info((completed ? "Completed: " : "Reopened: ") + task.title()),
                () -> openAddTaskDialog(initialCourses)
        );

        HomePanel homePanel = new HomePanel(taskListPanel::getTasks, () -> openAddTaskDialog(initialCourses), this::openTaskFromHome);
        dashboardView = new DashboardView(
                dashboardViewModel,
                this::applyFilter,
                this::startSync,
                () -> System.out.println("Course Summary opened"),
                taskListPanel,
                taskDetailPanel,
                courseSummaryPanel,
                settingsPanel,
                homePanel
        );

        PreviewDataSeeder.seed(dashboardViewModel, taskListPanel, courseSummaryPanel, initialCourses);
        pages.add(dashboardView, Page.DASHBOARD.name());
        return this;
    }

    private void applyFilter(TaskFilter filter) {
        LocalDateTime now = LocalDateTime.now();
        taskListPanel.setViewFilter(t -> {
            boolean done = t.completed() || t.submitted();
            return switch (filter.kind()) {
                case TODO -> !done;
                case ALL -> true;
                case UPCOMING -> !done && t.dueAt() != null && t.dueAt().isAfter(now);
                case OVERDUE -> !done && t.dueAt() != null && t.dueAt().isBefore(now);
                case COMPLETED -> done;
                case PERSONAL -> t.courseCode() == null;
                case COURSE -> t.courseCode() != null && t.courseCode().equals(filter.courseCode());
            };
        });
    }

    private void openTaskFromHome(TaskRowData task) {
        dashboardView.openTasks();
        taskListPanel.selectTask(task.id());
        onTaskSelected(task);
    }

    public JFrame build() {
        if (currentPage == null) {
            showPage(Page.LOGIN);
        }
        if (loginController != null) {
            loginView.runInBackground(loginController::attemptAutoLogin);
        }
        return frame;
    }

    private void handleViewChange(String viewName) {
        if ("dashboard".equals(viewName)) {
            Configuration saved = configDataAccess.loadConfig();
            if (saved.getCanvasDomain() != null && !saved.getCanvasDomain().isBlank()) {
                if (settingsPanel != null) {
                    settingsPanel.setConnectionInfo(saved.getCanvasDomain(), saved.getApiKey());
                }
                Toast.success("Connected to " + saved.getCanvasDomain());
            }
            showPage(Page.DASHBOARD);
        } else if (LoginViewModel.VIEW_NAME.equals(viewName)) {
            showPage(Page.LOGIN);
        }
    }

    private SettingsPanel buildSettingsPanel() {
        SettingsViewModel settingsViewModel = new SettingsViewModel();
        settingsController = new LoginController(new LoginInteractor(
                new SettingsPresenter(settingsViewModel, dashboardViewModel), configDataAccess, canvasDataAccess));
        settingsViewModel.addPropertyChangeListener(evt -> {
            if (settingsViewModel.getState()) {
                SwingUtilities.invokeLater(this::showSavedCredentials);
            }
        });

        SettingsPanel panel = new SettingsPanel(
                this::handleSaveCredentials,
                this::handleLogout
        );
        loadSavedConfig().ifPresent(cfg ->
                panel.setConnectionInfo(cfg.getCanvasDomain(), cfg.getApiKey())
        );
        return panel;
    }

    private void handleSaveCredentials(String domain, String apiKey) {
        if (domain.isBlank() || apiKey.isBlank()) {
            dashboardViewModel.setErrorMessage("Enter your Canvas URL and API key.");
            return;
        }
        settingsPanel.setSaving(true);
        BackgroundTask.run(
                () -> settingsController.execute(domain, apiKey),
                () -> settingsPanel.setSaving(false),
                failure -> dashboardViewModel.setErrorMessage(
                        "Couldn't save Canvas credentials: " + failure.getMessage()));
    }

    private void showSavedCredentials() {
        loadSavedConfig().ifPresent(cfg ->
                settingsPanel.setConnectionInfo(cfg.getCanvasDomain(), cfg.getApiKey()));
        Toast.success("Saved Canvas credentials.");
    }

    private void startSync() {
        BackgroundTask.run(
                syncController::onSyncClicked,
                () -> { },
                failure -> {
                    dashboardViewModel.setSyncing(false);
                    dashboardViewModel.setErrorMessage("Couldn't sync with Canvas: " + failure.getMessage());
                });
    }

    private void handleLogout() {
        configDataAccess.clearConfig();
        if (settingsPanel != null) {
            settingsPanel.setConnectionInfo("", "");
        }
        Toast.info("Logged out.");
        showPage(Page.LOGIN);
    }

    private Optional<Configuration> loadSavedConfig() {
        Configuration saved = configDataAccess.loadConfig();
        if (saved == null || saved.getCanvasDomain() == null || saved.getCanvasDomain().isBlank()) {
            return Optional.empty();
        }
        return Optional.of(saved);
    }

    private void onTaskSelected(TaskRowData selected) {
        taskDetailPanel.setTask(TaskDetailData.from(selected));
    }

    private void openAddTaskDialog(List<String> courses) {
        new AddTaskDialog(taskListPanel, courses, newTask ->
                Toast.success("Added task: " + newTask.title())
        ).setVisible(true);
    }

    private void showPage(Page page) {
        if (page == currentPage) {
            return;
        }
        currentPage = page;
        cards.show(pages, page.name());
        if (page == Page.DASHBOARD) {
            frame.setMinimumSize(new Dimension(960, 620));
            frame.setSize(1280, 820);
        } else {
            frame.setExtendedState(JFrame.NORMAL);
            frame.setMinimumSize(new Dimension(640, 480));
            frame.setSize(960, 680);
        }
        frame.setLocationRelativeTo(null);
    }
}
