package csc207.g2.app;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import csc207.g2.adapters.dashboard.DashboardViewModel;
import csc207.g2.adapters.login.LoginController;
import csc207.g2.adapters.login.LoginPresenter;
import csc207.g2.adapters.login.LoginViewModel;
import csc207.g2.adapters.sync.SyncController;
import csc207.g2.adapters.sync.SyncPresenter;
import csc207.g2.entities.Configuration;
import csc207.g2.framework.components.Toast;
import csc207.g2.framework.dashboard.CourseSummaryPanel;
import csc207.g2.framework.dashboard.DashboardView;
import csc207.g2.framework.dashboard.SettingsPanel;
import csc207.g2.framework.design.DesignSystemView;
import csc207.g2.framework.login.LoginView;
import csc207.g2.framework.tasks.AddTaskDialog;
import csc207.g2.framework.tasks.TaskDetailPanel;
import csc207.g2.framework.tasks.TaskListPanel;
import csc207.g2.usecase.login.LoginInputBoundary;
import csc207.g2.usecase.login.LoginInteractor;
import csc207.g2.usecase.login.LoginOutputBoundary;
import csc207.g2.usecase.sync.SyncCoursesInputBoundary;
import csc207.g2.usecase.sync.SyncCoursesInteractor;
import csc207.g2.usecase.sync.SyncCoursesOutputBoundary;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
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

    private static final Path CONFIG_FILE = Path.of("config.json");

    private final JFrame frame = new JFrame("Canopy");
    private final CardLayout cards = new CardLayout();
    private final JPanel pages = new JPanel(cards);

    private final DashboardViewModel dashboardViewModel = new DashboardViewModel();

    private DashboardView dashboardView;
    private TaskListPanel taskListPanel;
    private TaskDetailPanel taskDetailPanel;
    private CourseSummaryPanel courseSummaryPanel;
    private SettingsPanel settingsPanel;
    private SyncController syncController;

    public AppBuilder() {
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.setContentPane(pages);
        frame.setMinimumSize(new Dimension(640, 480));
        Toast.install(frame.getRootPane());
    }

    public AppBuilder addSyncUseCase() {
        SyncCoursesOutputBoundary syncPresenter = new SyncPresenter(dashboardViewModel);
        SyncCoursesInputBoundary syncInteractor = new SyncCoursesInteractor(syncPresenter);
        this.syncController = new SyncController(syncInteractor);
        return this;
    }

    public AppBuilder addLoginView() {
        LoginViewModel loginViewModel = new LoginViewModel();
        LoginOutputBoundary loginPresenter = new LoginPresenter(loginViewModel, () -> {
            String domain = loginViewModel.getLoggedInDomain();
            if (domain != null && !domain.isBlank()) {
                Toast.success("Connected to " + domain);
            }
            showPage(Page.DASHBOARD);
        });
        LoginInputBoundary loginInteractor = new LoginInteractor(loginPresenter);
        LoginController loginController = new LoginController(loginInteractor);

        LoginView loginView = new LoginView(
                loginController,
                loginViewModel,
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
                this::onTaskSelected,
                (task, completed) -> Toast.info((completed ? "Completed: " : "Reopened: ") + task.title()),
                () -> openAddTaskDialog(initialCourses)
        );

        dashboardView = new DashboardView(
                dashboardViewModel,
                filter -> System.out.println("Filter: " + filter),
                syncController::onSyncClicked,
                () -> System.out.println("Course Summary opened"),
                taskListPanel,
                taskDetailPanel,
                courseSummaryPanel,
                settingsPanel
        );

        PreviewDataSeeder.seed(dashboardViewModel, taskListPanel, courseSummaryPanel, initialCourses);
        pages.add(dashboardView, Page.DASHBOARD.name());
        return this;
    }

    public JFrame build() {
        showPage(Page.LOGIN);
        return frame;
    }

    private SettingsPanel buildSettingsPanel() {
        SettingsPanel panel = new SettingsPanel(
                (domain, apiKey) -> handleSaveCredentials(domain, apiKey, null),
                this::handleLogout
        );
        loadSavedConfig().ifPresent(cfg ->
                panel.setConnectionInfo(cfg.getCanvasDomain(), cfg.getApiKey())
        );
        return panel;
    }

    private void handleSaveCredentials(String domain, String apiKey, Runnable onSuccess) {
        if (domain.isBlank() || apiKey.isBlank()) {
            dashboardViewModel.setErrorMessage("Enter your Canvas URL and API key.");
            return;
        }

        Configuration config = new Configuration();
        config.setCanvasDomain(domain);
        config.setApiKey(apiKey);

        try {
            Files.writeString(CONFIG_FILE, new GsonBuilder().setPrettyPrinting().create().toJson(config));
            if (settingsPanel != null) {
                settingsPanel.setConnectionInfo(domain, apiKey);
            }
            Toast.success("Saved to " + CONFIG_FILE.getFileName());
            if (onSuccess != null) {
                onSuccess.run();
            }
        } catch (IOException e) {
            dashboardViewModel.setErrorMessage("Couldn't save " + CONFIG_FILE + ": " + e.getMessage());
        }
    }

    private void handleLogout() {
        try {
            Files.deleteIfExists(CONFIG_FILE);
        } catch (IOException e) {
            dashboardViewModel.setErrorMessage("Couldn't clear " + CONFIG_FILE + ": " + e.getMessage());
            return;
        }
        if (settingsPanel != null) {
            settingsPanel.setConnectionInfo("", "");
        }
        Toast.info("Logged out.");
        showPage(Page.LOGIN);
    }

    private Optional<Configuration> loadSavedConfig() {
        if (!Files.exists(CONFIG_FILE)) {
            return Optional.empty();
        }
        try {
            return Optional.ofNullable(new Gson().fromJson(Files.readString(CONFIG_FILE), Configuration.class));
        } catch (IOException e) {
            return Optional.empty();
        }
    }

    private void onTaskSelected(TaskListPanel.TaskRowData selected) {
        boolean isCanvasTask = selected.courseCode() != null;
        taskDetailPanel.setTask(new TaskDetailPanel.TaskDetailData(
                selected.id(),
                isCanvasTask,
                selected.title(),
                selected.courseCode(),
                selected.dueAt(),
                isCanvasTask ? 100.0 : null,
                selected.weightPercent(),
                selected.submitted(),
                selected.completed(),
                isCanvasTask
                        ? "<p>Complete the implementation and push your changes before the deadline.</p>"
                        : "Personal task item.",
                isCanvasTask ? "https://q.utoronto.ca" : null
        ));
    }

    private void openAddTaskDialog(List<String> courses) {
        new AddTaskDialog(taskListPanel, courses, newTask ->
                Toast.success("Added task: " + newTask.title())
        ).setVisible(true);
    }

    private void showPage(Page page) {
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