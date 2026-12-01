package csc207.g2.usecase.courses;

import csc207.g2.entities.LocalTaskData;
import csc207.g2.usecase.tasks.LocalTaskDataAccessInterface;
import lombok.RequiredArgsConstructor;

import java.util.Set;

/** Hides a course, or shows it again, and saves the choice alongside the user's other local task data. */
@RequiredArgsConstructor
public class SetCourseHiddenInteractor implements SetCourseHiddenInputBoundary {

    private final SetCourseHiddenOutputBoundary presenter;
    private final LocalTaskDataAccessInterface localTaskDataAccess;

    @Override
    public void execute(SetCourseHiddenInputData inputData) {
        Set<Integer> hidden;
        try {
            LocalTaskData data = localTaskDataAccess.loadLocalData();
            hidden = data.getHiddenCourseIds();
            boolean changed = inputData.hidden()
                    ? hidden.add(inputData.courseId())
                    : hidden.remove(inputData.courseId());
            if (changed) {
                localTaskDataAccess.saveLocalData(data);
            }
        } catch (RuntimeException e) {
            String action = inputData.hidden() ? "hide" : "show";
            presenter.prepareFailView("Couldn't " + action + " the course: " + e.getMessage());
            return;
        }
        presenter.prepareSuccessView(new SetCourseHiddenOutputData(Set.copyOf(hidden)));
    }
}
