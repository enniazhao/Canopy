package csc207.g2.usecase.sync;

import csc207.g2.entities.Assignment;
import csc207.g2.entities.AssignmentGroup;
import csc207.g2.entities.Course;
import csc207.g2.entities.LocalTaskData;
import csc207.g2.usecase.tasks.CustomTaskData;
import csc207.g2.usecase.tasks.LocalTaskDataAccessInterface;
import lombok.RequiredArgsConstructor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@RequiredArgsConstructor
public class SyncCoursesInteractor implements SyncCoursesInputBoundary {

    private final SyncCoursesOutputBoundary outputBoundary;
    private final SyncCanvasDataAccessInterface canvasDataAccess;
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

        Map<Integer, List<AssignmentGroup>> groupsByCourseId = new HashMap<>();
        String failureReason = null;
        for (Course course : syncedCourses) {
            try {
                groupsByCourseId.put(course.getId(), canvasDataAccess.getAssignmentGroups(course.getId()));
            } catch (Exception e) {
                // One unreadable course must not hide the others.
                failureReason = reason(e);
            }
        }
        if (!syncedCourses.isEmpty() && groupsByCourseId.isEmpty()) {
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

        List<SyncedCourse> courses = syncedCourses.stream()
                .map(course -> toOutput(course, groupsByCourseId.get(course.getId()),
                        localData.getCompletedAssignmentIds()))
                .toList();
        outputBoundary.prepareSuccessView(new SyncCoursesOutputData(courses,
                localData.getCustomTasks().stream().map(CustomTaskData::of).toList()));
    }

    /** @param groups the course's assignment groups, or null if they could not be loaded */
    private static SyncedCourse toOutput(Course course, List<AssignmentGroup> groups, Set<Integer> completedIds) {
        List<SyncedGroup> syncedGroups = groups == null ? List.of() : groups.stream()
                .map(group -> new SyncedGroup(group.getName(), group.getWeight(),
                        (group.getAssignments() == null ? List.<Assignment>of() : group.getAssignments()).stream()
                                .map(a -> new SyncedAssignment(a.getId(), a.getName(), a.getDueDate(),
                                        a.getDescription(), a.getPoints(), a.getHtmlUrl(), a.isSubmitted(),
                                        completedIds.contains(a.getId())))
                                .toList()))
                .toList();
        return new SyncedCourse(course.getId(), course.getFormattedCode(), course.getTitle(),
                groups != null, syncedGroups);
    }

    private static String reason(Exception e) {
        return e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
    }
}
