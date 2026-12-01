package csc207.g2.usecase.courses;

/**
 * @param courseId the Canvas id of the course
 * @param hidden   true to hide the course, false to show it again
 */
public record SetCourseHiddenInputData(int courseId, boolean hidden) { }
