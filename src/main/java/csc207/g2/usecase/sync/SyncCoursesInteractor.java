package csc207.g2.usecase.sync;

import csc207.g2.entities.AssignmentGroup;
import csc207.g2.entities.Course;
import csc207.g2.entities.LocalTaskData;
import csc207.g2.usecase.gateway.CanvasDataAccessInterface;
import csc207.g2.usecase.tasks.CustomTaskData;
import csc207.g2.usecase.tasks.LocalTaskDataAccessInterface;
import lombok.RequiredArgsConstructor;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
public class SyncCoursesInteractor implements SyncCoursesInputBoundary {

    private final SyncCoursesOutputBoundary outputBoundary;
    private final CanvasDataAccessInterface canvasDataAccess;
    private final LocalTaskDataAccessInterface localTaskDataAccess;

    @Override
    public void execute() {
        outputBoundary.prepareSyncStarted();

        List<Course> syncedCourses;
        try {
            syncedCourses = new ArrayList<>(canvasDataAccess.getCourses());
        } catch (Exception e) {
            outputBoundary.prepareFailView("Couldn't sync with Canvas: " + reason(e));
            return;
        }

        Map<Integer, List<AssignmentGroup>> assignmentGroupsByCourseId = new LinkedHashMap<>();
        List<Course> failedCourses = new ArrayList<>();
        String failureReason = null;
        for (Course course : syncedCourses) {
            try {
                assignmentGroupsByCourseId.put(course.getId(), canvasDataAccess.getAssignmentGroups(course.getId()));
            } catch (Exception e) {
                // One unreadable course must not hide the others.
                failedCourses.add(course);
                failureReason = reason(e);
            }
        }
        if (!syncedCourses.isEmpty() && failedCourses.size() == syncedCourses.size()) {
            outputBoundary.prepareFailView("Couldn't sync with Canvas: " + failureReason);
            return;
        }

        // Read after the network calls, so tasks changed during the sync are included.
        LocalTaskData localData;
        try {
            localData = localTaskDataAccess.loadLocalData();
        } catch (RuntimeException e) {
            outputBoundary.prepareFailView("Couldn't read your saved tasks: " + reason(e));
            return;
        }

        outputBoundary.prepareSuccessView(new SyncCoursesOutputData(syncedCourses, assignmentGroupsByCourseId,
                failedCourses, localData.getCompletedAssignmentIds(),
                localData.getCustomTasks().stream().map(CustomTaskData::of).toList()));
    }

    private static String reason(Exception e) {
        return e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
    }
}
