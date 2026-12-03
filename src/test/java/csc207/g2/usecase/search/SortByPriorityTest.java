package csc207.g2.usecase.search;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SortByPriorityTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 1, 12, 0);
    private static final Clock CLOCK = Clock.fixed(NOW.toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
    private final SortByPriority priority = new SortByPriority(CLOCK);

    private static SearchableTask task(String id, LocalDateTime due, double weight) {
        return new SearchableTask(id, id, "CSC207", due, weight, false, false, false);
    }

    private static SearchableTask finished(String id, LocalDateTime due, double weight) {
        return new SearchableTask(id, id, "CSC207", due, weight, true, false, false);
    }

    private List<String> sorted(SearchableTask... tasks) {
        return List.of(tasks).stream().sorted(priority.comparator()).map(SearchableTask::id).toList();
    }

    @Test
    void highWeightDueSoonBeatsLowWeightDueFarAway() {
        assertEquals(List.of("big", "small"),
                sorted(task("small", NOW.plusDays(30), 5), task("big", NOW.plusDays(1), 40)));
    }

    @Test
    void closerDeadlineWinsWhenWeightsAreEqual() {
        assertEquals(List.of("soon", "later"),
                sorted(task("later", NOW.plusDays(10), 20), task("soon", NOW.plusDays(2), 20)));
    }

    @Test
    void heavyTaskCanBeatASlightlyMoreUrgentLightOne() {
        assertEquals(List.of("heavy", "light"),
                sorted(task("light", NOW.plusDays(2), 0), task("heavy", NOW.plusDays(3), 50)));
    }

    @Test
    void overdueTasksGetTheTopUrgency() {
        assertEquals(1.0, SortByPriority.urgency(task("late", NOW.minusDays(3), 0), NOW), 1e-9);
        assertEquals(List.of("late", "today"),
                sorted(task("today", NOW.plusHours(1), 20), task("late", NOW.minusDays(9), 20)));
    }

    @Test
    void tasksWithNoDueDateHaveNoUrgencyAndRankLow() {
        SearchableTask undated = task("undated", null, 0);
        assertEquals(0.0, SortByPriority.urgency(undated, NOW), 1e-9);
        assertEquals(List.of("dated", "undated"), sorted(undated, task("dated", NOW.plusDays(60), 0)));
    }

    @Test
    void anUndatedHeavyTaskStillScoresFromItsWeight() {
        assertTrue(priority.score(task("heavy", null, 50), NOW) > priority.score(task("none", null, 0), NOW));
    }

    @Test
    void urgencyFallsOffWithDistance() {
        assertEquals(1.0, SortByPriority.urgency(task("now", NOW, 0), NOW), 1e-9);
        assertEquals(0.5, SortByPriority.urgency(task("week", NOW.plusDays(7), 0), NOW), 1e-9);
        assertTrue(SortByPriority.urgency(task("month", NOW.plusDays(28), 0), NOW)
                < SortByPriority.urgency(task("week", NOW.plusDays(7), 0), NOW));
    }

    @Test
    void impactIsTheWeightAsAFractionAndIsClamped() {
        assertEquals(0.0, SortByPriority.impact(task("custom", NOW, 0)), 1e-9);
        assertEquals(0.25, SortByPriority.impact(task("quarter", NOW, 25)), 1e-9);
        assertEquals(1.0, SortByPriority.impact(task("huge", NOW, 250)), 1e-9);
    }

    @Test
    void finishedTasksAlwaysSortLast() {
        assertEquals(List.of("open", "doneUrgent"),
                sorted(finished("doneUrgent", NOW.minusDays(1), 90), task("open", null, 0)));
    }

    @Test
    void submittedAndGradedTasksAlsoSortLast() {
        SearchableTask submitted = new SearchableTask("sent", "sent", "CSC207", NOW.minusDays(1), 90, false, true, false);
        SearchableTask graded = new SearchableTask("graded", "graded", "CSC207", NOW.minusDays(1), 90, false, false, true);
        assertEquals(List.of("open", "graded", "sent"), sorted(submitted, graded, task("open", null, 0)));
    }

    @Test
    void tiesBreakByDueDateThenTitle() {
        assertEquals(List.of("a", "b"), sorted(task("b", null, 10), task("a", null, 10)));
    }

    @Test
    void thePrioritySortKeyUsesThisStrategy() {
        assertTrue(SortKey.PRIORITY.getStrategy() instanceof SortByPriority);
    }
}