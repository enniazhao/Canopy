package csc207.g2.usecase.settings;

/** Input for updating the AI Study Assistant provider and OpenRouter API key. */
public record UpdateAiSettingsInputData(AiProviderChoice provider, String openRouterApiKey) {
}
