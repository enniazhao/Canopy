package csc207.g2.usecase.settings;

import csc207.g2.entities.Configuration;
import csc207.g2.usecase.ConfigLoader;

/** What updating user preferences needs from configuration storage. */
public interface SettingsDataAccessInterface extends ConfigLoader {

    boolean saveConfig(Configuration config);
}
