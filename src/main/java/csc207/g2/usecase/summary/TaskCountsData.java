package csc207.g2.usecase.summary;

/**
 *
 * @param todo Everything due
 * @param all All tasks
 * @param upcoming Everything due in the next week
 * @param overdue Overdue items
 * @param completed All completed items
 */
public record TaskCountsData(int todo,
                             int all,
                             int upcoming,
                             int overdue,
                             int completed) { }
