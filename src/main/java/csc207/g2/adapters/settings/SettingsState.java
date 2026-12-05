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
                            AiProviderOption aiProvider,
                            String openRouterApiKey,
                            String notice,
                            String error) {

    public SettingsState(String canvasDomain, String apiKey, String notice, String error) {
        this(canvasDomain, apiKey, OverdueCutoffOption.DEFAULT, TextSizeOption.DEFAULT,
                AiProviderOption.DEFAULT, "", notice, error);
    }

    public SettingsState(String canvasDomain, String apiKey, OverdueCutoffOption overdueCutoff,
                         TextSizeOption textSize, String notice, String error) {
        this(canvasDomain, apiKey, overdueCutoff, textSize, AiProviderOption.DEFAULT, "", notice, error);
    }

    /** The same saved settings, with a failure to announce. */
    public SettingsState failed(String message) {
        return new SettingsState(canvasDomain, apiKey, effectiveOverdueCutoff(), effectiveTextSize(),
                effectiveAiProvider(), safeOpenRouterApiKey(), null, message);
    }

    /** The same settings with updated Canvas credentials and overdue cutoff. */
    public SettingsState withCanvasCredentials(String newDomain, String newApiKey,
                                               OverdueCutoffOption newCutoff, String message) {
        return new SettingsState(newDomain, newApiKey,
                newCutoff != null ? newCutoff : effectiveOverdueCutoff(),
                effectiveTextSize(), effectiveAiProvider(), safeOpenRouterApiKey(), message, null);
    }

    /** The same settings with a new overdue cutoff, and a notice to announce or null. */
    public SettingsState withOverdueCutoff(OverdueCutoffOption cutoff, String message) {
        return new SettingsState(canvasDomain, apiKey, cutoff, effectiveTextSize(),
                effectiveAiProvider(), safeOpenRouterApiKey(), message, null);
    }

    /** The same settings with a new text size, and a notice to announce or null. */
    public SettingsState withTextSize(TextSizeOption size, String message) {
        return new SettingsState(canvasDomain, apiKey, effectiveOverdueCutoff(), size,
                effectiveAiProvider(), safeOpenRouterApiKey(), message, null);
    }

    /** The same settings with a new AI provider and OpenRouter API key, and a notice to announce or null. */
    public SettingsState withAiSettings(AiProviderOption provider, String newOpenRouterKey, String message) {
        return new SettingsState(canvasDomain, apiKey, effectiveOverdueCutoff(), effectiveTextSize(),
                provider != null ? provider : AiProviderOption.DEFAULT,
                newOpenRouterKey != null ? newOpenRouterKey : "",
                message, null);
    }

    /** Clears saved account credentials for logout while keeping the local text size preference. */
    public SettingsState clearedForLogout(String message) {
        return new SettingsState("", "", OverdueCutoffOption.DEFAULT, effectiveTextSize(),
                AiProviderOption.DEFAULT, "", message, null);
    }

    public OverdueCutoffOption effectiveOverdueCutoff() {
        return overdueCutoff != null ? overdueCutoff : OverdueCutoffOption.DEFAULT;
    }

    public TextSizeOption effectiveTextSize() {
        return textSize != null ? textSize : TextSizeOption.DEFAULT;
    }

    public AiProviderOption effectiveAiProvider() {
        return aiProvider != null ? aiProvider : AiProviderOption.DEFAULT;
    }

    public String safeOpenRouterApiKey() {
        return openRouterApiKey != null ? openRouterApiKey : "";
    }
}
