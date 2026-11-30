package csc207.g2.adapters.settings;

import csc207.g2.adapters.dashboard.DashboardViewModel;
import csc207.g2.entities.OverdueCutoff;
import csc207.g2.framework.storage.JsonConfigDataAccess;
import csc207.g2.usecase.login.LoginInputData;
import csc207.g2.usecase.login.LoginInteractor;
import csc207.g2.usecase.settings.UpdateOverdueLimitInteractor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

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

    private JsonConfigDataAccess save(boolean accepted) {
        JsonConfigDataAccess config = new JsonConfigDataAccess(directory.resolve("config.json"));
        new LoginInteractor(new SettingsPresenter(settings), config, candidate -> accepted)
                .execute(new LoginInputData("q.utoronto.ca/", "token"));
        return config;
    }
}
