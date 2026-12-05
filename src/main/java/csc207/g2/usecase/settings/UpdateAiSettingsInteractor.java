package csc207.g2.usecase.settings;

import csc207.g2.entities.Configuration;
import lombok.RequiredArgsConstructor;

/**
 * Saves and loads the user's chosen AI model and OpenRouter API key while keeping
 * Canvas credentials and other preferences intact.
 */
@RequiredArgsConstructor
public class UpdateAiSettingsInteractor implements UpdateAiSettingsInputBoundary {

    private final UpdateAiSettingsOutputBoundary presenter;
    private final SettingsDataAccessInterface configDataAccess;

    @Override
    public void execute(UpdateAiSettingsInputData inputData) {
        AiModelChoice chosen = inputData != null && inputData.model() != null
                ? inputData.model()
                : AiModelChoice.DEFAULT;
        String rawKey = inputData != null ? inputData.openRouterApiKey() : null;
        String normalizedKey = rawKey == null || rawKey.isBlank() ? null : rawKey.strip();

        Configuration existing = configDataAccess.loadConfig();
        Configuration updated = existing != null ? existing.copy() : new Configuration();
        updated.setAiModel(chosen.toEntity());
        updated.setOpenRouterApiKey(normalizedKey);

        if (!configDataAccess.saveConfig(updated)) {
            presenter.prepareFailView("Couldn't save AI assistant settings.");
            return;
        }
        presenter.prepareSuccessView(new UpdateAiSettingsOutputData(chosen, normalizedKey));
    }

    @Override
    public void loadSaved() {
        Configuration saved = configDataAccess.loadConfig();
        AiModelChoice model = saved != null
                ? AiModelChoice.fromEntity(saved.effectiveAiModel())
                : AiModelChoice.DEFAULT;
        String apiKey = saved != null ? saved.getOpenRouterApiKey() : null;
        presenter.prepareLoadedView(new UpdateAiSettingsOutputData(model, apiKey));
    }
}
