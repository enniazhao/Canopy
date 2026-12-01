package csc207.g2.usecase.pomodoro;

/**
 * Input data for linking a task to the Pomodoro focus timer.
 *
 * @param taskId     unique task identifier (Canvas assignment id or custom task id)
 * @param taskTitle  task display title
 * @param courseCode optional course code (null or blank for personal tasks)
 * @param force      true to switch focus unconditionally; false to follow selection only when idle or unbound
 */
public record PomodoroSelectTaskInputData(
        String taskId,
        String taskTitle,
        String courseCode,
        boolean force) {
}
