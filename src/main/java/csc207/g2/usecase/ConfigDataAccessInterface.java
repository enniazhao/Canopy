package csc207.g2.usecase;

import csc207.g2.entities.Configuration;

public interface ConfigDataAccessInterface {

    /**
     * Loads the saved configuration, or {@code null} if none exists.
     */
    Configuration loadConfig();

    void saveConfig(Configuration config);

    void clearConfig();
}
