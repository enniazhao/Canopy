package csc207.g2.usecase.ai;

import java.util.List;

/** Output payload for a successfully generated AI study breakdown. */
public record GenerateBreakdownOutputData(String assignmentTitle,
                                          String courseCode,
                                          String dueDate,
                                          String summary,
                                          int totalEstimatedMinutes,
                                          List<SuggestedSubtaskData> subtasks) {

    public GenerateBreakdownOutputData {
        subtasks = subtasks == null ? List.of() : List.copyOf(subtasks);
    }
}
