package csc207.g2.adapters.settings;

import csc207.g2.usecase.settings.UpdateAiSettingsOutputBoundary;
import csc207.g2.usecase.settings.UpdateAiSettingsOutputData;
import lombok.RequiredArgsConstructor;

/** Puts the saved AI Study Assistant provider and OpenRouter key into {@link SettingsViewModel}. */
@RequiredArgsConstructor
public class UpdateAiSettingsPresenter implements UpdateAiSettingsOutputBoundary {

    private final SettingsViewModel settingsViewModel;

    @Override
    public void prepareSuccessView(UpdateAiSettingsOutputData outputData) {
        AiProviderOption provider = AiProviderOption.fromChoice(outputData.provider());
        String key = outputData.openRouterApiKey() != null ? outputData.openRouterApiKey() : "";
        String notice = key.isBlank()
                ? "Cleared OpenRouter API key."
                : "Saved AI Study Assistant settings (" + provider + ").";
        settingsViewModel.update(settingsViewModel.getState().withAiSettings(provider, key, notice));
    }

    @Override
    public void prepareLoadedView(UpdateAiSettingsOutputData outputData) {
        AiProviderOption provider = AiProviderOption.fromChoice(outputData.provider());
        String key = outputData.openRouterApiKey() != null ? outputData.openRouterApiKey() : "";
        settingsViewModel.update(settingsViewModel.getState().withAiSettings(provider, key, null));
    }

    @Override
    public void prepareFailView(String errorMessage) {
        settingsViewModel.update(settingsViewModel.getState().failed(errorMessage));
    }
}
