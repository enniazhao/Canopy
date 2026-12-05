package csc207.g2.adapters.ai;

import csc207.g2.adapters.tasks.TaskDetailData;
import csc207.g2.usecase.ai.GenerateBreakdownInputBoundary;
import csc207.g2.usecase.ai.GenerateBreakdownInputData;
import lombok.RequiredArgsConstructor;

/** Converts a selected task into input data for the AI study breakdown use case. */
@RequiredArgsConstructor
public class GenerateBreakdownController {

    private final GenerateBreakdownInputBoundary interactor;

    public void execute(TaskDetailData task) {
        if (task == null) {
            interactor.execute(new GenerateBreakdownInputData("", null, null, null, null, 0));
            return;
        }
        String dueDate = task.dueAt() != null ? task.dueAt().toLocalDate().toString() : null;
        interactor.execute(new GenerateBreakdownInputData(
                task.title(),
                task.courseCode(),
                task.descriptionOrNotes(),
                dueDate,
                task.pointsPossible(),
                task.weightPercent()));
    }
}
