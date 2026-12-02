package csc207.g2.adapters.courses;

import csc207.g2.adapters.coursesummary.CourseCardData;
import csc207.g2.adapters.dashboard.DashboardViewModel;
import csc207.g2.adapters.dashboard.TaskFilter;
import csc207.g2.adapters.dashboard.TaskFilter.Kind;
import csc207.g2.adapters.search.SearchTasksController;
import csc207.g2.adapters.search.SearchTasksPresenter;
import csc207.g2.adapters.search.SortOption;
import csc207.g2.adapters.search.TaskListViewModel;
import csc207.g2.adapters.summary.SummarizeTasksController;
import csc207.g2.adapters.summary.SummarizeTasksPresenter;
import csc207.g2.adapters.sync.SyncPresenter;
import csc207.g2.adapters.tasks.TaskRowData;
import csc207.g2.usecase.courses.SetCourseHiddenInteractor;
import csc207.g2.usecase.search.SearchTasksInteractor;
import csc207.g2.usecase.summary.SummarizeTasksInteractor;
import csc207.g2.usecase.sync.SyncCoursesOutputData;
import csc207.g2.usecase.sync.SyncedAssignment;
import csc207.g2.usecase.sync.SyncedCourse;
import csc207.g2.usecase.sync.SyncedGroup;
import csc207.g2.usecase.tasks.InMemoryLocalTasks;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Hiding a course from the sidebar, through to the task list and the sidebar counts. */
class SetCourseHiddenTest {

    private final DashboardViewModel viewModel = new DashboardViewModel();
    private final TaskListViewModel taskList = new TaskListViewModel();
    private final InMemoryLocalTasks storage = new InMemoryLocalTasks();
    private final SetCourseHiddenController hide = new SetCourseHiddenController(
            new SetCourseHiddenInteractor(new SetCourseHiddenPresenter(viewModel), storage), viewModel);
    private final SummarizeTasksController summary = new SummarizeTasksController(
            new SummarizeTasksInteractor(new SummarizeTasksPresenter(viewModel), Clock.systemUTC()), viewModel);
    private final SearchTasksController search = new SearchTasksController(
            new SearchTasksInteractor(new SearchTasksPresenter(taskList, viewModel), Clock.systemUTC()), viewModel);

    @Test
    void aHiddenCourseCantBeViewedUntilItIsShownAgain() {
        new SyncPresenter(viewModel).prepareSuccessView(new SyncCoursesOutputData(
                List.of(course(1, "CSC207", 10, "Lab 1"), course(2, "MAT223", 20, "PS1")), List.of()));

        hide.execute("CSC207", true);
        summary.execute();

        assertEquals(Set.of("CSC207"), viewModel.getHiddenCourses());
        assertEquals(Set.of(1), storage.loadLocalData().getHiddenCourseIds());
        assertEquals(1, viewModel.getCounts().get(Kind.TODO));
        assertEquals(List.of("PS1"), titles(TaskFilter.of(Kind.TODO)));
        assertEquals(List.of(), titles(new TaskFilter(Kind.COURSE, "CSC207")));
        assertEquals(List.of("MAT223"), summaryCourses());

        hide.execute("CSC207", false);
        summary.execute();

        assertEquals(Set.of(), viewModel.getHiddenCourses());
        assertEquals(2, viewModel.getCounts().get(Kind.TODO));
        assertEquals(List.of("Lab 1", "PS1"), titles(TaskFilter.of(Kind.TODO)));
        assertEquals(List.of("Lab 1"), titles(new TaskFilter(Kind.COURSE, "CSC207")));
        assertEquals(List.of("CSC207", "MAT223"), summaryCourses());
    }

    private List<String> summaryCourses() {
        return viewModel.getCourseCards().stream().map(CourseCardData::code).toList();
    }

    private List<String> titles(TaskFilter filter) {
        search.execute("", SortOption.NAME, filter);
        return taskList.getState().rows().stream().map(TaskRowData::title).toList();
    }

    private static SyncedCourse course(int id, String code, int assignmentId, String assignment) {
        return new SyncedCourse(id, code, code, true, false, List.of(new SyncedGroup("Work", 10,
                List.of(new SyncedAssignment(assignmentId, assignment, null, null, 5, null, false, false, false)))));
    }
}
