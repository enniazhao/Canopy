package csc207.g2.usecase.settings;

import csc207.g2.entities.Configuration;
import lombok.RequiredArgsConstructor;

/** Saves and reports the user's chosen text size while keeping their other settings intact. */
@RequiredArgsConstructor
public class UpdateTextSizeInteractor implements UpdateTextSizeInputBoundary {

    private final UpdateTextSizeOutputBoundary presenter;
    private final SettingsDataAccessInterface configDataAccess;

    @Override
    public void execute(UpdateTextSizeInputData inputData) {
        TextSizeLevel chosen = inputData != null && inputData.textSize() != null
                ? inputData.textSize()
                : TextSizeLevel.DEFAULT;

        Configuration existing = configDataAccess.loadConfig();
        Configuration updated = existing != null ? existing.copy() : new Configuration();
        updated.setTextSize(chosen.toEntity());

        if (!configDataAccess.saveConfig(updated)) {
            presenter.prepareFailView("Couldn't save text size.");
            return;
        }
        presenter.prepareSuccessView(new UpdateTextSizeOutputData(chosen));
    }

    @Override
    public void loadSaved() {
        Configuration saved = configDataAccess.loadConfig();
        TextSizeLevel level = saved != null
                ? TextSizeLevel.fromEntity(saved.effectiveTextSize())
                : TextSizeLevel.DEFAULT;
        presenter.prepareLoadedView(new UpdateTextSizeOutputData(level));
    }
}
