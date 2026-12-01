package csc207.g2.usecase.search;

import csc207.g2.usecase.settings.OverdueLimit;

import java.util.List;
import java.util.Set;

/**
 * @param courseCode    the course to list when the view is COURSE, otherwise null
 * @param hiddenCourses the codes of the courses the user hid; their tasks only show when that course is chosen
 */
public record SearchTasksInputData(String query,
                                   SortKey sortKey,
                                   TaskView view,
                                   String courseCode,
                                   List<SearchableTask> tasks,
                                   OverdueLimit overdueLimit,
                                   Set<String> hiddenCourses) {

    public SearchTasksInputData(String query,
                                SortKey sortKey,
                                TaskView view,
                                String courseCode,
                                List<SearchableTask> tasks,
                                OverdueLimit overdueLimit) {
        this(query, sortKey, view, courseCode, tasks, overdueLimit, Set.of());
    }

    public SearchTasksInputData(String query,
                                SortKey sortKey,
                                TaskView view,
                                String courseCode,
                                List<SearchableTask> tasks) {
        this(query, sortKey, view, courseCode, tasks, OverdueLimit.DEFAULT);
    }
}
