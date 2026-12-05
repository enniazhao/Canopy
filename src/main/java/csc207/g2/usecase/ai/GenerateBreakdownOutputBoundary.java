package csc207.g2.usecase.ai;

/** Output boundary for presenting an AI study breakdown or a friendly error message. */
public interface GenerateBreakdownOutputBoundary {

    void prepareSuccessView(GenerateBreakdownOutputData outputData);

    void prepareFailView(String errorMessage);
}
