package csc207.g2.usecase.settings;

/** Output boundary for presenting saved or loaded AI Study Assistant settings. */
public interface UpdateAiSettingsOutputBoundary {

    void prepareSuccessView(UpdateAiSettingsOutputData outputData);

    void prepareLoadedView(UpdateAiSettingsOutputData outputData);

    void prepareFailView(String errorMessage);
}
