package csc207.g2.usecase.sync;

import csc207.g2.entities.Assignment;
import csc207.g2.entities.AssignmentGroup;
import csc207.g2.entities.Course;
import csc207.g2.entities.LocalTaskData;
import csc207.g2.usecase.tasks.CustomTaskData;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Turns Canvas data and the user's local task data into output data, whether freshly fetched or cached. */
final class SyncedCourses {

    private SyncedCourses() {
    }

    static SyncCoursesOutputData toOutputData(CanvasSnapshot snapshot, LocalTaskData localData) {
        Map<Integer, String> codes = uniqueCodes(snapshot.courses());
        List<SyncedCourse> courses = snapshot.courses().stream()
                .map(course -> toOutput(course, codes.get(course.getId()),
                        snapshot.groupsByCourseId().get(course.getId()), localData))
                .toList();
        return new SyncCoursesOutputData(courses,
                localData.getCustomTasks().stream().map(CustomTaskData::of).toList());
    }

    /**
     * Gives each course the code it is shown and filed under. Retaking a course (say MAT136 in summer, then in
     * fall) gives two courses the same short code; finished ones that share a code with another course get
     * their term added, so their tasks and sidebar section stay apart from the current course's.
     */
    private static Map<Integer, String> uniqueCodes(List<Course> courses) {
        Map<String, Integer> uses = new HashMap<>();
        courses.forEach(course -> uses.merge(course.getFormattedCode(), 1, Integer::sum));
        Map<Integer, String> codes = new HashMap<>();
        for (Course course : courses) {
            String code = course.getFormattedCode();
            Course.Term term = course.getTerm();
            if (uses.get(code) > 1 && course.isConcluded() && term != null && term.name() != null) {
                code = code + " (" + term.name() + ")";
            }
            codes.put(course.getId(), code);
        }
        return codes;
    }

    /**
     * Converts a course and its assignment groups into presenter output data.
     *
     * @param code   the code to show the course under
     * @param groups the course's assignment groups, or null if they could not be loaded
     */
    private static SyncedCourse toOutput(Course course, String code, List<AssignmentGroup> groups,
                                         LocalTaskData localData) {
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
        return new SyncedCourse(course.getId(), code, course.getTitle(), groups != null, syncedGroups,
                CourseStatus.of(course));
    }
}
