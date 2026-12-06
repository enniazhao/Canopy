package csc207.g2.adapters.ai;

import csc207.g2.adapters.dashboard.DashboardViewModel;
import csc207.g2.usecase.ai.AddBreakdownTasksInputBoundary;
import csc207.g2.usecase.ai.AddBreakdownTasksInputData;
import csc207.g2.usecase.ai.SuggestedSubtaskData;
import lombok.RequiredArgsConstructor;

import java.util.List;

/** Sends selected AI subtasks to the batch custom-task creation use case. */
@RequiredArgsConstructor
public class AddBreakdownTasksController {

    private final AddBreakdownTasksInputBoundary interactor;
    private final DashboardViewModel dashboardViewModel;

    /**
     * Adds the selected AI-generated subtasks as custom tasks.
     *
     * @param selectedSubtasks checked subtasks from the breakdown dialog
     * @param courseCode       the parent assignment's course code, or null for personal tasks
     * @param dueDate          optional YYYY-MM-DD due date inherited from the parent assignment
     */
    public void execute(List<SubtaskSuggestionView> selectedSubtasks, String courseCode, String dueDate) {
        execute(selectedSubtasks, courseCode, dueDate, null);
    }

    /**
     * Adds the selected AI-generated subtasks as custom tasks tagged with their parent task.
     *
     * @param selectedSubtasks checked subtasks from the breakdown dialog
     * @param courseCode       the parent assignment's course code, or null for personal tasks
     * @param dueDate          optional YYYY-MM-DD due date inherited from the parent assignment
     * @param parentTaskTitle  optional title of the parent task these subtasks belong to
     */
    public void execute(List<SubtaskSuggestionView> selectedSubtasks,
                        String courseCode,
                        String dueDate,
                        String parentTaskTitle) {
        Integer courseId = courseCode == null ? null : dashboardViewModel.getCourseIds().get(courseCode);
        List<SuggestedSubtaskData> data = selectedSubtasks == null
                ? List.of()
                : selectedSubtasks.stream().map(SubtaskSuggestionView::toUseCaseData).toList();
        interactor.execute(new AddBreakdownTasksInputData(data, courseId, dueDate, parentTaskTitle));
    }
}
