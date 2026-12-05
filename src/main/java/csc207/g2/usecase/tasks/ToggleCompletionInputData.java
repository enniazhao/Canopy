package csc207.g2.usecase.tasks;

/**
 * Input data for toggling or reopening a task's completion state.
 *
 * @param taskId           a Canvas assignment id, or a custom task id
 * @param canvasAssignment which of the two it is
 */
public record ToggleCompletionInputData(String taskId, boolean canvasAssignment, boolean reopen) {
    public ToggleCompletionInputData(String taskId, boolean canvasAssignment) {
        this(taskId, canvasAssignment, false);
    }
}
