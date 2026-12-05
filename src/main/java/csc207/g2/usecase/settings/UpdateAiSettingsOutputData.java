package csc207.g2.usecase.settings;

/** Output representing the saved AI Study Assistant provider and OpenRouter API key. */
public record UpdateAiSettingsOutputData(AiProviderChoice provider, String openRouterApiKey) {
}
