package csc207.g2.usecase.settings;

public interface UpdateTextSizeInputBoundary {

    /** Saves the chosen text size. */
    void execute(UpdateTextSizeInputData inputData);

    /** Reports the saved text size without changing it, so it can be applied when the app starts. */
    void loadSaved();
}
