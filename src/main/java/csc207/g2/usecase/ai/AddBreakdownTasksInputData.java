package csc207.g2.usecase.ai;

import java.util.List;

/** Input for saving selected AI-suggested subtasks as persistent custom tasks. */
public record AddBreakdownTasksInputData(List<SuggestedSubtaskData> subtasks,
                                         Integer courseId,
                                         String dueDate) {

    public AddBreakdownTasksInputData {
        subtasks = subtasks == null ? List.of() : List.copyOf(subtasks);
    }
}
