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
                List.of(new SyncedCourse(1, "CSC207", "Software Design", true, false,
                                List.of(new SyncedGroup("Labs", 20, List.of(
                                        new SyncedAssignment(10, "Lab 1", null, null, 0, null, false, false, true))))),
                        new SyncedCourse(2, "MAT223", "Linear Algebra I", false, false, List.of())),
                List.of(CustomTaskData.of(custom)))), shown);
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
