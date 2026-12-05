package csc207.g2.adapters.ai;

import java.util.List;

/** Immutable state observed by the AI study breakdown dialog. */
public record AiBreakdownState(boolean loading,
                               String assignmentTitle,
                               String courseCode,
                               String dueDate,
                               String summary,
                               int totalEstimatedMinutes,
                               List<SubtaskSuggestionView> subtasks,
                               String errorMessage,
                               String savedNotice) {

    public AiBreakdownState {
        subtasks = subtasks == null ? List.of() : List.copyOf(subtasks);
    }

    public static AiBreakdownState idle() {
        return new AiBreakdownState(false, "", null, null, "", 0, List.of(), null, null);
    }

    public static AiBreakdownState loading(String assignmentTitle, String courseCode, String dueDate) {
        return new AiBreakdownState(true, assignmentTitle, courseCode, dueDate, "", 0, List.of(), null, null);
    }

    public static AiBreakdownState loaded(String assignmentTitle,
                                          String courseCode,
                                          String dueDate,
                                          String summary,
                                          int totalEstimatedMinutes,
                                          List<SubtaskSuggestionView> subtasks) {
        return new AiBreakdownState(false, assignmentTitle, courseCode, dueDate,
                summary != null ? summary : "", totalEstimatedMinutes, subtasks, null, null);
    }

    public AiBreakdownState failed(String message) {
        return new AiBreakdownState(false, assignmentTitle, courseCode, dueDate,
                summary, totalEstimatedMinutes, subtasks, message, null);
    }

    public AiBreakdownState withSavedNotice(String notice) {
        return new AiBreakdownState(false, assignmentTitle, courseCode, dueDate,
                summary, totalEstimatedMinutes, subtasks, null, notice);
    }

    public String formattedTotalEffort() {
        return SubtaskSuggestionView.formatMinutes(totalEstimatedMinutes);
    }
}
