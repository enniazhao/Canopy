package csc207.g2.usecase.settings;

/** Output representing the saved AI Study Assistant model and OpenRouter API key. */
public record UpdateAiSettingsOutputData(AiModelChoice model, String openRouterApiKey) {
}
