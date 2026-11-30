package csc207.g2.usecase.settings;

public interface UpdateTextSizeOutputBoundary {

    /** The user's new text size was saved. */
    void prepareSuccessView(UpdateTextSizeOutputData outputData);

    /** The text size saved earlier was read at startup. */
    void prepareLoadedView(UpdateTextSizeOutputData outputData);

    void prepareFailView(String errorMessage);
}
