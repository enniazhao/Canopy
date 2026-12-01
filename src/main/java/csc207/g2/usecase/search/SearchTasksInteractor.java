package csc207.g2.usecase.search;

import csc207.g2.usecase.settings.OverdueLimit;
import lombok.RequiredArgsConstructor;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Set;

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
        // A hidden course's tasks stay out of every list except that course's own.
        if (inputData.view() != TaskView.COURSE && inHiddenCourse(task.courseCode(), inputData.hiddenCourses())) {
            return false;
        }
        boolean done = task.completed() || task.submitted() || task.graded();
        OverdueLimit limit = inputData.overdueLimit() != null ? inputData.overdueLimit() : OverdueLimit.DEFAULT;
        boolean hiddenOldOverdue = !done && task.dueAt() != null
                && task.dueAt().isBefore(now) && limit.isHidden(task.dueAt(), now);
        return switch (inputData.view()) {
            case TODO -> !done && !hiddenOldOverdue;
            case ALL -> true;
            case UPCOMING -> !done && task.dueAt() != null && task.dueAt().isAfter(now);
            case OVERDUE -> !done && task.dueAt() != null && task.dueAt().isBefore(now) && !hiddenOldOverdue;
            case COMPLETED -> done;
            case PERSONAL -> task.courseCode() == null;
            case COURSE -> task.courseCode() != null && task.courseCode().equals(inputData.courseCode());
        };
    }

    private static boolean inHiddenCourse(String courseCode, Set<String> hiddenCourses) {
        return courseCode != null && hiddenCourses != null && hiddenCourses.contains(courseCode);
    }

    private static boolean matches(SearchableTask task, String needle) {
        String title = task.title() == null ? "" : task.title().toLowerCase(Locale.ROOT);
        String course = task.courseCode() == null ? "personal" : task.courseCode().toLowerCase(Locale.ROOT);
        return title.contains(needle) || course.contains(needle);
    }
}
