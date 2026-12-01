package csc207.g2.usecase.settings;

import csc207.g2.entities.Configuration;
import csc207.g2.entities.OverdueCutoff;
import csc207.g2.entities.TextSize;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class UpdateTextSizeInteractorTest {

    @Test
    void savesNewSizeWhileKeepingOtherSettings() {
        Configuration existing = new Configuration();
        existing.setCanvasDomain("https://canvas.example");
        existing.setApiKey("secret");
        existing.setOverdueCutoff(OverdueCutoff.TWO_WEEKS);
        FakeSettingsStorage storage = new FakeSettingsStorage(existing, true);
        FakePresenter presenter = new FakePresenter();

        new UpdateTextSizeInteractor(presenter, storage)
                .execute(new UpdateTextSizeInputData(TextSizeLevel.EXTRA_LARGE));

        assertEquals(TextSizeLevel.EXTRA_LARGE, presenter.saved.textSize());
        assertNull(presenter.error);
        assertEquals(TextSize.EXTRA_LARGE, storage.config.getTextSize());
        assertEquals("https://canvas.example", storage.config.getCanvasDomain());
        assertEquals("secret", storage.config.getApiKey());
        assertEquals(OverdueCutoff.TWO_WEEKS, storage.config.getOverdueCutoff());
        // The loaded configuration is shared and read-only, so it must not be changed in place.
        assertEquals(TextSize.DEFAULT, existing.getTextSize());
    }

    @Test
    void missingChoiceSavesTheDefault() {
        FakeSettingsStorage storage = new FakeSettingsStorage(new Configuration(), true);
        FakePresenter presenter = new FakePresenter();

        new UpdateTextSizeInteractor(presenter, storage).execute(new UpdateTextSizeInputData(null));

        assertEquals(TextSizeLevel.DEFAULT, presenter.saved.textSize());
        assertEquals(TextSize.DEFAULT, storage.config.getTextSize());
    }

    @Test
    void reportsFailureWhenConfigCannotBeSaved() {
        Configuration existing = new Configuration();
        FakeSettingsStorage storage = new FakeSettingsStorage(existing, false);
        FakePresenter presenter = new FakePresenter();

        new UpdateTextSizeInteractor(presenter, storage)
                .execute(new UpdateTextSizeInputData(TextSizeLevel.LARGE));

        assertNull(presenter.saved);
        assertEquals("Couldn't save text size.", presenter.error);
        assertSame(existing, storage.config);
    }

    @Test
    void loadSavedReportsTheSavedSizeWithoutSaving() {
        Configuration existing = new Configuration();
        existing.setTextSize(TextSize.LARGE);
        FakeSettingsStorage storage = new FakeSettingsStorage(existing, true);
        FakePresenter presenter = new FakePresenter();

        new UpdateTextSizeInteractor(presenter, storage).loadSaved();

        assertEquals(TextSizeLevel.LARGE, presenter.loaded.textSize());
        assertNull(presenter.saved);
        assertEquals(0, storage.saveCount);
    }

    @Test
    void loadSavedFallsBackToDefaultWhenUnset() {
        Configuration existing = new Configuration();
        existing.setTextSize(null);
        FakePresenter presenter = new FakePresenter();

        new UpdateTextSizeInteractor(presenter, new FakeSettingsStorage(existing, true)).loadSaved();

        assertEquals(TextSizeLevel.DEFAULT, presenter.loaded.textSize());
    }

    private static final class FakeSettingsStorage implements SettingsDataAccessInterface {
        private Configuration config;
        private final boolean saveSucceeds;
        private int saveCount;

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
            saveCount++;
            if (saveSucceeds) {
                this.config = config;
            }
            return saveSucceeds;
        }
    }

    private static final class FakePresenter implements UpdateTextSizeOutputBoundary {
        private UpdateTextSizeOutputData saved;
        private UpdateTextSizeOutputData loaded;
        private String error;

        @Override
        public void prepareSuccessView(UpdateTextSizeOutputData outputData) {
            this.saved = outputData;
        }

        @Override
        public void prepareLoadedView(UpdateTextSizeOutputData outputData) {
            this.loaded = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            this.error = errorMessage;
        }
    }
}
