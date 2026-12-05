package csc207.g2.adapters.settings;

import csc207.g2.usecase.settings.AiProviderChoice;
import csc207.g2.usecase.settings.UpdateAiSettingsInputBoundary;
import csc207.g2.usecase.settings.UpdateAiSettingsInputData;
import lombok.RequiredArgsConstructor;

/** Saves the user's AI provider and OpenRouter API key from Settings, and loads them at startup. */
@RequiredArgsConstructor
public class UpdateAiSettingsController {

    private final UpdateAiSettingsInputBoundary interactor;

    public void execute(AiProviderOption provider, String openRouterApiKey) {
        AiProviderChoice choice = provider != null ? provider.getChoice() : AiProviderChoice.DEFAULT;
        interactor.execute(new UpdateAiSettingsInputData(choice, openRouterApiKey));
    }

    public void loadSaved() {
        interactor.loadSaved();
    }
}
