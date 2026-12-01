package csc207.g2.usecase.sync;

import csc207.g2.entities.Assignment;
import csc207.g2.entities.AssignmentGroup;
import csc207.g2.entities.Course;
import csc207.g2.entities.CustomTask;
import csc207.g2.entities.LocalTaskData;
import csc207.g2.entities.SubmissionState;
import csc207.g2.usecase.tasks.CustomTaskData;
import csc207.g2.usecase.tasks.InMemoryLocalTasks;
import csc207.g2.usecase.tasks.LocalTaskDataAccessInterface;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SyncCoursesInteractorTest {

    private final FakeSyncCourseOutputBoundary presenter = new FakeSyncCourseOutputBoundary();
    private final FakeSyncCanvasDataAccess canvas = new FakeSyncCanvasDataAccess();
    private final InMemoryLocalTasks localTasks = new InMemoryLocalTasks();
    private final InMemoryCourseCache cache = new InMemoryCourseCache();
    private final SyncCoursesInteractor interactor = new SyncCoursesInteractor(presenter, canvas, localTasks, cache);

    private final Course csc = new Course(1, "CSC207H1F", "Software Design");
    private final Course mat = new Course(2, "MAT223H1F", "Linear Algebra I");

    @Test
    void execute_coursesWithGroups_callsSuccessViewWithEachCoursesGroupsAndAssignments() {
        Assignment lab = assignment(10, "Lab 1");
        lab.setDueDate("2026-12-01T04:59:00Z");
        lab.setDescription("<p>Write the tests</p>");
        lab.setPoints(5f);
        lab.setHtmlUrl("https://canvas.example/courses/1/assignments/10");
        lab.setSubmissionState(SubmissionState.SUBMITTED);
        canvas.courses = List.of(csc, mat);
        canvas.assignmentGroupsByCourseId.put(1, List.of(group("Labs", 20f, lab)));
        canvas.assignmentGroupsByCourseId.put(2, List.of(group("Problem Sets", 40f, assignment(20, "PS1"))));

        interactor.execute();

        assertEquals(List.of("syncStarted", "success"), presenter.calls);
        assertEquals(List.of(1, 2), canvas.requestedCourseIds);
        assertNull(presenter.errorMessage);
        List<SyncedCourse> courses = presenter.outputData.courses();
        assertEquals(new SyncedCourse(1, "CSC207", "Software Design", true, false, List.of(
                new SyncedGroup("Labs", 20, List.of(new SyncedAssignment(10, "Lab 1", "2026-12-01T04:59:00Z",
                        "<p>Write the tests</p>", 5, "https://canvas.example/courses/1/assignments/10",
                        true, false, false))))), courses.get(0));
        assertEquals(new SyncedCourse(2, "MAT223", "Linear Algebra I", true, false, List.of(
                new SyncedGroup("Problem Sets", 40, List.of(new SyncedAssignment(20, "PS1", null,
                        null, 0, null, false, false, false))))), courses.get(1));
        assertEquals(2, courses.size());
    }

    @Test
    void execute_assignmentsMarkedCompletedLocally_areReportedCompleted() {
        localTasks.saveLocalData(new LocalTaskData(new HashSet<>(Set.of(10)), new ArrayList<>()));
        canvas.courses = List.of(csc);
        canvas.assignmentGroupsByCourseId.put(1, List.of(group("Labs", 20f, assignment(10, "Lab 1"), assignment(11, "Lab 2"))));

        interactor.execute();

        List<SyncedAssignment> assignments = presenter.outputData.courses().get(0).groups().get(0).assignments();
        assertTrue(assignments.get(0).completed());
        assertFalse(assignments.get(1).completed());
    }

    @Test
    void execute_coursesHiddenLocally_areReportedHidden() {
        localTasks.saveLocalData(new LocalTaskData(new HashSet<>(), new ArrayList<>(), new HashSet<>(Set.of(2))));
        canvas.courses = List.of(csc, mat);

        interactor.execute();

        List<SyncedCourse> courses = presenter.outputData.courses();
        assertFalse(courses.get(0).hidden());
        assertTrue(courses.get(1).hidden());
    }

    @Test
    void execute_savedCustomTasks_arePassedThrough() {
        CustomTask task = new CustomTask("t1", "Study for midterm", "Chapters 1-4", "2026-12-05", 1, false);
        localTasks.saveLocalData(new LocalTaskData(new HashSet<>(), new ArrayList<>(List.of(task))));
        canvas.courses = List.of(csc);

        interactor.execute();

        assertEquals(List.of(new CustomTaskData("t1", "Study for midterm", "Chapters 1-4", "2026-12-05", 1, false)),
                presenter.outputData.customTasks());
    }

    @Test
    void execute_courseWithNoAssignmentGroups_isLoadedWithNoGroups() {
        canvas.courses = List.of(csc);

        interactor.execute();

        assertEquals(List.of("syncStarted", "success"), presenter.calls);
        SyncedCourse course = presenter.outputData.courses().get(0);
        assertTrue(course.loaded());
        assertTrue(course.groups().isEmpty());
    }

    @Test
    void execute_groupWithNullAssignments_hasNoAssignments() {
        canvas.courses = List.of(csc);
        canvas.assignmentGroupsByCourseId.put(1, List.of(new AssignmentGroup("Labs", null, 20f, null, null)));

        interactor.execute();

        SyncedGroup group = presenter.outputData.courses().get(0).groups().get(0);
        assertEquals("Labs", group.name());
        assertTrue(group.assignments().isEmpty());
    }

    @Test
    void execute_noCourses_callsSuccessViewWithNoCourses() {
        interactor.execute();

        assertEquals(List.of("syncStarted", "success"), presenter.calls);
        assertTrue(canvas.requestedCourseIds.isEmpty());
        assertTrue(presenter.outputData.courses().isEmpty());
        assertNull(presenter.errorMessage);
    }

    @Test
    void execute_oneCourseFails_otherCoursesStillLoad() {
        canvas.courses = List.of(csc, mat);
        canvas.assignmentGroupsByCourseId.put(1, List.of(group("Labs", 20f, assignment(10, "Lab 1"))));
        canvas.assignmentGroupsFailures.put(2, new IllegalStateException("Canvas returned HTTP 403"));

        interactor.execute();

        assertEquals(List.of("syncStarted", "success"), presenter.calls);
        assertNull(presenter.errorMessage);
        SyncedCourse loaded = presenter.outputData.courses().get(0);
        assertTrue(loaded.loaded());
        assertEquals("Lab 1", loaded.groups().get(0).assignments().get(0).title());
        SyncedCourse failed = presenter.outputData.courses().get(1);
        assertEquals("MAT223", failed.code());
        assertFalse(failed.loaded());
        assertTrue(failed.groups().isEmpty());
    }

    @Test
    void execute_everyCourseFails_callsFailViewWithReason() {
        canvas.courses = List.of(csc, mat);
        canvas.assignmentGroupsFailures.put(1, new IllegalStateException("Canvas returned HTTP 403"));
        canvas.assignmentGroupsFailures.put(2, new IllegalStateException("Canvas returned HTTP 403"));

        interactor.execute();

        assertEquals(List.of(1, 2), canvas.requestedCourseIds);
        assertEquals(List.of("syncStarted", "fail"), presenter.calls);
        assertNull(presenter.outputData);
        assertEquals("Couldn't sync with Canvas: Canvas returned HTTP 403", presenter.errorMessage);
    }

    @Test
    void execute_getCoursesFails_callsFailViewWithoutFetchingGroups() {
        canvas.coursesFailure = new IllegalStateException("Could not reach Canvas: timeout");

        interactor.execute();

        assertEquals(List.of("syncStarted", "fail"), presenter.calls);
        assertTrue(canvas.requestedCourseIds.isEmpty());
        assertNull(presenter.outputData);
        assertEquals("Couldn't sync with Canvas: Could not reach Canvas: timeout", presenter.errorMessage);
    }

    @Test
    void execute_failureWithoutMessage_usesExceptionClassNameAsReason() {
        canvas.coursesFailure = new IllegalStateException();

        interactor.execute();

        assertEquals("Couldn't sync with Canvas: IllegalStateException", presenter.errorMessage);
    }

    @Test
    void execute_savedTasksCannotBeRead_callsFailView() {
        LocalTaskDataAccessInterface unreadable = new LocalTaskDataAccessInterface() {
            @Override
            public LocalTaskData loadLocalData() {
                throw new IllegalStateException("tasks file is corrupt");
            }

            @Override
            public void saveLocalData(LocalTaskData data) {
                throw new UnsupportedOperationException();
            }
        };
        canvas.courses = List.of(csc);

        new SyncCoursesInteractor(presenter, canvas, unreadable, cache).execute();

        assertEquals(List.of("syncStarted", "fail"), presenter.calls);
        assertNull(presenter.outputData);
        assertEquals("Couldn't read your saved tasks: tasks file is corrupt", presenter.errorMessage);
    }

    private static Assignment assignment(int id, String name) {
        Assignment assignment = new Assignment();
        assignment.setId(id);
        assignment.setName(name);
        return assignment;
    }

    private static AssignmentGroup group(String name, float weight, Assignment... assignments) {
        return new AssignmentGroup(name, null, weight, null, List.of(assignments));
    }

    @Test
    void execute_success_cachesWhatWasFetched() {
        canvas.courses = List.of(csc, mat);
        canvas.assignmentGroupsByCourseId.put(1, List.of(group("Labs", 20f, assignment(10, "Lab 1"))));
        canvas.assignmentGroupsFailures.put(2, new IllegalStateException("forbidden"));

        interactor.execute();

        assertEquals(List.of(csc, mat), cache.saved.courses());
        assertEquals(Set.of(1), cache.saved.groupsByCourseId().keySet());
    }

    @Test
    void execute_canvasFails_keepsThePreviousCache() {
        canvas.coursesFailure = new IllegalStateException("offline");

        interactor.execute();

        assertNull(cache.saved);
    }

    @Test
    void execute_cacheCannotBeWritten_stillShowsTheSyncedCourses() {
        canvas.courses = List.of(csc);
        cache.failure = new IllegalStateException("disk full");

        interactor.execute();

        assertEquals(List.of("syncStarted", "success"), presenter.calls);
    }
}
