package csc207.g2.usecase.search;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SearchTasksInteractorTest {

    private static final LocalDateTime DAY = LocalDateTime.of(2026, 12, 1, 12, 0);

    private final List<SearchableTask> tasks = List.of(
            new SearchableTask("a", "banana lab", "CSC207", DAY.plusDays(2), 5, false, false),
            new SearchableTask("b", "Apple quiz", "MAT223", DAY, 20, false, false),
            new SearchableTask("c", "Cherry essay", null, null, 20, false, false));

    @Test
    void sortsByDueDateWithUndatedLast() {
        assertEquals(List.of("b", "a", "c"), search("", SortKey.DUE_DATE));
    }

    @Test
    void sortsByWeightThenName() {
        assertEquals(List.of("b", "c", "a"), search("", SortKey.WEIGHT));
    }

    @Test
    void sortsByNameIgnoringCase() {
        assertEquals(List.of("b", "a", "c"), search("", SortKey.NAME));
    }

    @Test
    void matchesTitleCourseOrPersonal() {
        assertEquals(List.of("b"), search(" QUIZ ", SortKey.NAME));
        assertEquals(List.of("a"), search("csc", SortKey.NAME));
        assertEquals(List.of("c"), search("personal", SortKey.NAME));
        assertEquals(List.of(), search("nothing", SortKey.NAME));
    }

    @Test
    void listsOnlyTheTasksInTheChosenView() {
        List<SearchableTask> mixed = List.of(
                new SearchableTask("late", "late", "CSC207", DAY.minusDays(1), 0, false, false),
                new SearchableTask("soon", "soon", "MAT223", DAY.plusDays(1), 0, false, false),
                new SearchableTask("sent", "sent", "CSC207", DAY.minusDays(1), 0, false, true),
                new SearchableTask("ticked", "ticked", null, null, 0, true, false));

        assertEquals(List.of("late", "soon"), view(mixed, TaskView.TODO, null));
        assertEquals(List.of("late", "sent", "soon", "ticked"), view(mixed, TaskView.ALL, null));
        assertEquals(List.of("soon"), view(mixed, TaskView.UPCOMING, null));
        assertEquals(List.of("late"), view(mixed, TaskView.OVERDUE, null));
        assertEquals(List.of("sent", "ticked"), view(mixed, TaskView.COMPLETED, null));
        assertEquals(List.of("ticked"), view(mixed, TaskView.PERSONAL, null));
        assertEquals(List.of("late", "sent"), view(mixed, TaskView.COURSE, "CSC207"));
    }

    private List<String> search(String query, SortKey sortKey) {
        return run(new SearchTasksInputData(query, sortKey, TaskView.ALL, null, tasks));
    }

    private static List<String> view(List<SearchableTask> from, TaskView view, String courseCode) {
        return run(new SearchTasksInputData("", SortKey.NAME, view, courseCode, from));
    }

    private static List<String> run(SearchTasksInputData inputData) {
        AtomicReference<List<String>> result = new AtomicReference<>();
        Clock clock = Clock.fixed(DAY.toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
        new SearchTasksInteractor(output -> result.set(output.taskIds()), clock).execute(inputData);
        return result.get();
    }
}
