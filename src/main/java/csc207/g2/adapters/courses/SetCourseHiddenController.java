package csc207.g2.adapters.courses;

import csc207.g2.adapters.dashboard.DashboardViewModel;
import csc207.g2.usecase.courses.SetCourseHiddenInputBoundary;
import csc207.g2.usecase.courses.SetCourseHiddenInputData;
import lombok.RequiredArgsConstructor;

/** Hides or shows a course when the user picks that from its right-click menu in the sidebar. */
@RequiredArgsConstructor
public class SetCourseHiddenController {

    private final SetCourseHiddenInputBoundary interactor;
    private final DashboardViewModel dashboardViewModel;

    public void execute(String courseCode, boolean hidden) {
        Integer courseId = dashboardViewModel.getCourseIds().get(courseCode);
        if (courseId == null) {
            return; // the course went away in a sync since the menu opened
        }
        interactor.execute(new SetCourseHiddenInputData(courseId, hidden));
    }
}
