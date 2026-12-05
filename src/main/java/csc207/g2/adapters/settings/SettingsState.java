package csc207.g2.adapters.settings;

/**
 * What the settings page shows.
 *
 * @param notice a success message to announce, or null
 * @param error  a failure message to announce, or null
 */
public record SettingsState(String canvasDomain,
                            String apiKey,
                            OverdueCutoffOption overdueCutoff,
                            TextSizeOption textSize,
                            AiModelOption aiModel,
                            String openRouterApiKey,
                            String notice,
                            String error) {

    public SettingsState(String canvasDomain, String apiKey, String notice, String error) {
        this(canvasDomain, apiKey, OverdueCutoffOption.DEFAULT, TextSizeOption.DEFAULT,
                AiModelOption.DEFAULT, "", notice, error);
    }

    public SettingsState(String canvasDomain, String apiKey, OverdueCutoffOption overdueCutoff,
                         TextSizeOption textSize, String notice, String error) {
        this(canvasDomain, apiKey, overdueCutoff, textSize, AiModelOption.DEFAULT, "", notice, error);
    }

    /** The same saved settings, with a failure to announce. */
    public SettingsState failed(String message) {
        return new SettingsState(canvasDomain, apiKey, effectiveOverdueCutoff(), effectiveTextSize(),
                effectiveAiModel(), safeOpenRouterApiKey(), null, message);
    }

    /** The same settings with updated Canvas credentials and overdue cutoff. */
    public SettingsState withCanvasCredentials(String newDomain, String newApiKey,
                                               OverdueCutoffOption newCutoff, String message) {
        return new SettingsState(newDomain, newApiKey,
                newCutoff != null ? newCutoff : effectiveOverdueCutoff(),
                effectiveTextSize(), effectiveAiModel(), safeOpenRouterApiKey(), message, null);
    }

    /** The same settings with a new overdue cutoff, and a notice to announce or null. */
    public SettingsState withOverdueCutoff(OverdueCutoffOption cutoff, String message) {
        return new SettingsState(canvasDomain, apiKey, cutoff, effectiveTextSize(),
                effectiveAiModel(), safeOpenRouterApiKey(), message, null);
    }

    /** The same settings with a new text size, and a notice to announce or null. */
    public SettingsState withTextSize(TextSizeOption size, String message) {
        return new SettingsState(canvasDomain, apiKey, effectiveOverdueCutoff(), size,
                effectiveAiModel(), safeOpenRouterApiKey(), message, null);
    }

    /** The same settings with a new AI model and OpenRouter API key, and a notice to announce or null. */
    public SettingsState withAiSettings(AiModelOption model, String newOpenRouterKey, String message) {
        return new SettingsState(canvasDomain, apiKey, effectiveOverdueCutoff(), effectiveTextSize(),
                model != null ? model : AiModelOption.DEFAULT,
                newOpenRouterKey != null ? newOpenRouterKey : "",
                message, null);
    }

    /** Clears saved account credentials for logout while keeping the local text size preference. */
    public SettingsState clearedForLogout(String message) {
        return new SettingsState("", "", OverdueCutoffOption.DEFAULT, effectiveTextSize(),
                AiModelOption.DEFAULT, "", message, null);
    }

    public OverdueCutoffOption effectiveOverdueCutoff() {
        return overdueCutoff != null ? overdueCutoff : OverdueCutoffOption.DEFAULT;
    }

    public TextSizeOption effectiveTextSize() {
        return textSize != null ? textSize : TextSizeOption.DEFAULT;
    }

    public AiModelOption effectiveAiModel() {
        return aiModel != null ? aiModel : AiModelOption.DEFAULT;
    }

    public String safeOpenRouterApiKey() {
        return openRouterApiKey != null ? openRouterApiKey : "";
    }
}
