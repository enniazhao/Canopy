package csc207.g2.usecase.courses;

import java.util.Set;

/** @param hiddenCourseIds the Canvas ids of every course that is now hidden */
public record SetCourseHiddenOutputData(Set<Integer> hiddenCourseIds) { }
