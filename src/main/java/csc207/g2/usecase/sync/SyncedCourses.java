package csc207.g2.usecase.sync;

import csc207.g2.entities.Assignment;
import csc207.g2.entities.AssignmentGroup;
import csc207.g2.entities.Course;
import csc207.g2.entities.LocalTaskData;
import csc207.g2.usecase.tasks.CustomTaskData;

import java.util.List;

/** Turns Canvas data and the user's local task data into output data, whether freshly fetched or cached. */
final class SyncedCourses {

    private SyncedCourses() {
    }

    static SyncCoursesOutputData toOutputData(CanvasSnapshot snapshot, LocalTaskData localData) {
        List<SyncedCourse> courses = snapshot.courses().stream()
                .map(course -> toOutput(course, snapshot.groupsByCourseId().get(course.getId()),
                        localData))
                .toList();
        return new SyncCoursesOutputData(courses,
                localData.getCustomTasks().stream().map(CustomTaskData::of).toList());
    }

    /**
     * Converts a course and its assignment groups into presenter output data.
     *
     * @param groups the course's assignment groups, or null if they could not be loaded
     */
    private static SyncedCourse toOutput(Course course, List<AssignmentGroup> groups, LocalTaskData localData) {
        List<SyncedGroup> syncedGroups = groups == null ? List.of() : groups.stream()
                .map(group -> new SyncedGroup(group.getName(), group.getWeight(),
                        (group.getAssignments() == null ? List.<Assignment>of() : group.getAssignments()).stream()
                                .map(a -> new SyncedAssignment(a.getId(), a.getName(), a.getDueDate(),
                                        a.getDescription(), a.getPoints(), a.getHtmlUrl(), a.isSubmitted(),
                                        a.isGraded(), localData.getCompletedAssignmentIds().contains(a.getId()),
                                        localData.getCustomDueDates().get(String.valueOf(a.getId())),
                                        localData.getReopenedAssignmentIds().contains(a.getId())))
                                .toList()))
                .toList();
        return new SyncedCourse(course.getId(), course.getFormattedCode(), course.getTitle(),
                groups != null, syncedGroups);
    }
}
