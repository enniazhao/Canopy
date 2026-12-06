package csc207.g2.usecase.search;

import csc207.g2.usecase.settings.OverdueLimit;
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

    private static List<String> run(SearchTasksInputData inputData) {
        AtomicReference<List<String>> result = new AtomicReference<>();
        Clock clock = Clock.fixed(DAY.toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
        new SearchTasksInteractor(output -> result.set(output.taskIds()), clock).execute(inputData);
        return result.get();
    }

    @Test
    void upcomingIncludesTasksWithNoDueDate() {
        List<SearchableTask> upcoming = List.of(
                new SearchableTask("future", "future", "CSC207", DAY.plusDays(3), 0, false, false, false),
                new SearchableTask("undated", "undated", "CSC207", null, 0, false, false, false),
                new SearchableTask("past", "past", "CSC207", DAY.minusDays(1), 0, false, false, false),
                new SearchableTask("doneUndated", "doneUndated", null, null, 0, true, false, false));

        assertEquals(List.of("future", "undated"), view(upcoming, TaskView.UPCOMING, null));
    }

    @Test
    void overdueNeedsADueDateInThePastAndIsNotDone() {
        List<SearchableTask> overdue = List.of(
                new SearchableTask("late", "late", "CSC207", DAY.minusDays(1), 0, false, false, false),
                new SearchableTask("undated", "undated", "CSC207", null, 0, false, false, false),
                new SearchableTask("lateButSent", "lateButSent", "CSC207", DAY.minusDays(1), 0, false, true, false),
                new SearchableTask("lateButTicked", "lateButTicked", "CSC207", DAY.minusDays(1), 0, true, false, false));

        assertEquals(List.of("late"), view(overdue, TaskView.OVERDUE, null));
    }

    @Test
    void completedMeansSubmittedOrCheckedOff() {
        List<SearchableTask> completed = List.of(
                new SearchableTask("submitted", "submitted", "CSC207", DAY, 0, false, true, false),
                new SearchableTask("ticked", "ticked", "CSC207", DAY, 0, true, false, false),
                new SearchableTask("neither", "neither", "CSC207", DAY, 0, false, false, false));

        assertEquals(List.of("submitted", "ticked"), view(completed, TaskView.COMPLETED, null));
        assertEquals(List.of("neither"), view(completed, TaskView.TODO, null));
    }

    @Test
    void courseViewListsOnlyThatCourseAndPersonalViewOnlyCustomTasks() {
        List<SearchableTask> mixed = List.of(
                new SearchableTask("csc", "csc", "CSC207", DAY, 0, false, false, false),
                new SearchableTask("mat", "mat", "MAT223", DAY, 0, false, false, false),
                new SearchableTask("mine", "mine", null, DAY, 0, false, false, false));

        assertEquals(List.of("csc"), view(mixed, TaskView.COURSE, "CSC207"));
        assertEquals(List.of(), view(mixed, TaskView.COURSE, "STA247"));
        assertEquals(List.of("mine"), view(mixed, TaskView.PERSONAL, null));
    }

    @Test
    void personalViewIncludesCourseLinkedCustomTasksAndBreakdownSubtasks() {
        List<SearchableTask> mixed = List.of(
                new SearchableTask("canvas", "PD1 Make-up", "PDC220", DAY, 0, false, false, false,
                        "Professional Dev", false, true, null),
                new SearchableTask("subtask", "Confirm requirements", "PDC220", DAY, 0, false, false, false,
                        "Professional Dev", false, false, "PD1 Make-up"),
                new SearchableTask("customCourse", "Review slides", "PDC220", DAY, 0, false, false, false,
                        "Professional Dev", false, false, null),
                new SearchableTask("standalone", "Buy notebook", null, DAY, 0, false, false, false,
                        null, false, false, null));

        assertEquals(List.of("standalone", "subtask", "customCourse"), view(mixed, TaskView.PERSONAL, null));
        assertEquals(List.of("subtask", "canvas", "customCourse"), view(mixed, TaskView.COURSE, "PDC220"));
        assertEquals(List.of("standalone", "subtask", "customCourse"),
                run(new SearchTasksInputData("personal", SortKey.NAME, TaskView.ALL, null, mixed)));
        assertEquals(List.of("subtask", "canvas"),
                run(new SearchTasksInputData("pd1 make-up", SortKey.NAME, TaskView.ALL, null, mixed)));
    }

    @Test
    void searchAlsoMatchesTheCourseTitle() {
        List<SearchableTask> titled = List.of(
                new SearchableTask("a", "Lab 1", "CSC207", DAY, 0, false, false, false, "Software Design"),
                new SearchableTask("b", "Quiz", "MAT223", DAY, 0, false, false, false, "Linear Algebra I"),
                new SearchableTask("c", "Notes", null, DAY, 0, false, false, false));

        assertEquals(List.of("a"), run(new SearchTasksInputData(" software ", SortKey.NAME, TaskView.ALL, null, titled)));
        assertEquals(List.of("b"), run(new SearchTasksInputData("ALGEBRA", SortKey.NAME, TaskView.ALL, null, titled)));
        assertEquals(List.of(), run(new SearchTasksInputData("biology", SortKey.NAME, TaskView.ALL, null, titled)));
    }

    @Test
    void emptyAndMissingQueriesListEverythingInTheView() {
        assertEquals(List.of("b", "a", "c"), search("", SortKey.NAME));
        assertEquals(List.of("b", "a", "c"), search(null, SortKey.NAME));
        assertEquals(List.of("b", "a", "c"), search("   ", SortKey.NAME));
    }

    @Test
    void combinesCourseViewSearchAndSorting() {
        List<SearchableTask> mixed = List.of(
                new SearchableTask("1", "Lab 2", "CSC207", DAY.plusDays(5), 10, false, false, false),
                new SearchableTask("2", "Lab 1", "CSC207", DAY.plusDays(1), 10, false, false, false),
                new SearchableTask("3", "Lab 3", "CSC207", DAY.plusDays(3), 10, true, false, false),
                new SearchableTask("4", "Lab 4", "MAT223", DAY.plusDays(2), 10, false, false, false),
                new SearchableTask("5", "Essay", "CSC207", null, 10, false, false, false));

        List<String> result = run(new SearchTasksInputData("lab", SortKey.DUE_DATE, TaskView.COURSE, "CSC207", mixed));

        // Lab 3 is checked off but a course view lists every task; Lab 4 is another course; Essay doesn't match.
        assertEquals(List.of("2", "3", "1"), result);
    }

    @Test
    void undatedTasksStayLastWhenSortingByDueDateAndWeightPutsUnweightedLast() {
        List<SearchableTask> list = List.of(
                new SearchableTask("noDate", "x", "CSC207", null, 5, false, false, false),
                new SearchableTask("later", "x", "CSC207", DAY.plusDays(9), 5, false, false, false),
                new SearchableTask("sooner", "x", "CSC207", DAY.plusDays(1), 5, false, false, false));
        assertEquals(List.of("sooner", "later", "noDate"),
                run(new SearchTasksInputData("", SortKey.DUE_DATE, TaskView.ALL, null, list)));

        List<SearchableTask> weights = List.of(
                new SearchableTask("custom", "x", null, DAY, 0, false, false, false),
                new SearchableTask("heavy", "x", "CSC207", DAY, 40, false, false, false),
                new SearchableTask("light", "x", "CSC207", DAY, 10, false, false, false));
        assertEquals(List.of("heavy", "light", "custom"),
                run(new SearchTasksInputData("", SortKey.WEIGHT, TaskView.ALL, null, weights)));
    }

    @Test
    void aNewSortStrategyIsJustAnotherComparatorAndNeedsNoInteractorChange() {
        // A strategy the interactor has never heard of: newest title first.
        SortStrategy byTitleDescending = () -> java.util.Comparator.comparing(
                SearchableTask::title, String.CASE_INSENSITIVE_ORDER.reversed());

        List<String> ordered = tasks.stream()
                .sorted(byTitleDescending.comparator())
                .map(SearchableTask::id)
                .toList();

        assertEquals(List.of("c", "a", "b"), ordered);

        // Every built-in sort is also exposed only through the SortStrategy interface.
        for (SortKey key : SortKey.values()) {
            assertEquals(true, key.getStrategy() instanceof SortStrategy);
        }
    }
}
