package csc207.g2.usecase.search;

import csc207.g2.usecase.settings.OverdueLimit;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SearchTasksInteractorTest {

    private static final LocalDateTime DAY = LocalDateTime.of(2026, 12, 1, 12, 0);

    private final List<SearchableTask> tasks = List.of(
            new SearchableTask("a", "banana lab", "CSC207", DAY.plusDays(2), 5, false, false, false),
            new SearchableTask("b", "Apple quiz", "MAT223", DAY, 20, false, false, false),
            new SearchableTask("c", "Cherry essay", null, null, 20, false, false, false));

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
                new SearchableTask("late", "late", "CSC207", DAY.minusDays(1), 0, false, false, false),
                new SearchableTask("soon", "soon", "MAT223", DAY.plusDays(1), 0, false, false, false),
                new SearchableTask("sent", "sent", "CSC207", DAY.minusDays(1), 0, false, true, false),
                new SearchableTask("graded", "graded", "CSC207", DAY.minusDays(2), 0, false, false, true),
                new SearchableTask("ticked", "ticked", null, null, 0, true, false, false));

        assertEquals(List.of("late", "soon"), view(mixed, TaskView.TODO, null));
        assertEquals(List.of("graded", "late", "sent", "soon", "ticked"), view(mixed, TaskView.ALL, null));
        assertEquals(List.of("soon"), view(mixed, TaskView.UPCOMING, null));
        assertEquals(List.of("late"), view(mixed, TaskView.OVERDUE, null));
        assertEquals(List.of("graded", "sent", "ticked"), view(mixed, TaskView.COMPLETED, null));
        assertEquals(List.of("ticked"), view(mixed, TaskView.PERSONAL, null));
        assertEquals(List.of("graded", "late", "sent"), view(mixed, TaskView.COURSE, "CSC207"));
    }

    @Test
    void hiddenCoursesTasksShowInNoListNotEvenTheCoursesOwn() {
        List<SearchableTask> mixed = List.of(
                new SearchableTask("lab", "lab", "CSC207", DAY.plusDays(1), 0, false, false, false),
                new SearchableTask("quiz", "quiz", "MAT223", DAY.plusDays(1), 0, false, false, false),
                new SearchableTask("done", "done", "CSC207", DAY.minusDays(1), 0, false, true, false),
                new SearchableTask("chores", "chores", null, DAY.plusDays(1), 0, false, false, false));
        Set<String> hidden = Set.of("CSC207");

        assertEquals(List.of("chores", "quiz"), hiding(mixed, TaskView.TODO, null, hidden));
        assertEquals(List.of("chores", "quiz"), hiding(mixed, TaskView.ALL, null, hidden));
        assertEquals(List.of("chores", "quiz"), hiding(mixed, TaskView.UPCOMING, null, hidden));
        assertEquals(List.of(), hiding(mixed, TaskView.COMPLETED, null, hidden));
        assertEquals(List.of("chores"), hiding(mixed, TaskView.PERSONAL, null, hidden));
        assertEquals(List.of(), hiding(mixed, TaskView.COURSE, "CSC207", hidden));
        assertEquals(List.of("quiz"), hiding(mixed, TaskView.COURSE, "MAT223", hidden));
    }

    @Test
    void hidesOldOverdueTasksAccordingToOverdueLimit() {
        List<SearchableTask> overdueTasks = List.of(
                new SearchableTask("recent", "recent", "CSC207", DAY.minusDays(5), 0, false, false, false),
                new SearchableTask("threeWeeks", "threeWeeks", "CSC207", DAY.minusDays(21), 0, false, false, false),
                new SearchableTask("twoMonths", "twoMonths", "CSC207", DAY.minusMonths(2), 0, false, false, false));

        // Default (1 month) hides the 2-month-old overdue task from Overdue and To Do, but keeps it in All/Course.
        assertEquals(List.of("recent", "threeWeeks"), view(overdueTasks, TaskView.OVERDUE, null, OverdueLimit.ONE_MONTH));
        assertEquals(List.of("recent", "threeWeeks"), view(overdueTasks, TaskView.TODO, null, OverdueLimit.ONE_MONTH));
        assertEquals(List.of("recent", "threeWeeks", "twoMonths"),
                view(overdueTasks, TaskView.ALL, null, OverdueLimit.ONE_MONTH));
        assertEquals(List.of("recent", "threeWeeks", "twoMonths"),
                view(overdueTasks, TaskView.COURSE, "CSC207", OverdueLimit.ONE_MONTH));

        // 1 week hides anything older than 1 week.
        assertEquals(List.of("recent"), view(overdueTasks, TaskView.OVERDUE, null, OverdueLimit.ONE_WEEK));

        // Never shows all overdue tasks regardless of age.
        assertEquals(List.of("recent", "threeWeeks", "twoMonths"),
                view(overdueTasks, TaskView.OVERDUE, null, OverdueLimit.NEVER));
        assertEquals(List.of("recent", "threeWeeks", "twoMonths"),
                view(overdueTasks, TaskView.TODO, null, OverdueLimit.NEVER));
    }

    private List<String> search(String query, SortKey sortKey) {
        return run(new SearchTasksInputData(query, sortKey, TaskView.ALL, null, tasks));
    }

    private static List<String> view(List<SearchableTask> from, TaskView view, String courseCode) {
        return view(from, view, courseCode, OverdueLimit.DEFAULT);
    }

    private static List<String> view(List<SearchableTask> from, TaskView view, String courseCode, OverdueLimit limit) {
        return run(new SearchTasksInputData("", SortKey.NAME, view, courseCode, from, limit));
    }

    private static List<String> hiding(List<SearchableTask> from, TaskView view, String courseCode,
                                       Set<String> hiddenCourses) {
        return run(new SearchTasksInputData("", SortKey.NAME, view, courseCode, from, OverdueLimit.DEFAULT,
                hiddenCourses));
    }

    private static List<String> run(SearchTasksInputData inputData) {
        AtomicReference<List<String>> result = new AtomicReference<>();
        Clock clock = Clock.fixed(DAY.toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
        new SearchTasksInteractor(output -> result.set(output.taskIds()), clock).execute(inputData);
        return result.get();
    }
}
