package csc207.g2.usecase.settings;

/** Input boundary for saving and loading AI Study Assistant settings. */
public interface UpdateAiSettingsInputBoundary {

    void execute(UpdateAiSettingsInputData inputData);

    /** Loads the saved AI settings without emitting a save toast. */
    void loadSaved();
}
