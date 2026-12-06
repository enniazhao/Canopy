package csc207.g2.usecase.search;

import csc207.g2.usecase.settings.OverdueLimit;
import lombok.RequiredArgsConstructor;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

/** Keeps the tasks in the chosen view whose title or course matches the query, in the chosen order. */
@RequiredArgsConstructor
public class SearchTasksInteractor implements SearchTasksInputBoundary {

    private final SearchTasksOutputBoundary presenter;
    private final Clock clock;

    @Override
    public void execute(SearchTasksInputData inputData) {
        String query = inputData.query() == null ? "" : inputData.query().strip();
        String needle = query.toLowerCase(Locale.ROOT);
        LocalDateTime now = LocalDateTime.now(clock);
        List<String> taskIds = inputData.tasks().stream()
                .filter(task -> isInView(task, inputData, now))
                .filter(task -> matches(task, needle))
                .sorted(inputData.sortKey().getStrategy().comparator())
                .map(SearchableTask::id)
                .toList();
        presenter.prepareSuccessView(new SearchTasksOutputData(query, taskIds));
    }

    private static boolean isInView(SearchableTask task, SearchTasksInputData inputData, LocalDateTime now) {
        boolean done = task.isDone();
        OverdueLimit limit = inputData.overdueLimit() != null ? inputData.overdueLimit() : OverdueLimit.DEFAULT;
        boolean hiddenOldOverdue = !done && !task.reopened() && task.dueAt() != null
                && task.dueAt().isBefore(now) && limit.isHidden(task.dueAt(), now);
        return switch (inputData.view()) {
            case TODO -> !done && !hiddenOldOverdue;
            case ALL -> true;
            case UPCOMING -> !done && (task.dueAt() == null || task.dueAt().isAfter(now));
            case OVERDUE -> !done && task.dueAt() != null && task.dueAt().isBefore(now) && !hiddenOldOverdue;
            case COMPLETED -> done;
            case PERSONAL -> !task.canvasAssignment();
            case COURSE -> task.courseCode() != null && task.courseCode().equals(inputData.courseCode());
        };
    }

    private static boolean matches(SearchableTask task, String needle) {
        String title = task.title() == null ? "" : task.title().toLowerCase(Locale.ROOT);
        String course = task.courseCode() == null ? "" : task.courseCode().toLowerCase(Locale.ROOT);
        String courseTitle = task.courseTitle() == null ? "" : task.courseTitle().toLowerCase(Locale.ROOT);
        String parent = task.parentTaskTitle() == null ? "" : task.parentTaskTitle().toLowerCase(Locale.ROOT);
        boolean personalMatch = !task.canvasAssignment() && "personal".contains(needle);
        return title.contains(needle) || course.contains(needle)
                || courseTitle.contains(needle) || parent.contains(needle) || personalMatch;
    }
}
