package csc207.g2.adapters.settings;

/**
 * What the settings page shows.
 *
 * @param notice a success message to announce, or null
 * @param error  a failure message to announce, or null
 */
public record SettingsState(String canvasDomain, String apiKey, String notice, String error) {

    /** The same saved connection, with a failure to announce. */
    public SettingsState failed(String message) {
        return new SettingsState(canvasDomain, apiKey, null, message);
    }
}
