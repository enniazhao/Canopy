package csc207.g2.usecase.search;

import java.util.List;

/** @param courseCode the course to list when the view is COURSE, otherwise null */
public record SearchTasksInputData(String query,
                                   SortKey sortKey,
                                   TaskView view,
                                   String courseCode,
                                   List<SearchableTask> tasks) { }
