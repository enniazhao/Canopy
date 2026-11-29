package csc207.g2.usecase.search;

/**
 * Which tasks to list. A task is done once it is submitted on Canvas or checked off.
 * UPCOMING and OVERDUE only include tasks that are not done.
 */
public enum TaskView {
    TODO, ALL, UPCOMING, OVERDUE, COMPLETED, PERSONAL, COURSE
}
