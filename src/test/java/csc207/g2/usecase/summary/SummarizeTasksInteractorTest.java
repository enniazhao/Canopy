package csc207.g2.usecase.summary;

import csc207.g2.usecase.settings.OverdueLimit;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SummarizeTasksInteractorTest {

    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-12-01T12:00:00Z"), ZoneOffset.UTC);
    private static final LocalDateTime NOW = LocalDateTime.now(CLOCK);

    @Test
    void countsTasksAndCourseProgress() {
        List<TaskSnapshot> tasks = List.of(
                new TaskSnapshot("1", "CSC207", true, true, false, false, NOW.minusDays(1)),
                new TaskSnapshot("2", "CSC207", true, false, false, false, NOW.minusDays(1)),
                new TaskSnapshot("3", "CSC207", true, false, true, false, NOW.minusDays(1)),
                new TaskSnapshot("4", "CSC207", false, false, false, false, NOW.plusDays(1)),
                new TaskSnapshot("5", "CSC207", false, false, false, false, null));
        List<CourseGroups> courses = List.of(new CourseGroups("CSC207", "Software Design",
                List.of(new CourseGroups.Group("Labs", 10, List.of("1", "2", "3")))));
        AtomicReference<SummarizeTasksOutputData> result = new AtomicReference<>();

        new SummarizeTasksInteractor(result::set, CLOCK).execute(new SummarizeTasksInputData(tasks, courses));

        assertEquals(new TaskCountsData(3, 5, 1, 1, 2), result.get().counts());
        assertEquals(new CourseProgressData("CSC207", "Software Design", 1, 3,
                List.of(new CourseProgressData.Group("Labs", 10, 3))), result.get().courses().get(0));
    }

    @Test
    void leavesHiddenCoursesOutOfTheCountsAndTheCourseSummary() {
        List<TaskSnapshot> tasks = List.of(
                new TaskSnapshot("1", "CSC207", true, true, false, false, NOW.plusDays(1)),
                new TaskSnapshot("2", "CSC207", true, false, false, false, NOW.plusDays(1)),
                new TaskSnapshot("3", "MAT223", true, false, false, false, NOW.minusDays(1)),
                new TaskSnapshot("4", null, false, false, false, false, NOW.plusDays(2)));
        List<CourseGroups> courses = List.of(
                new CourseGroups("CSC207", "Software Design",
                        List.of(new CourseGroups.Group("Labs", 10, List.of("1", "2")))),
                new CourseGroups("MAT223", "Linear Algebra",
                        List.of(new CourseGroups.Group("Problem Sets", 20, List.of("3")))));
        AtomicReference<SummarizeTasksOutputData> result = new AtomicReference<>();

        new SummarizeTasksInteractor(result::set, CLOCK).execute(
                new SummarizeTasksInputData(tasks, courses, OverdueLimit.DEFAULT, Set.of("CSC207")));

        // Only MAT223's overdue task and the personal task are counted.
        assertEquals(new TaskCountsData(2, 2, 1, 1, 0), result.get().counts());
        assertEquals(List.of(new CourseProgressData("MAT223", "Linear Algebra", 0, 1,
                List.of(new CourseProgressData.Group("Problem Sets", 20, 1)))), result.get().courses());
    }

    @Test
    void excludesGradedAndOldOverdueFromOverdueAndTodoCounts() {
        List<TaskSnapshot> tasks = List.of(
                new TaskSnapshot("recent-overdue", "CSC207", true, false, false, false, NOW.minusDays(5)),
                new TaskSnapshot("old-overdue", "CSC207", true, false, false, false, NOW.minusMonths(2)),
                new TaskSnapshot("graded-only", "CSC207", true, false, false, true, NOW.minusDays(3)),
                new TaskSnapshot("upcoming", "CSC207", true, false, false, false, NOW.plusDays(2)));
        AtomicReference<SummarizeTasksOutputData> oneMonth = new AtomicReference<>();
        AtomicReference<SummarizeTasksOutputData> never = new AtomicReference<>();

        new SummarizeTasksInteractor(oneMonth::set, CLOCK)
                .execute(new SummarizeTasksInputData(tasks, List.of(), OverdueLimit.ONE_MONTH));
        new SummarizeTasksInteractor(never::set, CLOCK)
                .execute(new SummarizeTasksInputData(tasks, List.of(), OverdueLimit.NEVER));

        assertEquals(new TaskCountsData(2, 4, 1, 1, 1), oneMonth.get().counts());
        assertEquals(new TaskCountsData(3, 4, 1, 2, 1), never.get().counts());
    }
}
