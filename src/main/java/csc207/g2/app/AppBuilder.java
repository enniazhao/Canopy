package csc207.g2.app;

import csc207.g2.adapters.ViewManagerModel;
import csc207.g2.adapters.ai.AddBreakdownTasksController;
import csc207.g2.adapters.ai.AddBreakdownTasksPresenter;
import csc207.g2.adapters.ai.AiBreakdownViewModel;
import csc207.g2.adapters.ai.GenerateBreakdownController;
import csc207.g2.adapters.ai.GenerateBreakdownPresenter;
import csc207.g2.adapters.dashboard.DashboardViewModel;
import csc207.g2.adapters.login.LoginController;
import csc207.g2.adapters.login.LoginPresenter;
import csc207.g2.adapters.login.LoginViewModel;
import csc207.g2.adapters.search.SearchTasksController;
import csc207.g2.adapters.search.SearchTasksPresenter;
import csc207.g2.adapters.search.TaskListViewModel;
import csc207.g2.adapters.logout.LogoutController;
import csc207.g2.adapters.logout.LogoutPresenter;
import csc207.g2.adapters.pomodoro.PomodoroController;
import csc207.g2.adapters.pomodoro.PomodoroPresenter;
import csc207.g2.adapters.pomodoro.PomodoroViewModel;
import csc207.g2.adapters.settings.SettingsPresenter;
import csc207.g2.adapters.settings.SettingsViewModel;
import csc207.g2.adapters.settings.UpdateAiSettingsController;
import csc207.g2.adapters.settings.UpdateAiSettingsPresenter;
import csc207.g2.adapters.settings.UpdateOverdueLimitController;
import csc207.g2.adapters.settings.UpdateOverdueLimitPresenter;
import csc207.g2.adapters.settings.UpdateTextSizeController;
import csc207.g2.adapters.settings.UpdateTextSizePresenter;
import csc207.g2.adapters.summary.SummarizeTasksController;
import csc207.g2.adapters.summary.SummarizeTasksPresenter;
import csc207.g2.adapters.sync.LoadCachedCoursesController;
import csc207.g2.adapters.sync.SyncController;
import csc207.g2.adapters.sync.SyncPresenter;
import csc207.g2.adapters.tasks.AddCustomTaskController;
import csc207.g2.adapters.tasks.AddCustomTaskPresenter;
import csc207.g2.adapters.tasks.AddTaskViewModel;
import csc207.g2.adapters.tasks.DeleteCustomTaskController;
import csc207.g2.adapters.tasks.DeleteCustomTaskPresenter;
import csc207.g2.adapters.tasks.LoadCustomTasksController;
import csc207.g2.adapters.tasks.LoadCustomTasksPresenter;
import csc207.g2.adapters.tasks.TaskDetailData;
import csc207.g2.adapters.tasks.TaskRowData;
import csc207.g2.adapters.tasks.ToggleCompletionController;
import csc207.g2.adapters.tasks.ToggleCompletionPresenter;
import csc207.g2.framework.canvas.CanvasDataAccess;
import csc207.g2.framework.components.Toast;
import csc207.g2.framework.dashboard.CourseSummaryPanel;
import csc207.g2.framework.dashboard.DashboardView;
import csc207.g2.framework.dashboard.HomePanel;
import csc207.g2.framework.dashboard.NotepadPanel;
import csc207.g2.framework.dashboard.SettingsPanel;
import csc207.g2.framework.design.DesignSystemView;
import csc207.g2.framework.design.Theme;
import csc207.g2.framework.llm.OpenRouterLlmAdapter;
import csc207.g2.framework.login.LoginView;
import csc207.g2.framework.pomodoro.FloatingPomodoroWindow;
import csc207.g2.framework.pomodoro.SwingPomodoroTicker;
import csc207.g2.framework.storage.JsonConfigDataAccess;
import csc207.g2.framework.storage.JsonCourseCacheDataAccess;
import csc207.g2.framework.storage.JsonLocalTaskDataAccess;
import csc207.g2.framework.tasks.AddTaskDialog;
import csc207.g2.framework.tasks.AiBreakdownDialog;
import csc207.g2.framework.tasks.TaskDetailPanel;
import csc207.g2.framework.tasks.TaskListPanel;
import csc207.g2.framework.tasks.WeeklyCalendarPanel;
import csc207.g2.usecase.ai.AddBreakdownTasksInteractor;
import csc207.g2.usecase.ai.GenerateBreakdownInteractor;
import csc207.g2.usecase.ai.LlmServiceInterface;
import csc207.g2.usecase.login.LoginInputBoundary;
import csc207.g2.usecase.login.LoginInteractor;
import csc207.g2.usecase.login.LoginOutputBoundary;
import csc207.g2.usecase.logout.LogoutInteractor;
import csc207.g2.usecase.pomodoro.PomodoroInputBoundary;
import csc207.g2.usecase.pomodoro.PomodoroInteractor;
import csc207.g2.usecase.search.SearchTasksInteractor;
import csc207.g2.usecase.settings.UpdateAiSettingsInteractor;
import csc207.g2.usecase.settings.UpdateOverdueLimitInteractor;
import csc207.g2.usecase.settings.UpdateTextSizeInteractor;
import csc207.g2.usecase.summary.SummarizeTasksInteractor;
import csc207.g2.usecase.sync.LoadCachedCoursesInteractor;
import csc207.g2.usecase.sync.SyncCoursesInputBoundary;
import csc207.g2.usecase.sync.SyncCoursesInteractor;
import csc207.g2.usecase.tasks.AddCustomTaskInteractor;
import csc207.g2.usecase.tasks.DeleteCustomTaskInteractor;
import csc207.g2.usecase.tasks.LoadCustomTasksInteractor;
import csc207.g2.usecase.tasks.LocalTaskDataAccessInterface;
import csc207.g2.usecase.tasks.ToggleCompletionInteractor;
import csc207.g2.adapters.tasks.SetCustomDueDateController;
import csc207.g2.adapters.tasks.SetCustomDueDatePresenter;
import csc207.g2.usecase.tasks.SetCustomDueDateInteractor;
import csc207.g2.adapters.notepad.DeleteNoteController;
import csc207.g2.adapters.notepad.DeleteNotePresenter;
import csc207.g2.adapters.notepad.LoadNotesController;
import csc207.g2.adapters.notepad.LoadNotesPresenter;
import csc207.g2.adapters.notepad.NotepadViewModel;
import csc207.g2.adapters.notepad.SaveNotesController;
import csc207.g2.adapters.notepad.SaveNotesPresenter;
import csc207.g2.usecase.notepad.DeleteNoteInteractor;
import csc207.g2.usecase.notepad.LoadNotesInteractor;
import csc207.g2.usecase.notepad.SaveNotesInteractor;
import csc207.g2.adapters.notepad.SearchNotesController;
import csc207.g2.adapters.notepad.SearchNotesPresenter;
import csc207.g2.usecase.notepad.SearchNotesInteractor;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.time.Clock;


