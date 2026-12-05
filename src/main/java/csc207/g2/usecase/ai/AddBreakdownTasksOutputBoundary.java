package csc207.g2.usecase.ai;

/** Output boundary for reporting the result of saving AI subtasks as custom tasks. */
public interface AddBreakdownTasksOutputBoundary {

    void prepareSuccessView(AddBreakdownTasksOutputData outputData);

    void prepareFailView(String errorMessage);
}
