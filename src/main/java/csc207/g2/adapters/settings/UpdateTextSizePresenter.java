package csc207.g2.adapters.settings;

import csc207.g2.usecase.settings.UpdateTextSizeOutputBoundary;
import csc207.g2.usecase.settings.UpdateTextSizeOutputData;
import lombok.RequiredArgsConstructor;

/** Puts the saved text size into the settings state, which the views follow. */
@RequiredArgsConstructor
public class UpdateTextSizePresenter implements UpdateTextSizeOutputBoundary {

    private final SettingsViewModel settingsViewModel;

    @Override
    public void prepareSuccessView(UpdateTextSizeOutputData outputData) {
        settingsViewModel.update(settingsViewModel.getState()
                .withTextSize(TextSizeOption.fromLevel(outputData.textSize()), "Saved text size."));
    }

    @Override
    public void prepareLoadedView(UpdateTextSizeOutputData outputData) {
        settingsViewModel.update(settingsViewModel.getState()
                .withTextSize(TextSizeOption.fromLevel(outputData.textSize()), null));
    }

    @Override
    public void prepareFailView(String errorMessage) {
        settingsViewModel.update(settingsViewModel.getState().failed(errorMessage));
    }
}
