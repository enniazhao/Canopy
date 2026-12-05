package csc207.g2.usecase.settings;

/** Input for updating the AI Study Assistant model and OpenRouter API key. */
public record UpdateAiSettingsInputData(AiModelChoice model, String openRouterApiKey) {
}
