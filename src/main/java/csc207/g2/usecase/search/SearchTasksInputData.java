package csc207.g2.usecase.search;

import csc207.g2.usecase.settings.OverdueLimit;

import java.util.List;

/**
 * Input criteria for filtering, searching, and sorting tasks.
 *
 * @param courseCode the course to list when the view is COURSE, otherwise null
 */
public record SearchTasksInputData(String query,
                                   SortKey sortKey,
                                   TaskView view,
                                   String courseCode,
                                   List<SearchableTask> tasks,
                                   OverdueLimit overdueLimit) {

    public SearchTasksInputData(String query,
                                SortKey sortKey,
                                TaskView view,
                                String courseCode,
                                List<SearchableTask> tasks) {
        this(query, sortKey, view, courseCode, tasks, OverdueLimit.DEFAULT);
    }
}
