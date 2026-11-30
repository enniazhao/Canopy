package csc207.g2.usecase.settings;

import csc207.g2.entities.Configuration;
import csc207.g2.entities.OverdueCutoff;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class UpdateOverdueLimitInteractorTest {

    @Test
    void savesNewLimitWhilePreservingCredentials() {
        Configuration existing = new Configuration();
        existing.setCanvasDomain("https://canvas.example");
        existing.setApiKey("secret");
        FakeSettingsStorage storage = new FakeSettingsStorage(existing, true);
        FakePresenter presenter = new FakePresenter();

        new UpdateOverdueLimitInteractor(presenter, storage)
                .execute(new UpdateOverdueLimitInputData(OverdueLimit.NEVER));

        assertEquals(OverdueLimit.NEVER, presenter.saved.overdueLimit());
        assertNull(presenter.error);
        assertEquals("https://canvas.example", storage.config.getCanvasDomain());
        assertEquals("secret", storage.config.getApiKey());
        assertEquals(OverdueCutoff.NEVER, storage.config.getOverdueCutoff());
    }

    @Test
    void reportsFailureWhenConfigCannotBeSaved() {
        FakeSettingsStorage storage = new FakeSettingsStorage(new Configuration(), false);
        FakePresenter presenter = new FakePresenter();

        new UpdateOverdueLimitInteractor(presenter, storage)
                .execute(new UpdateOverdueLimitInputData(OverdueLimit.ONE_WEEK));

        assertNull(presenter.saved);
        assertEquals("Couldn't save overdue setting.", presenter.error);
    }

    private static final class FakeSettingsStorage implements SettingsDataAccessInterface {
        private Configuration config;
        private final boolean saveSucceeds;

        private FakeSettingsStorage(Configuration config, boolean saveSucceeds) {
            this.config = config;
            this.saveSucceeds = saveSucceeds;
        }

        @Override
        public Configuration loadConfig() {
            return config;
        }

        @Override
        public boolean saveConfig(Configuration config) {
            if (saveSucceeds) {
                this.config = config;
            }
            return saveSucceeds;
        }
    }

    private static final class FakePresenter implements UpdateOverdueLimitOutputBoundary {
        private UpdateOverdueLimitOutputData saved;
        private String error;

        @Override
        public void prepareSuccessView(UpdateOverdueLimitOutputData outputData) {
            this.saved = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            this.error = errorMessage;
        }
    }
}
