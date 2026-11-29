package csc207.g2.usecase.sync;

import csc207.g2.entities.AssignmentGroup;
import csc207.g2.entities.Course;
import csc207.g2.entities.TaskFilter.Kind;

import java.util.List;
import java.util.Map;

/**
 * @param courses                    the user's courses, in the order Canvas returned them
 * @param assignmentGroupsByCourseId each course's assignment groups (with their assignments), keyed by course id
 * @param counts                     task counts for the sidebar
 * @param failedCourses              courses whose assignments could not be loaded
 */
public record SyncCoursesOutputData(List<Course> courses,
                                    Map<Integer, List<AssignmentGroup>> assignmentGroupsByCourseId,
                                    Map<Kind, Integer> counts,
                                    List<Course> failedCourses) { }
