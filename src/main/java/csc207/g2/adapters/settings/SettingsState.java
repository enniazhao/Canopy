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
                            String notice,
                            String error) {

    public SettingsState(String canvasDomain, String apiKey, String notice, String error) {
        this(canvasDomain, apiKey, OverdueCutoffOption.DEFAULT, TextSizeOption.DEFAULT, notice, error);
    }

    /** The same saved settings, with a failure to announce. */
    public SettingsState failed(String message) {
        return new SettingsState(canvasDomain, apiKey, effectiveOverdueCutoff(), effectiveTextSize(), null, message);
    }

    /** The same settings with a new text size, and a notice to announce or null. */
    public SettingsState withTextSize(TextSizeOption size, String message) {
        return new SettingsState(canvasDomain, apiKey, effectiveOverdueCutoff(), size, message, null);
    }

    public OverdueCutoffOption effectiveOverdueCutoff() {
        return overdueCutoff != null ? overdueCutoff : OverdueCutoffOption.DEFAULT;
    }

    public TextSizeOption effectiveTextSize() {
        return textSize != null ? textSize : TextSizeOption.DEFAULT;
    }
}
