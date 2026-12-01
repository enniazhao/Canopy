package csc207.g2.adapters.settings;

import csc207.g2.usecase.settings.TextSizeLevel;
import csc207.g2.usecase.settings.UpdateTextSizeInputBoundary;
import csc207.g2.usecase.settings.UpdateTextSizeInputData;
import lombok.RequiredArgsConstructor;

/** Saves the user's chosen text size from Settings, and reads the saved one at startup. */
@RequiredArgsConstructor
public class UpdateTextSizeController {

    private final UpdateTextSizeInputBoundary interactor;

    public void execute(TextSizeOption option) {
        TextSizeLevel level = option != null ? option.getLevel() : TextSizeLevel.DEFAULT;
        interactor.execute(new UpdateTextSizeInputData(level));
    }

    public void loadSaved() {
        interactor.loadSaved();
    }
}
