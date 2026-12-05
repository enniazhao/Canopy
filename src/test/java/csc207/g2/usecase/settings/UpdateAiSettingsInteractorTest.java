package csc207.g2.usecase.settings;

import csc207.g2.entities.AiProvider;
import csc207.g2.entities.Configuration;
import csc207.g2.entities.OverdueCutoff;
import csc207.g2.entities.TextSize;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class UpdateAiSettingsInteractorTest {

    @Test
    void savesProviderAndKeyWhilePreservingOtherSettings() {
        InMemorySettingsDao dao = new InMemorySettingsDao();
        dao.stored.setCanvasDomain("https://q.utoronto.ca");
        dao.stored.setApiKey("canvas-token");
        dao.stored.setOverdueCutoff(OverdueCutoff.TWO_WEEKS);
        dao.stored.setTextSize(TextSize.LARGE);

        RecordingPresenter presenter = new RecordingPresenter();
        new UpdateAiSettingsInteractor(presenter, dao)
                .execute(new UpdateAiSettingsInputData(AiProviderChoice.CLAUDE, "  sk-or-v1-secret  "));

        assertNull(presenter.error);
        assertEquals(AiProviderChoice.CLAUDE, presenter.saved.provider());
        assertEquals("sk-or-v1-secret", presenter.saved.openRouterApiKey());
        assertEquals(AiProvider.CLAUDE, dao.stored.effectiveAiProvider());
        assertEquals("sk-or-v1-secret", dao.stored.getOpenRouterApiKey());
        assertEquals("https://q.utoronto.ca", dao.stored.getCanvasDomain());
        assertEquals("canvas-token", dao.stored.getApiKey());
        assertEquals(OverdueCutoff.TWO_WEEKS, dao.stored.effectiveOverdueCutoff());
        assertEquals(TextSize.LARGE, dao.stored.effectiveTextSize());
    }

    @Test
    void blankKeyClearsSavedKey() {
        InMemorySettingsDao dao = new InMemorySettingsDao();
        dao.stored.setOpenRouterApiKey("sk-or-v1-old");

        RecordingPresenter presenter = new RecordingPresenter();
        new UpdateAiSettingsInteractor(presenter, dao)
                .execute(new UpdateAiSettingsInputData(AiProviderChoice.GEMINI, "   "));

        assertNull(presenter.error);
        assertNull(dao.stored.getOpenRouterApiKey());
        assertNull(presenter.saved.openRouterApiKey());
        assertEquals(AiProvider.GEMINI, dao.stored.effectiveAiProvider());
    }

    @Test
    void loadSavedReportsStoredProviderAndKey() {
        InMemorySettingsDao dao = new InMemorySettingsDao();
        dao.stored.setAiProvider(AiProvider.GEMINI);
        dao.stored.setOpenRouterApiKey("sk-or-v1-saved");

        RecordingPresenter presenter = new RecordingPresenter();
        new UpdateAiSettingsInteractor(presenter, dao).loadSaved();

        assertEquals(AiProviderChoice.GEMINI, presenter.loaded.provider());
        assertEquals("sk-or-v1-saved", presenter.loaded.openRouterApiKey());
        assertNull(presenter.saved);
        assertNull(presenter.error);
    }

    @Test
    void failedSaveCallsFailView() {
        InMemorySettingsDao dao = new InMemorySettingsDao();
        dao.acceptSave = false;

        RecordingPresenter presenter = new RecordingPresenter();
        new UpdateAiSettingsInteractor(presenter, dao)
                .execute(new UpdateAiSettingsInputData(AiProviderChoice.OPENAI, "sk-or-v1-key"));

        assertEquals("Couldn't save AI assistant settings.", presenter.error);
        assertNull(presenter.saved);
    }

    private static final class InMemorySettingsDao implements SettingsDataAccessInterface {
        private Configuration stored = new Configuration();
        private boolean acceptSave = true;

        @Override
        public Configuration loadConfig() {
            return stored;
        }

        @Override
        public boolean saveConfig(Configuration config) {
            if (!acceptSave) {
                return false;
            }
            this.stored = config;
            return true;
        }
    }

    private static final class RecordingPresenter implements UpdateAiSettingsOutputBoundary {
        private UpdateAiSettingsOutputData saved;
        private UpdateAiSettingsOutputData loaded;
        private String error;

        @Override
        public void prepareSuccessView(UpdateAiSettingsOutputData outputData) {
            this.saved = outputData;
        }

        @Override
        public void prepareLoadedView(UpdateAiSettingsOutputData outputData) {
            this.loaded = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            this.error = errorMessage;
        }
    }
}
