package csc207.g2.adapters.sync;

import csc207.g2.adapters.coursesummary.CourseCardData;
import csc207.g2.adapters.coursesummary.GroupRow;
import csc207.g2.adapters.dashboard.CourseGroup;
import csc207.g2.adapters.dashboard.DashboardViewModel;
import csc207.g2.adapters.dashboard.TaskFilter.Kind;
import csc207.g2.adapters.summary.SummarizeTasksController;
import csc207.g2.adapters.summary.SummarizeTasksPresenter;
import csc207.g2.adapters.tasks.TaskDetailData;
import csc207.g2.adapters.tasks.TaskRowData;
import csc207.g2.usecase.summary.SummarizeTasksInteractor;
import csc207.g2.usecase.sync.CourseStatus;
import csc207.g2.usecase.sync.SyncCoursesOutputData;
import csc207.g2.usecase.sync.SyncedAssignment;
import csc207.g2.usecase.sync.SyncedCourse;
import csc207.g2.usecase.sync.SyncedGroup;
import csc207.g2.usecase.tasks.CustomTaskData;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SyncPresenterTest {

    @Test
    void sidebarAndTaskRowsUseTheSameCourseCode() {
        SyncedAssignment assignment = new SyncedAssignment(10, "Lab 1", null, "<p>Real text</p>", 25,
                "https://canvas.example/courses/1/assignments/10", false, false, true);
        SyncedCourse course = new SyncedCourse(1, "CSC207", "Software Design", true,
                List.of(new SyncedGroup("Labs", 10, List.of(assignment))));
        SyncedCourse unloaded = new SyncedCourse(2, "Course 2", null, false, List.of());
        DashboardViewModel viewModel = new DashboardViewModel();

        new SyncPresenter(viewModel).prepareSuccessView(new SyncCoursesOutputData(List.of(course, unloaded),
                List.of(new CustomTaskData("task-1", "Review notes", "", "2026-12-01", 1, false))));
        new SummarizeTasksController(new SummarizeTasksInteractor(new SummarizeTasksPresenter(viewModel),
                Clock.systemUTC()), viewModel).execute();

        assertEquals(List.of("CSC207", "Course 2"), viewModel.getCourses());
        TaskRowData row = viewModel.getTaskRows().get(0);
        assertEquals("CSC207", row.courseCode());
        assertTrue(row.canvasAssignment());
        assertTrue(row.completed());
        TaskDetailData synced = TaskDetailData.from(row);
        assertEquals("<p>Real text</p>", synced.descriptionOrNotes());
        assertEquals(25.0, synced.pointsPossible());
        assertEquals("https://canvas.example/courses/1/assignments/10", synced.htmlUrl());
        assertEquals(10.0, synced.weightPercent());
        assertEquals(List.of(new CourseCardData("CSC207", "Software Design", 1, 1,
                List.of(new GroupRow("Labs", 10, 1)))), viewModel.getCourseCards());
        TaskRowData custom = viewModel.getTaskRows().get(1);
        assertEquals("CSC207", custom.courseCode());
        assertFalse(custom.canvasAssignment());
        assertEquals(1, viewModel.getCounts().get(Kind.COMPLETED));
        assertEquals(2, viewModel.getCounts().get(Kind.ALL));
        assertEquals("Couldn't load assignments for Course 2", viewModel.getErrorMessage());
    }

    @Test
    void finishedCoursesStartArchivedAndResourceHubsStartInMiscellaneous() {
        DashboardViewModel viewModel = new DashboardViewModel();

        new SyncPresenter(viewModel).prepareCachedView(new SyncCoursesOutputData(List.of(
                new SyncedCourse(1, "CSC207", "Software Design", true, List.of(), CourseStatus.CURRENT),
                new SyncedCourse(2, "CSC148", "Intro to CS", true, List.of(), CourseStatus.CONCLUDED),
                new SyncedCourse(3, "Math Learning Centre", null, true, List.of(), CourseStatus.OUTSIDE_TERMS),
                // Two shells of one course: the current one decides the section.
                new SyncedCourse(4, "MAT224", "Linear Algebra II", true, List.of(), CourseStatus.CONCLUDED),
                new SyncedCourse(5, "MAT224", "Linear Algebra II", true, List.of(), CourseStatus.CURRENT)),
                List.of()));

        assertEquals(Map.of("CSC207", CourseGroup.ACTIVE, "CSC148", CourseGroup.ARCHIVED,
                "Math Learning Centre", CourseGroup.MISC, "MAT224", CourseGroup.ACTIVE),
                viewModel.getDefaultGroups());
    }

    @Test
    void customTaskWithACourseIsNotTreatedAsACanvasAssignment() {
        TaskDetailData detail = TaskDetailData.from(
                new TaskRowData("task-1", "Review notes", "CSC207", null, 0, false, false, false, false, "Chapter 3",
                        null, null));

        assertEquals("Chapter 3", detail.descriptionOrNotes());

        assertFalse(detail.isCanvasAssignment());
        assertEquals(null, detail.htmlUrl());
        assertEquals(null, detail.pointsPossible());
    }

    @Test
    void cachedCoursesAreShownWithoutEndingASyncOrWarning() {
        SyncedCourse course = new SyncedCourse(1, "CSC207", "Software Design", true, List.of(new SyncedGroup("Labs",
                10, List.of(new SyncedAssignment(10, "Lab 1", null, null, 25, null, false, false, false)))));
        SyncedCourse unloaded = new SyncedCourse(2, "Course 2", null, false, List.of());
        DashboardViewModel viewModel = new DashboardViewModel();
        viewModel.setSyncing(true);

        new SyncPresenter(viewModel).prepareCachedView(
                new SyncCoursesOutputData(List.of(course, unloaded), List.of()));

        assertEquals(List.of("CSC207", "Course 2"), viewModel.getCourses());
        assertEquals("Lab 1", viewModel.getTaskRows().get(0).title());
        assertTrue(viewModel.isSyncing());
        assertEquals(null, viewModel.getErrorMessage());
    }

    @Test
    void aCustomDueDateReplacesTheCanvasDateButTheCanvasDateIsKept() {
        SyncedAssignment assignment = new SyncedAssignment(10, "Lab 1", "2026-12-04T23:59:00Z", null, 25,
                null, false, false, false, java.time.LocalDateTime.of(2026, 12, 2, 9, 30));
        SyncedCourse course = new SyncedCourse(1, "CSC207", "Software Design", true,
                List.of(new SyncedGroup("Labs", 10, List.of(assignment))));
        DashboardViewModel viewModel = new DashboardViewModel();

        new SyncPresenter(viewModel, java.time.ZoneOffset.UTC)
                .prepareSuccessView(new SyncCoursesOutputData(List.of(course), List.of()));

        TaskRowData row = viewModel.getTaskRows().get(0);
        assertEquals(java.time.LocalDateTime.of(2026, 12, 2, 9, 30), row.dueAt());
        assertTrue(row.customDate());
        assertEquals(java.time.LocalDateTime.of(2026, 12, 4, 23, 59), row.originalDueAt());
    }

    @Test
    void anAssignmentWithoutACustomDateUsesTheCanvasDate() {
        SyncedAssignment assignment = new SyncedAssignment(10, "Lab 1", "2026-12-04T23:59:00Z", null, 25,
                null, false, false, false);
        SyncedCourse course = new SyncedCourse(1, "CSC207", "Software Design", true,
                List.of(new SyncedGroup("Labs", 10, List.of(assignment))));
        DashboardViewModel viewModel = new DashboardViewModel();

        new SyncPresenter(viewModel, java.time.ZoneOffset.UTC)
                .prepareSuccessView(new SyncCoursesOutputData(List.of(course), List.of()));

        TaskRowData row = viewModel.getTaskRows().get(0);
        assertEquals(java.time.LocalDateTime.of(2026, 12, 4, 23, 59), row.dueAt());
        assertFalse(row.customDate());
    }
}
