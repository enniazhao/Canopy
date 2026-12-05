package csc207.g2.adapters.settings;

import csc207.g2.usecase.settings.AiModelChoice;
import csc207.g2.usecase.settings.UpdateAiSettingsInputBoundary;
import csc207.g2.usecase.settings.UpdateAiSettingsInputData;
import lombok.RequiredArgsConstructor;

/** Saves the user's AI model and OpenRouter API key from Settings, and loads them at startup. */
@RequiredArgsConstructor
public class UpdateAiSettingsController {

    private final UpdateAiSettingsInputBoundary interactor;

    public void execute(AiModelOption model, String openRouterApiKey) {
        AiModelChoice choice = model != null ? model.getChoice() : AiModelChoice.DEFAULT;
        interactor.execute(new UpdateAiSettingsInputData(choice, openRouterApiKey));
    }

    public void loadSaved() {
        interactor.loadSaved();
    }
}
