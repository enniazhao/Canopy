package csc207.g2.usecase.search;

import java.util.List;

public record SearchTasksInputData(String query, SortKey sortKey, List<SearchableTask> tasks) { }
