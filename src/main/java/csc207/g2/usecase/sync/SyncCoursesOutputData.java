package csc207.g2.usecase.sync;

import csc207.g2.entities.AssignmentGroup;
import csc207.g2.entities.Course;
import csc207.g2.usecase.tasks.CustomTaskData;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @param courses                    the user's courses, in the order Canvas returned them
 * @param assignmentGroupsByCourseId each course's assignment groups (with their assignments), keyed by course id
 * @param failedCourses              courses whose assignments could not be loaded
 * @param completedAssignmentIds     Canvas assignments the user has checked off
 * @param customTasks                the user's saved personal tasks
 */
public record SyncCoursesOutputData(List<Course> courses,
                                    Map<Integer, List<AssignmentGroup>> assignmentGroupsByCourseId,
                                    List<Course> failedCourses,
                                    Set<Integer> completedAssignmentIds,
                                    List<CustomTaskData> customTasks) { }
