package csc207.g2.usecase.sync;

import csc207.g2.adapters.dashboard.DashboardViewModel;
import csc207.g2.adapters.dashboard.TaskFilter;
import csc207.g2.adapters.search.SearchTasksController;
import csc207.g2.adapters.search.SearchTasksPresenter;
import csc207.g2.adapters.search.SortOption;
import csc207.g2.adapters.search.TaskListViewModel;
import csc207.g2.adapters.sync.SyncPresenter;
import csc207.g2.adapters.tasks.TaskDetailData;
import csc207.g2.adapters.tasks.ToggleCompletionController;
import csc207.g2.adapters.tasks.ToggleCompletionPresenter;
import csc207.g2.entities.Assignment;
import csc207.g2.entities.AssignmentGroup;
import csc207.g2.entities.Course;
import csc207.g2.entities.SubmissionState;
import csc207.g2.framework.storage.JsonLocalTaskDataAccess;
import csc207.g2.framework.tasks.TaskDetailPanel;
import csc207.g2.usecase.search.SearchTasksInteractor;
import csc207.g2.usecase.tasks.ToggleCompletionInteractor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.swing.JButton;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Container;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReopenCanvasAssignmentTest {
    @TempDir
    Path directory;

    @Test
    void movesSubmittedAssignmentToTodoAndPreservesTheChoiceOnSync() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Clock clock = Clock.fixed(Instant.parse("2026-12-03T18:00:00Z"), ZoneOffset.UTC);
            Assignment assignment = new Assignment(42, "Collaborative report", "", 20,
                    "2026-09-30T17:00:00Z", null, 1, 0, SubmissionState.SUBMITTED, null, null);
            CanvasSnapshot snapshot = new CanvasSnapshot(List.of(new Course(1, "WRR300", "Writing")),
                    Map.of(1, List.of(new AssignmentGroup("Reports", null, 20, null, List.of(assignment)))));

            JsonLocalTaskDataAccess storage = new JsonLocalTaskDataAccess(directory.resolve("tasks.json"));
            DashboardViewModel dashboard = new DashboardViewModel();
            SyncPresenter sync = new SyncPresenter(dashboard);
            TaskListViewModel list = new TaskListViewModel();
            SearchTasksController search = new SearchTasksController(
                    new SearchTasksInteractor(new SearchTasksPresenter(list, dashboard), clock), dashboard);
            ToggleCompletionController toggle = new ToggleCompletionController(
                    new ToggleCompletionInteractor(new ToggleCompletionPresenter(dashboard), storage));
            TaskDetailPanel details = new TaskDetailPanel(dashboard, (task, done) -> toggle.execute(task.id(), true),
                    task -> { });
            details.setReopenHandler(task -> toggle.reopenCanvasAssignment(task.id()));

            sync.prepareSuccessView(SyncedCourses.toOutputData(snapshot, storage.loadLocalData()));
            toggle.execute("42", true);
            details.setTask(TaskDetailData.from(dashboard.getTaskRows().getFirst()));
            assertTrue(dashboard.getTaskRows().getFirst().completed());

            button(details, "Move to To Do").doClick();

            assertFalse(dashboard.getTaskRows().getFirst().completed());
            assertTrue(dashboard.getTaskRows().getFirst().submitted());
            search.execute("", SortOption.DUE_DATE, TaskFilter.of(TaskFilter.Kind.TODO));
            assertEquals(List.of("42"), list.getState().rows().stream().map(row -> row.id()).toList());
            search.execute("", SortOption.DUE_DATE, TaskFilter.of(TaskFilter.Kind.COMPLETED));
            assertTrue(list.getState().rows().isEmpty());

            sync.prepareSuccessView(SyncedCourses.toOutputData(snapshot,
                    new JsonLocalTaskDataAccess(directory.resolve("tasks.json")).loadLocalData()));
            search.execute("", SortOption.DUE_DATE, TaskFilter.of(TaskFilter.Kind.TODO));
            assertEquals(1, list.getState().rows().size());
            assertTrue(list.getState().rows().getFirst().submitted());

            button(details, "Mark Complete").doClick();
            search.execute("", SortOption.DUE_DATE, TaskFilter.of(TaskFilter.Kind.TODO));
            assertTrue(list.getState().rows().isEmpty());
            assertTrue(storage.loadLocalData().getReopenedAssignmentIds().isEmpty());
        });
    }

    private static JButton button(Container parent, String text) {
        return components(parent).filter(JButton.class::isInstance).map(JButton.class::cast)
                .filter(button -> text.equals(button.getText())).findFirst().orElseThrow();
    }

    private static Stream<Component> components(Container parent) {
        return Arrays.stream(parent.getComponents()).flatMap(child -> child instanceof Container container
                ? Stream.concat(Stream.of(child), components(container)) : Stream.of(child));
    }
}
