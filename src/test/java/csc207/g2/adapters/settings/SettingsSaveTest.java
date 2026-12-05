package csc207.g2.adapters.settings;

import csc207.g2.adapters.ViewManagerModel;
import csc207.g2.adapters.dashboard.DashboardViewModel;
import csc207.g2.adapters.logout.LogoutPresenter;
import csc207.g2.entities.AiModel;
import csc207.g2.entities.OverdueCutoff;
import csc207.g2.entities.TextSize;
import csc207.g2.framework.storage.JsonConfigDataAccess;
import csc207.g2.usecase.login.LoginInputData;
import csc207.g2.usecase.login.LoginInteractor;
import csc207.g2.usecase.logout.LogoutInteractor;
import csc207.g2.usecase.settings.UpdateAiSettingsInteractor;
import csc207.g2.usecase.settings.UpdateOverdueLimitInteractor;
import csc207.g2.usecase.settings.UpdateTextSizeInteractor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SettingsSaveTest {

    @TempDir
    Path directory;

    private final SettingsViewModel settings = new SettingsViewModel();
    private final DashboardViewModel dashboard = new DashboardViewModel();

    @Test
    void savingAddsHttpsToTheCanvasUrl() {
        JsonConfigDataAccess config = save(true);

        assertEquals("Saved Canvas credentials.", settings.getState().notice());
        assertEquals("https://q.utoronto.ca", settings.getState().canvasDomain());
        assertEquals("https://q.utoronto.ca", config.loadConfig().getCanvasDomain());
    }

    @Test
    void rejectedCredentialsAreNotSaved() {
        JsonConfigDataAccess config = save(false);

        assertNull(config.loadConfig().getCanvasDomain());
        assertTrue(settings.getState().error().startsWith("Couldn't save Canvas credentials"));
    }

    @Test
    void updatingOverdueLimitPersistsAndPreservesCredentials() {
        JsonConfigDataAccess config = save(true);
        UpdateOverdueLimitController controller = new UpdateOverdueLimitController(
                new UpdateOverdueLimitInteractor(new UpdateOverdueLimitPresenter(settings, dashboard), config));

        controller.execute(OverdueCutoffOption.TWO_WEEKS);

        assertEquals(OverdueCutoffOption.TWO_WEEKS, settings.getState().overdueCutoff());
        assertEquals(OverdueCutoffOption.TWO_WEEKS, dashboard.getOverdueCutoff());
        assertEquals("Saved overdue setting.", settings.getState().notice());
        assertEquals(OverdueCutoff.TWO_WEEKS, config.loadConfig().effectiveOverdueCutoff());
        assertEquals("https://q.utoronto.ca", config.loadConfig().getCanvasDomain());
        assertEquals("token", config.loadConfig().getApiKey());

        // Saving Canvas credentials later must keep the chosen overdue cutoff.
        new LoginInteractor(new SettingsPresenter(settings), config, candidate -> true)
                .execute(new LoginInputData("q.utoronto.ca", "new-token"));
        assertEquals(OverdueCutoff.TWO_WEEKS, config.loadConfig().effectiveOverdueCutoff());
        assertEquals(OverdueCutoffOption.TWO_WEEKS, settings.getState().overdueCutoff());
    }

    @Test
    void textSizePersistsAndSurvivesOtherSettingsChanges() {
        JsonConfigDataAccess config = save(true);
        UpdateTextSizeController textSize = new UpdateTextSizeController(
                new UpdateTextSizeInteractor(new UpdateTextSizePresenter(settings), config));

        textSize.execute(TextSizeOption.LARGE);

        assertEquals(TextSizeOption.LARGE, settings.getState().textSize());
        assertEquals("Saved text size.", settings.getState().notice());
        assertEquals(TextSize.LARGE, config.loadConfig().effectiveTextSize());
        assertEquals("https://q.utoronto.ca", settings.getState().canvasDomain());
        assertEquals("token", config.loadConfig().getApiKey());

        // Changing the overdue cutoff or the Canvas credentials must keep the chosen text size.
        new UpdateOverdueLimitController(new UpdateOverdueLimitInteractor(
                new UpdateOverdueLimitPresenter(settings, dashboard), config)).execute(OverdueCutoffOption.NEVER);
        assertEquals(TextSize.LARGE, config.loadConfig().effectiveTextSize());
        assertEquals(TextSizeOption.LARGE, settings.getState().textSize());

        new LoginInteractor(new SettingsPresenter(settings), config, candidate -> true)
                .execute(new LoginInputData("q.utoronto.ca", "new-token"));
        assertEquals(TextSize.LARGE, config.loadConfig().effectiveTextSize());
        assertEquals(TextSizeOption.LARGE, settings.getState().textSize());
        assertEquals(OverdueCutoff.NEVER, config.loadConfig().effectiveOverdueCutoff());
    }

    @Test
    void savedTextSizeIsLoadedWithoutANotice() {
        JsonConfigDataAccess config = new JsonConfigDataAccess(directory.resolve("config.json"));
        new UpdateTextSizeController(new UpdateTextSizeInteractor(new UpdateTextSizePresenter(settings), config))
                .execute(TextSizeOption.EXTRA_LARGE);

        SettingsViewModel freshSettings = new SettingsViewModel();
        new UpdateTextSizeController(new UpdateTextSizeInteractor(new UpdateTextSizePresenter(freshSettings),
                new JsonConfigDataAccess(directory.resolve("config.json")))).loadSaved();

        assertEquals(TextSizeOption.EXTRA_LARGE, freshSettings.getState().textSize());
        assertNull(freshSettings.getState().notice());
        assertNull(freshSettings.getState().error());
    }

    @Test
    void loggingOutKeepsTheTextSize() {
        JsonConfigDataAccess config = save(true);
        new UpdateTextSizeController(new UpdateTextSizeInteractor(new UpdateTextSizePresenter(settings), config))
                .execute(TextSizeOption.SMALL);

        new LogoutInteractor(new LogoutPresenter(settings, new ViewManagerModel(), dashboard), config, () -> true)
                .execute();

        assertEquals("", settings.getState().canvasDomain());
        assertEquals(TextSizeOption.SMALL, settings.getState().textSize());
        assertNull(config.loadConfig().getApiKey());
        assertEquals(TextSize.SMALL, config.loadConfig().effectiveTextSize());
    }

    @Test
    void aiSettingsPersistAndSurviveOtherSettingsChangesAndClearOnLogout() {
        JsonConfigDataAccess config = save(true);
        UpdateAiSettingsController aiController = new UpdateAiSettingsController(
                new UpdateAiSettingsInteractor(new UpdateAiSettingsPresenter(settings), config));

        aiController.execute(AiModelOption.CLAUDE_OPUS_5_5, "sk-or-v1-test");

        assertEquals(AiModelOption.CLAUDE_OPUS_5_5, settings.getState().effectiveAiModel());
        assertEquals("sk-or-v1-test", settings.getState().safeOpenRouterApiKey());
        assertEquals(AiModel.CLAUDE_OPUS_5_5, config.loadConfig().effectiveAiModel());
        assertEquals("sk-or-v1-test", config.loadConfig().getOpenRouterApiKey());

        // Saving overdue limit or Canvas credentials must preserve AI settings.
        new UpdateOverdueLimitController(new UpdateOverdueLimitInteractor(
                new UpdateOverdueLimitPresenter(settings, dashboard), config)).execute(OverdueCutoffOption.NEVER);
        new LoginInteractor(new SettingsPresenter(settings), config, candidate -> true)
                .execute(new LoginInputData("q.utoronto.ca", "new-token"));

        assertEquals(AiModelOption.CLAUDE_OPUS_5_5, settings.getState().effectiveAiModel());
        assertEquals("sk-or-v1-test", settings.getState().safeOpenRouterApiKey());
        assertEquals("sk-or-v1-test", config.loadConfig().getOpenRouterApiKey());

        // Logging out clears account credentials including OpenRouter key.
        new LogoutInteractor(new LogoutPresenter(settings, new ViewManagerModel(), dashboard), config, () -> true)
                .execute();
        assertEquals("", settings.getState().safeOpenRouterApiKey());
        assertNull(config.loadConfig().getOpenRouterApiKey());
    }

    @Test
    void configSavedWithOldProviderFieldOrUnknownModelFallsBackToDefaultModel() throws Exception {
        Path file = directory.resolve("config.json");
        Files.writeString(file, """
                {"canvasDomain": "https://q.utoronto.ca", "openRouterApiKey": "sk-or-v1-old", "aiProvider": "OPENAI"}
                """);
        JsonConfigDataAccess oldConfig = new JsonConfigDataAccess(file);
        assertEquals(AiModel.DEFAULT, oldConfig.loadConfig().effectiveAiModel());
        assertEquals("sk-or-v1-old", oldConfig.loadConfig().getOpenRouterApiKey());

        Files.writeString(file, """
                {"openRouterApiKey": "sk-or-v1-old", "aiModel": "GPT_4O_MINI"}
                """);
        JsonConfigDataAccess unknownModel = new JsonConfigDataAccess(file);
        assertEquals(AiModel.DEFAULT, unknownModel.loadConfig().effectiveAiModel());
        assertEquals("sk-or-v1-old", unknownModel.loadConfig().getOpenRouterApiKey());
    }

    private JsonConfigDataAccess save(boolean accepted) {
        JsonConfigDataAccess config = new JsonConfigDataAccess(directory.resolve("config.json"));
        new LoginInteractor(new SettingsPresenter(settings), config, candidate -> accepted)
                .execute(new LoginInputData("q.utoronto.ca/", "token"));
        return config;
    }
}
