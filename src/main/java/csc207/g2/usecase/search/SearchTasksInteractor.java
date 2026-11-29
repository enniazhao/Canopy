package csc207.g2.usecase.search;

import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.Locale;

/** Keeps the tasks whose title or course matches the query, in the chosen order. */
@RequiredArgsConstructor
public class SearchTasksInteractor implements SearchTasksInputBoundary {

    private final SearchTasksOutputBoundary presenter;

    @Override
    public void execute(SearchTasksInputData inputData) {
        String query = inputData.query() == null ? "" : inputData.query().strip();
        String needle = query.toLowerCase(Locale.ROOT);
        List<String> taskIds = inputData.tasks().stream()
                .filter(task -> matches(task, needle))
                .sorted(inputData.sortKey().getStrategy().comparator())
                .map(SearchableTask::id)
                .toList();
        presenter.prepareSuccessView(new SearchTasksOutputData(query, taskIds));
    }

    private static boolean matches(SearchableTask task, String needle) {
        String title = task.title() == null ? "" : task.title().toLowerCase(Locale.ROOT);
        String course = task.courseCode() == null ? "personal" : task.courseCode().toLowerCase(Locale.ROOT);
        return title.contains(needle) || course.contains(needle);
    }
}
