package csc207.g2.usecase.sync;

import csc207.g2.entities.AssignmentGroup;
import csc207.g2.entities.Course;

import java.util.List;
import java.util.Map;

/**
 * The Canvas data one sync fetched.
 *
 * @param courses          the user's courses, in the order Canvas returned them
 * @param groupsByCourseId each course's assignment groups; a course whose groups could not be read has no entry
 */
public record CanvasSnapshot(List<Course> courses, Map<Integer, List<AssignmentGroup>> groupsByCourseId) { }
