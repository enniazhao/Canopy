package csc207.g2.usecase;

import csc207.g2.entities.Configuration;

/** Reads the saved configuration. */
public interface ConfigLoader {

    /**
     * Returns the current saved configuration, or an empty configuration if none exists.
     * Callers should treat the returned configuration as read-only.
     */
    Configuration loadConfig();
}
