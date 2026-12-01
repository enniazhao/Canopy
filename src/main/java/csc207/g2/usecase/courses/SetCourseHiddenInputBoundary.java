package csc207.g2.usecase.courses;

public interface SetCourseHiddenInputBoundary {

    /** Hides a course in the sidebar, or shows it again, and saves the choice. */
    void execute(SetCourseHiddenInputData inputData);
}