import csc207.g2.framework.storage.JsonNotepadDataAccess;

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

    private final JsonConfigDataAccess configDataAccess = new JsonConfigDataAccess();
    private final CanvasDataAccess canvasDataAccess = new CanvasDataAccess(configDataAccess);
    private final LocalTaskDataAccessInterface localTaskDataAccess = new JsonLocalTaskDataAccess();
    private final JsonCourseCacheDataAccess courseCacheDataAccess = new JsonCourseCacheDataAccess();
    private final ViewManagerModel viewManagerModel = new ViewManagerModel();
    private final DashboardViewModel dashboardViewModel = new DashboardViewModel();
    private final SettingsViewModel settingsViewModel = new SettingsViewModel();
    private final UpdateTextSizeController textSizeController = new UpdateTextSizeController(
            new UpdateTextSizeInteractor(new UpdateTextSizePresenter(settingsViewModel), configDataAccess));
    private final UpdateAiSettingsController aiSettingsController = new UpdateAiSettingsController(
            new UpdateAiSettingsInteractor(new UpdateAiSettingsPresenter(settingsViewModel), configDataAccess));

    private DashboardView dashboardView;
    private TaskListPanel taskListPanel;
    private TaskDetailPanel taskDetailPanel;
    private WeeklyCalendarPanel weeklyCalendarPanel;
    private CourseSummaryPanel courseSummaryPanel;
    private SyncController syncController;
    private LoadCachedCoursesController loadCachedCoursesController;
    private PomodoroController pomodoroController;
    private FloatingPomodoroWindow pomodoroWindow;
    private LoginController loginController;
    private LoginView loginView;
    private Page currentPage;

    public AppBuilder() {
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.setContentPane(pages);
        frame.setMinimumSize(new Dimension(640, 480));
        Toast.install(frame.getRootPane());

        // Use the saved text size before any view is built, then follow changes made in Settings.
        settingsViewModel.addPropertyChangeListener(evt -> applyTextSize());
        textSizeController.loadSaved();
        aiSettingsController.loadSaved();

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

        SyncPresenter syncPresenter = new SyncPresenter(dashboardViewModel);
        SyncCoursesInputBoundary syncInteractor = new SyncCoursesInteractor(syncPresenter,
                canvasDataAccess, localTaskDataAccess, courseCacheDataAccess);
        this.syncController = new SyncController(syncInteractor);
        this.loadCachedCoursesController = new LoadCachedCoursesController(new LoadCachedCoursesInteractor(
                syncPresenter, courseCacheDataAccess, localTaskDataAccess));
        return this;
    }

    public AppBuilder addLoginView() {
        LoginViewModel loginViewModel = new LoginViewModel();
        LoginOutputBoundary loginPresenter = new LoginPresenter(
                loginViewModel, viewManagerModel, settingsViewModel, dashboardViewModel);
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

        courseSummaryPanel = new CourseSummaryPanel(dashboardViewModel,
                courseCode -> dashboardView.selectCourse(courseCode));
        final SettingsPanel settingsPanel = buildSettingsPanel();

        ToggleCompletionController toggleController = new ToggleCompletionController(new ToggleCompletionInteractor(
                new ToggleCompletionPresenter(dashboardViewModel), localTaskDataAccess));
        final SetCustomDueDateController dueDateController = new SetCustomDueDateController(
                new SetCustomDueDateInteractor(new SetCustomDueDatePresenter(dashboardViewModel), localTaskDataAccess));
        DeleteCustomTaskController deleteController = new DeleteCustomTaskController(new DeleteCustomTaskInteractor(
                new DeleteCustomTaskPresenter(dashboardViewModel), localTaskDataAccess));
        AddTaskViewModel addTaskViewModel = new AddTaskViewModel();
        final AddCustomTaskController addController = new AddCustomTaskController(new AddCustomTaskInteractor(
                new AddCustomTaskPresenter(addTaskViewModel, dashboardViewModel), localTaskDataAccess),
                dashboardViewModel);

        PomodoroViewModel pomodoroViewModel = new PomodoroViewModel();
        PomodoroInputBoundary pomodoroInteractor = new PomodoroInteractor(
                new SwingPomodoroTicker(),
                new PomodoroPresenter(pomodoroViewModel));
        pomodoroController = new PomodoroController(pomodoroInteractor);
        pomodoroWindow = new FloatingPomodoroWindow(frame, pomodoroViewModel, pomodoroController);

        taskDetailPanel = new TaskDetailPanel(
                dashboardViewModel,
                (task, completed) -> toggleController.execute(task.id(), task.isCanvasAssignment()),
                task -> {
                    deleteController.execute(task.id());
                    boolean stillPresent = dashboardViewModel.getTaskRows().stream()
                            .anyMatch(row -> row.id().equals(task.id()));
                    if (!stillPresent) {
                        pomodoroController.clearTaskIfDeleted(task.id());
                    }
                },
                pomodoroViewModel,
                task -> pomodoroController.focusTask(task.id(), task.title(), task.courseCode())
        );
        taskDetailPanel.setReopenHandler(task -> toggleController.reopenCanvasAssignment(task.id()));
        taskDetailPanel.setDueDateHandler((task, date) ->
                dueDateController.execute(task.id(), task.isCanvasAssignment(), date));
        LlmServiceInterface llmService = OpenRouterLlmAdapter.withDefaultStrategies(configDataAccess);
        taskDetailPanel.setAiBreakdownHandler(task -> openAiBreakdownDialog(task, llmService));
        TaskListViewModel taskListViewModel = new TaskListViewModel();
        SearchTasksController searchController = new SearchTasksController(new SearchTasksInteractor(
                new SearchTasksPresenter(taskListViewModel, dashboardViewModel), Clock.systemDefaultZone()),
                dashboardViewModel);
        SummarizeTasksController summaryController = new SummarizeTasksController(new SummarizeTasksInteractor(
                new SummarizeTasksPresenter(dashboardViewModel), Clock.systemDefaultZone()), dashboardViewModel);
        summaryController.setHiddenCourse(code -> dashboardView.isArchived(code));
        Runnable addTask = () -> new AddTaskDialog(taskListPanel, dashboardViewModel.getCourses(),
                addController, addTaskViewModel).setVisible(true);
        taskListPanel = new TaskListPanel(
                dashboardViewModel,
                taskListViewModel,
                searchController,
                this::onTaskSelected,
                (task, completed) -> {
                    if (!completed && task.canvasAssignment() && (task.submitted() || task.graded())) {
                        // Undoing a checkmark needs an override only when Canvas still reports the task as done.
                        toggleController.reopenCanvasAssignment(task.id());
                    } else {
                        toggleController.execute(task.id(), task.canvasAssignment());
                    }
                },
                addTask
        );
        weeklyCalendarPanel = new WeeklyCalendarPanel(Clock.systemDefaultZone(), dashboardViewModel::getTaskRows,
                task -> {
                    taskListPanel.selectTask(task.id());
                    onTaskSelected(task);
                });

        HomePanel homePanel = new HomePanel(
                dashboardViewModel::getTaskRows,
                dashboardViewModel::getOverdueCutoff,
                addTask,
                this::openTaskFromHome);
        dashboardViewModel.addPropertyChangeListener(evt -> {
            if (DashboardViewModel.STATE_CHANGED.equals(evt.getPropertyName())) {
                SwingUtilities.invokeLater(() -> {
                    homePanel.refresh();
                    homePanel.setSyncing(dashboardViewModel.isSyncing());
                });
            }
        });

        homePanel.setOnOpenCourse(code -> dashboardView.selectCourse(code));
        homePanel.setCourseCodes(dashboardViewModel::getCourses);
        dashboardViewModel.addPropertyChangeListener(evt -> {
            if (DashboardViewModel.SYNCED_CHANGED.equals(evt.getPropertyName())) {
                SwingUtilities.invokeLater(() -> homePanel.setLastSynced(dashboardViewModel.getLastSynced()));
            }
        });

        NotepadViewModel notepadViewModel = new NotepadViewModel();
        JsonNotepadDataAccess notepadStorage = new JsonNotepadDataAccess();
        SearchNotesController searchNotesController = new SearchNotesController(
                new SearchNotesInteractor(new SearchNotesPresenter(notepadViewModel)));
        NotepadPanel notepadPanel = new NotepadPanel(
                notepadViewModel,
                new LoadNotesController(new LoadNotesInteractor(
                        new LoadNotesPresenter(notepadViewModel), notepadStorage)),
                new SaveNotesController(new SaveNotesInteractor(
                        new SaveNotesPresenter(notepadViewModel), notepadStorage, Clock.systemDefaultZone())),
                new DeleteNoteController(new DeleteNoteInteractor(
                        new DeleteNotePresenter(notepadViewModel), notepadStorage)),
                searchNotesController,
                dashboardViewModel::getCourses);
        dashboardView = new DashboardView(
                dashboardViewModel,
                taskListPanel::setViewFilter,
                syncController::onSyncClicked,
                () -> {},
                taskListPanel,
                taskDetailPanel,
                courseSummaryPanel,
                settingsPanel,
                homePanel,
                weeklyCalendarPanel,
                summaryController::execute,
                notepadPanel,
                null
        );

        new LoadCustomTasksController(new LoadCustomTasksInteractor(
                new LoadCustomTasksPresenter(dashboardViewModel), localTaskDataAccess)).execute();
        pages.add(dashboardView, Page.DASHBOARD.name());
        return this;
    }

    /**
     * Opens the AI breakdown dialog with its own view model, presenters and controllers. Each dialog gets
     * fresh ones so a slow reply from a dialog that was already closed can't show up in a later dialog.
     */
    private void openAiBreakdownDialog(TaskDetailData task, LlmServiceInterface llmService) {
        AiBreakdownViewModel aiBreakdownViewModel = new AiBreakdownViewModel();
        GenerateBreakdownController generateBreakdownController = new GenerateBreakdownController(
                new GenerateBreakdownInteractor(
                        new GenerateBreakdownPresenter(aiBreakdownViewModel), llmService, configDataAccess));
        AddBreakdownTasksController addBreakdownTasksController = new AddBreakdownTasksController(
                new AddBreakdownTasksInteractor(
                        new AddBreakdownTasksPresenter(aiBreakdownViewModel, dashboardViewModel), localTaskDataAccess),
                dashboardViewModel);
        new AiBreakdownDialog(taskDetailPanel, task, aiBreakdownViewModel,
                generateBreakdownController, addBreakdownTasksController).setVisible(true);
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
            showPage(Page.DASHBOARD);
            // Every login, manual or from saved config, lands here: show what the last sync saved,
            // then replace it with fresh Canvas data.
            if (dashboardView != null) {
                loadCachedCoursesController.execute();
                dashboardView.startSync();
            }
        } else if (LoginViewModel.VIEW_NAME.equals(viewName)) {
            if (pomodoroController != null) {
                pomodoroController.stopAndClear();
            }
            showPage(Page.LOGIN);
        }
    }

    private SettingsPanel buildSettingsPanel() {
        LoginController saveController = new LoginController(new LoginInteractor(
                new SettingsPresenter(settingsViewModel), configDataAccess, canvasDataAccess));
        UpdateOverdueLimitController overdueLimitController = new UpdateOverdueLimitController(
                new UpdateOverdueLimitInteractor(
                        new UpdateOverdueLimitPresenter(settingsViewModel, dashboardViewModel), configDataAccess));
        LogoutController logoutController = new LogoutController(new LogoutInteractor(
                new LogoutPresenter(settingsViewModel, viewManagerModel, dashboardViewModel),
                configDataAccess, courseCacheDataAccess));
        return new SettingsPanel(settingsViewModel, saveController, overdueLimitController, textSizeController,
                aiSettingsController, logoutController);
    }

    private void applyTextSize() {
        int offset = settingsViewModel.getState().effectiveTextSize().getPointOffset();
        if (SwingUtilities.isEventDispatchThread()) {
            Theme.setFontSizeOffset(offset);
        } else {
            SwingUtilities.invokeLater(() -> Theme.setFontSizeOffset(offset));
        }
    }

    private void onTaskSelected(TaskRowData selected) {
        taskDetailPanel.setTask(TaskDetailData.from(selected));
        weeklyCalendarPanel.selectTask(selected.id());
        if (pomodoroController != null) {
            pomodoroController.followSelectedTask(selected.id(), selected.title(), selected.courseCode());
        }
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
        if (pomodoroWindow != null) {
            if (page == Page.DASHBOARD) {
                pomodoroWindow.showFloating();
            } else {
                pomodoroWindow.hideFloating();
            }
        }
    }
}
