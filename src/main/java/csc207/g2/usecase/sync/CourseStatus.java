package csc207.g2.usecase.sync;

import csc207.g2.entities.Course;

/** Whether a course is being taken now, has finished, or is not a class at all. */
public enum CourseStatus {
    /** Runs in a term that has not ended yet. */
    CURRENT,
    /** Its term has ended. */
    CONCLUDED,
    /** Belongs to no dated term, such as a resource hub or help centre. */
    OUTSIDE_TERMS;

    static CourseStatus of(Course course) {
        if (course.isConcluded()) {
            return CONCLUDED;
        }
        return course.isOutsideTerms() ? OUTSIDE_TERMS : CURRENT;
    }
}
