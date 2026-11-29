package csc207.g2.adapters.search;

import csc207.g2.adapters.tasks.TaskRowData;

import java.util.List;

/** @param rows the tasks to show, in order */
public record TaskListState(String query, List<TaskRowData> rows) { }
