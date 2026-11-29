package csc207.g2.usecase.summary;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SummarizeTasksInteractorTest {

    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-12-01T12:00:00Z"), ZoneOffset.UTC);
    private static final LocalDateTime NOW = LocalDateTime.now(CLOCK);

    @Test
    void countsTasksAndCourseProgress() {
        List<TaskSnapshot> tasks = List.of(
                new TaskSnapshot("1", true, true, false, NOW.minusDays(1)),
                new TaskSnapshot("2", true, false, false, NOW.minusDays(1)),
                new TaskSnapshot("3", true, false, true, NOW.minusDays(1)),
                new TaskSnapshot("4", false, false, false, NOW.plusDays(1)),
                new TaskSnapshot("5", false, false, false, null));
        List<CourseGroups> courses = List.of(new CourseGroups("CSC207", "Software Design",
                List.of(new CourseGroups.Group("Labs", 10, List.of("1", "2", "3")))));
        AtomicReference<SummarizeTasksOutputData> result = new AtomicReference<>();

        new SummarizeTasksInteractor(result::set, CLOCK).execute(new SummarizeTasksInputData(tasks, courses));

        assertEquals(new TaskCountsData(3, 5, 1, 1, 2), result.get().counts());
        assertEquals(new CourseProgressData("CSC207", "Software Design", 1, 3,
                List.of(new CourseProgressData.Group("Labs", 10, 3))), result.get().courses().get(0));
    }
}
