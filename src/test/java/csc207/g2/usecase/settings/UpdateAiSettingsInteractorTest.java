package csc207.g2.usecase.settings;

import csc207.g2.entities.AiModel;
import csc207.g2.entities.Configuration;
import csc207.g2.entities.OverdueCutoff;
import csc207.g2.entities.TextSize;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class UpdateAiSettingsInteractorTest {

    @Test
    void savesModelAndKeyWhilePreservingOtherSettings() {
        InMemorySettingsDao dao = new InMemorySettingsDao();
        dao.stored.setCanvasDomain("https://q.utoronto.ca");
        dao.stored.setApiKey("canvas-token");
        dao.stored.setOverdueCutoff(OverdueCutoff.TWO_WEEKS);
        dao.stored.setTextSize(TextSize.LARGE);

        RecordingPresenter presenter = new RecordingPresenter();
        new UpdateAiSettingsInteractor(presenter, dao)
                .execute(new UpdateAiSettingsInputData(AiModelChoice.CLAUDE_SONNET_5, "  sk-or-v1-secret  "));

        assertNull(presenter.error);
        assertEquals(AiModelChoice.CLAUDE_SONNET_5, presenter.saved.model());
        assertEquals("sk-or-v1-secret", presenter.saved.openRouterApiKey());
        assertEquals(AiModel.CLAUDE_SONNET_5, dao.stored.effectiveAiModel());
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
                .execute(new UpdateAiSettingsInputData(AiModelChoice.GEMINI_4_CARBON, "   "));

        assertNull(presenter.error);
        assertNull(dao.stored.getOpenRouterApiKey());
        assertNull(presenter.saved.openRouterApiKey());
        assertEquals(AiModel.GEMINI_4_CARBON, dao.stored.effectiveAiModel());
    }

    @Test
    void loadSavedReportsStoredModelAndKey() {
        InMemorySettingsDao dao = new InMemorySettingsDao();
        dao.stored.setAiModel(AiModel.GEMINI_4_CARBON);
        dao.stored.setOpenRouterApiKey("sk-or-v1-saved");

        RecordingPresenter presenter = new RecordingPresenter();
        new UpdateAiSettingsInteractor(presenter, dao).loadSaved();

        assertEquals(AiModelChoice.GEMINI_4_CARBON, presenter.loaded.model());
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
                .execute(new UpdateAiSettingsInputData(AiModelChoice.GPT_6_2_ASTRA, "sk-or-v1-key"));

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
