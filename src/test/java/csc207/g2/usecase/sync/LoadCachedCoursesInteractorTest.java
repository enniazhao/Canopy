package csc207.g2.usecase.sync;

import csc207.g2.entities.Assignment;
import csc207.g2.entities.AssignmentGroup;
import csc207.g2.entities.Course;
import csc207.g2.entities.CustomTask;
import csc207.g2.entities.LocalTaskData;
import csc207.g2.usecase.tasks.CustomTaskData;
import csc207.g2.usecase.tasks.InMemoryLocalTasks;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoadCachedCoursesInteractorTest {

    private final List<SyncCoursesOutputData> shown = new ArrayList<>();
    private final InMemoryCourseCache cache = new InMemoryCourseCache();
    private final InMemoryLocalTasks localTasks = new InMemoryLocalTasks();
    private final LoadCachedCoursesInteractor interactor =
            new LoadCachedCoursesInteractor(shown::add, cache, localTasks);

    @Test
    void showsCachedCoursesWithLocalCompletionAndCustomTasks() {
        Assignment lab = new Assignment();
        lab.setId(10);
        lab.setName("Lab 1");
        cache.saved = new CanvasSnapshot(
                List.of(new Course(1, "CSC207H1F", "Software Design"), new Course(2, "MAT223H1F", "Linear Algebra I")),
                Map.of(1, List.of(new AssignmentGroup("Labs", null, 20f, null, List.of(lab)))));
        CustomTask custom = new CustomTask("task-1", "Read notes", "", null, null, false);
        localTasks.saveLocalData(new LocalTaskData(Set.of(10), List.of(custom)));

        interactor.execute();

        assertEquals(List.of(new SyncCoursesOutputData(
                List.of(new SyncedCourse(1, "CSC207", "Software Design", true, List.of(new SyncedGroup("Labs", 20,
                                List.of(new SyncedAssignment(10, "Lab 1", null, null, 0, null, false, false, true))))),
                        new SyncedCourse(2, "MAT223", "Linear Algebra I", false, List.of())),
                List.of(CustomTaskData.of(custom)))), shown);
    }

    @Test
    void marksFinishedCoursesAndGivesARetakenCourseItsTermWhenFinished() {
        Course.Term summer = new Course.Term("2026 Summer", "2026-01-01T05:00:00Z", "2026-10-01T04:00:00Z");
        Course.Term fall = new Course.Term("2026 Fall", "2026-05-04T04:00:00Z", "2027-01-31T05:00:00Z");
        cache.saved = new CanvasSnapshot(List.of(
                new Course(1, "MAT136H1 F 20269", "Calculus II", false, fall),
                new Course(2, "MAT136H1 F LEC0101", "Calculus II", true, summer),
                new Course(3, "CSC148H1F 20259", "Intro to CS", true, summer),
                new Course(4, "Artsci_MAT_Math_Learning_Centre", "Math Learning Centre", false,
                        new Course.Term("Default Term", null, null))),
                Map.of());

        interactor.execute();

        List<SyncedCourse> courses = shown.get(0).courses();
        assertEquals(List.of("MAT136", "MAT136 (2026 Summer)", "CSC148", "Artsci_MAT_Math_Learning_Centre"),
                courses.stream().map(SyncedCourse::code).toList());
        assertEquals(List.of(CourseStatus.CURRENT, CourseStatus.CONCLUDED, CourseStatus.CONCLUDED,
                CourseStatus.OUTSIDE_TERMS), courses.stream().map(SyncedCourse::status).toList());
    }

    @Test
    void showsNothingWithoutACache() {
        interactor.execute();

        assertTrue(shown.isEmpty());
    }

    @Test
    void showsNothingWhenTheCacheCannotBeRead() {
        cache.failure = new IllegalStateException("disk error");

        interactor.execute();

        assertTrue(shown.isEmpty());
    }
}
