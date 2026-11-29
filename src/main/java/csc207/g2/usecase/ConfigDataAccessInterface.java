package csc207.g2.usecase;

import csc207.g2.entities.Configuration;

public interface ConfigDataAccessInterface {

    /**
     * Returns the current saved configuration, or an empty configuration if none exists.
     * Callers should treat the returned configuration as read-only.
     */
    Configuration loadConfig();

    /**
     * Saves the configuration and reports whether it was persisted.
     * After a successful save, callers should treat the configuration as read-only.
     */
    boolean saveConfig(Configuration config);

    default boolean saveConfig(String canvasDomain, String apiKey) {
        Configuration config = new Configuration();
        config.setCanvasDomain(canvasDomain);
        config.setApiKey(apiKey);
        return saveConfig(config);
    }

    /** Removes the saved credentials and reports whether that was persisted. */
    boolean clearConfig();
}
