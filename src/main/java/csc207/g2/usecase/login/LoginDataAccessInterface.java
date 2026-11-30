package csc207.g2.usecase.login;

import csc207.g2.entities.Configuration;
import csc207.g2.usecase.ConfigLoader;

/** What logging in needs from configuration storage. */
public interface LoginDataAccessInterface extends ConfigLoader {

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
}
