package csc207.g2.usecase.sync;

import csc207.g2.entities.AssignmentGroup;
import csc207.g2.entities.Course;
import csc207.g2.usecase.FakeCanvasDataAccess;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SyncCoursesInteractorTest {

    private final FakeCanvasDataAccess canvas = new FakeCanvasDataAccess();
    private final FakeSyncCourseOutputBoundary presenter = new FakeSyncCourseOutputBoundary();
    private final SyncCoursesInteractor interactor = new SyncCoursesInteractor(presenter, canvas);

    private final Course csc = new Course(101, "CSC207H1 F LEC0101", "Software Design");
    private final Course mat = new Course(202, "MAT223H1 F", "Linear Algebra I");

    @Test
    void execute_coursesWithGroups_callsSuccessViewWithCoursesAndGroupsByCourseId() {
        List<AssignmentGroup> cscGroups = List.of(group("Labs"), group("Projects"));
        List<AssignmentGroup> matGroups = List.of(group("Problem Sets"));
        canvas.courses = List.of(csc, mat);
        canvas.assignmentGroupsByCourseId.put(101, cscGroups);
        canvas.assignmentGroupsByCourseId.put(202, matGroups);

        interactor.execute();

        assertEquals(List.of("syncStarted", "success"), presenter.calls);
        assertEquals(List.of(101, 202), canvas.requestedCourseIds);
        SyncCoursesOutputData output = presenter.outputData;
        assertEquals(List.of(csc, mat), output.courses());
        assertEquals(List.of(101, 202), List.copyOf(output.assignmentGroupsByCourseId().keySet()));
        assertSame(cscGroups, output.assignmentGroupsByCourseId().get(101));
        assertSame(matGroups, output.assignmentGroupsByCourseId().get(202));
        assertNull(presenter.errorMessage);
    }

    @Test
    void execute_courseWithNoAssignmentGroups_keepsCourseWithEmptyGroups() {
        canvas.courses = List.of(csc, mat);
        canvas.assignmentGroupsByCourseId.put(101, List.of(group("Labs")));

        interactor.execute();

        assertEquals(List.of("syncStarted", "success"), presenter.calls);
        assertEquals(List.of(csc, mat), presenter.outputData.courses());
        assertEquals(List.of(), presenter.outputData.assignmentGroupsByCourseId().get(202));
    }

    @Test
    void execute_noCourses_callsSuccessViewWithEmptyData() {
        interactor.execute();

        assertEquals(List.of("syncStarted", "success"), presenter.calls);
        assertTrue(canvas.requestedCourseIds.isEmpty());
        assertTrue(presenter.outputData.courses().isEmpty());
        assertEquals(Map.of(), presenter.outputData.assignmentGroupsByCourseId());
        assertNull(presenter.errorMessage);
    }

    @Test
    void execute_getCoursesThrowsCheckedException_callsFailViewWithReason() {
        canvas.coursesFailure = new IOException("Unexpected code 401");

        interactor.execute();

        assertEquals(List.of("syncStarted", "fail"), presenter.calls);
        assertTrue(canvas.requestedCourseIds.isEmpty());
        assertNull(presenter.outputData);
        assertEquals("Couldn't sync with Canvas: Unexpected code 401", presenter.errorMessage);
    }

    @Test
    void execute_getCoursesThrowsRuntimeException_callsFailViewWithReason() {
        canvas.coursesFailure = new IllegalStateException("Canvas credentials have not been configured");

        interactor.execute();

        assertEquals(List.of("syncStarted", "fail"), presenter.calls);
        assertNull(presenter.outputData);
        assertEquals("Couldn't sync with Canvas: Canvas credentials have not been configured", presenter.errorMessage);
    }

    @Test
    void execute_exceptionWithoutMessage_usesExceptionClassNameAsReason() {
        canvas.coursesFailure = new IOException();

        interactor.execute();

        assertEquals(List.of("syncStarted", "fail"), presenter.calls);
        assertEquals("Couldn't sync with Canvas: IOException", presenter.errorMessage);
    }

    @Test
    void execute_assignmentGroupsFailForOneCourse_callsFailViewWithoutPartialSuccess() {
        canvas.courses = List.of(csc, mat);
        canvas.assignmentGroupsByCourseId.put(101, List.of(group("Labs")));
        canvas.assignmentGroupsFailures.put(202, new IOException("Unexpected code 403"));

        interactor.execute();

        assertEquals(List.of(101, 202), canvas.requestedCourseIds);
        assertEquals(List.of("syncStarted", "fail"), presenter.calls);
        assertNull(presenter.outputData);
        assertEquals("Couldn't sync with Canvas: Unexpected code 403", presenter.errorMessage);
    }

    private static AssignmentGroup group(String name) {
        return new AssignmentGroup(name, null, 0f, null, List.of());
    }
}
