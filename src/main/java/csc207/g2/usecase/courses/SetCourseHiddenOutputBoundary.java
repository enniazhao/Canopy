package csc207.g2.usecase.courses;

public interface SetCourseHiddenOutputBoundary {

    void prepareSuccessView(SetCourseHiddenOutputData outputData);

    void prepareFailView(String errorMessage);
}
