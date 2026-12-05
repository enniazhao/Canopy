package csc207.g2.adapters.ai;

import java.util.List;

/**
 * Immutable state observed by the AI study breakdown dialog.
 *
 * <p>{@code errorMessage} means the breakdown itself could not be generated, so there are no results to show.
 * {@code saveError} means saving the selected subtasks failed; the results stay on screen so the student can
 * try saving again without generating a new breakdown.
 */
public record AiBreakdownState(boolean loading,
                               String assignmentTitle,
                               String courseCode,
                               String dueDate,
                               String summary,
                               int totalEstimatedMinutes,
                               List<SubtaskSuggestionView> subtasks,
                               String errorMessage,
                               String saveError,
                               String savedNotice) {

    public AiBreakdownState {
        subtasks = subtasks == null ? List.of() : List.copyOf(subtasks);
    }

    public static AiBreakdownState idle() {
        return new AiBreakdownState(false, "", null, null, "", 0, List.of(), null, null, null);
    }

    public static AiBreakdownState loading(String assignmentTitle, String courseCode, String dueDate) {
        return new AiBreakdownState(true, assignmentTitle, courseCode, dueDate, "", 0, List.of(), null, null, null);
    }

    public static AiBreakdownState loaded(String assignmentTitle,
                                          String courseCode,
                                          String dueDate,
                                          String summary,
                                          int totalEstimatedMinutes,
                                          List<SubtaskSuggestionView> subtasks) {
        return new AiBreakdownState(false, assignmentTitle, courseCode, dueDate,
                summary != null ? summary : "", totalEstimatedMinutes, subtasks, null, null, null);
    }

    /** The breakdown could not be generated. */
    public AiBreakdownState failed(String message) {
        return new AiBreakdownState(false, assignmentTitle, courseCode, dueDate,
                summary, totalEstimatedMinutes, subtasks, message, null, null);
    }

    /** The breakdown is still valid, but saving the selected subtasks failed. */
    public AiBreakdownState withSaveError(String message) {
        return new AiBreakdownState(false, assignmentTitle, courseCode, dueDate,
                summary, totalEstimatedMinutes, subtasks, null, message, null);
    }

    public AiBreakdownState withSavedNotice(String notice) {
        return new AiBreakdownState(false, assignmentTitle, courseCode, dueDate,
                summary, totalEstimatedMinutes, subtasks, null, null, notice);
    }

    public String formattedTotalEffort() {
        return SubtaskSuggestionView.formatMinutes(totalEstimatedMinutes);
    }
}
