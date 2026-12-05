package csc207.g2.adapters.tasks;

import csc207.g2.adapters.dashboard.DashboardViewModel;
import csc207.g2.usecase.tasks.AddCustomTaskInputBoundary;
import csc207.g2.usecase.tasks.AddCustomTaskInputData;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class AddCustomTaskController {

    private final AddCustomTaskInputBoundary interactor;
    private final DashboardViewModel dashboardViewModel;

    /**
     * Creates a new custom task.
     *
     * @param courseCode the chosen course, or null for a personal task
     */
    public void execute(String title, String dueDate, String courseCode, String notes) {
        Integer courseId = courseCode == null ? null : dashboardViewModel.getCourseIds().get(courseCode);
        interactor.execute(new AddCustomTaskInputData(title, dueDate, courseId, notes));
    }
}
