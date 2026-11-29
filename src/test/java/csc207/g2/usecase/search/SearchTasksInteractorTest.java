package csc207.g2.usecase.search;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SearchTasksInteractorTest {

    private static final LocalDateTime DAY = LocalDateTime.of(2026, 12, 1, 12, 0);

    private final List<SearchableTask> tasks = List.of(
            new SearchableTask("a", "banana lab", "CSC207", DAY.plusDays(2), 5),
            new SearchableTask("b", "Apple quiz", "MAT223", DAY, 20),
            new SearchableTask("c", "Cherry essay", null, null, 20));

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

    private List<String> search(String query, SortKey sortKey) {
        AtomicReference<List<String>> result = new AtomicReference<>();
        new SearchTasksInteractor(output -> result.set(output.taskIds()))
                .execute(new SearchTasksInputData(query, sortKey, tasks));
        return result.get();
    }
}
