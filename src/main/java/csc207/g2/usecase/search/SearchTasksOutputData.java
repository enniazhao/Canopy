package csc207.g2.usecase.search;

import java.util.List;

/**
 * Output data containing the matching task IDs in display order.
 *
 * @param taskIds the matching tasks, in display order
 */
public record SearchTasksOutputData(String query, List<String> taskIds) {}
