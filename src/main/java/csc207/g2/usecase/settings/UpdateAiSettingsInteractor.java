package csc207.g2.usecase.settings;

import csc207.g2.entities.Configuration;
import lombok.RequiredArgsConstructor;

/**
 * Saves and loads the user's chosen AI model provider and OpenRouter API key while keeping
 * Canvas credentials and other preferences intact.
 */
@RequiredArgsConstructor
public class UpdateAiSettingsInteractor implements UpdateAiSettingsInputBoundary {

    private final UpdateAiSettingsOutputBoundary presenter;
    private final SettingsDataAccessInterface configDataAccess;

    @Override
    public void execute(UpdateAiSettingsInputData inputData) {
        AiProviderChoice chosen = inputData != null && inputData.provider() != null
                ? inputData.provider()
                : AiProviderChoice.DEFAULT;
        String rawKey = inputData != null ? inputData.openRouterApiKey() : null;
        String normalizedKey = rawKey == null || rawKey.isBlank() ? null : rawKey.strip();

        Configuration existing = configDataAccess.loadConfig();
        Configuration updated = existing != null ? existing.copy() : new Configuration();
        updated.setAiProvider(chosen.toEntity());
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
        AiProviderChoice provider = saved != null
                ? AiProviderChoice.fromEntity(saved.effectiveAiProvider())
                : AiProviderChoice.DEFAULT;
        String apiKey = saved != null ? saved.getOpenRouterApiKey() : null;
        presenter.prepareLoadedView(new UpdateAiSettingsOutputData(provider, apiKey));
    }
}
