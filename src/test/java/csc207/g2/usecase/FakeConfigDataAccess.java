package csc207.g2.usecase;

import csc207.g2.entities.Configuration;

public final class FakeConfigDataAccess implements ConfigDataAccessInterface {
    public boolean saveSucceeds = true;
    public boolean silent;
    public Configuration savedConfig = new Configuration();
    public Configuration saveAttempt;

    @Override
    public Configuration loadConfig() {
        return savedConfig;
    }

    @Override
    public boolean saveConfig(Configuration candidate, boolean silent) {
        saveAttempt = candidate;
        this.silent = silent;
        if (saveSucceeds) {
            savedConfig = candidate;
        }
        return saveSucceeds;
    }

    @Override
    public void clearConfig(boolean silent) {
        throw new UnsupportedOperationException();
    }
}
