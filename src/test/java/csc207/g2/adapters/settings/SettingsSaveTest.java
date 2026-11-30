package csc207.g2.adapters.settings;

import csc207.g2.framework.storage.JsonConfigDataAccess;
import csc207.g2.usecase.login.LoginInputData;
import csc207.g2.usecase.login.LoginInteractor;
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

    private JsonConfigDataAccess save(boolean accepted) {
        JsonConfigDataAccess config = new JsonConfigDataAccess(directory.resolve("config.json"));
        new LoginInteractor(new SettingsPresenter(settings), config, candidate -> accepted)
                .execute(new LoginInputData("q.utoronto.ca/", "token"));
        return config;
    }
}
