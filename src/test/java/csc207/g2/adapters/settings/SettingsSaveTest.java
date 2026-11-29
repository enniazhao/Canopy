package csc207.g2.adapters.settings;

import csc207.g2.adapters.dashboard.DashboardViewModel;
import csc207.g2.framework.storage.JsonConfigDataAccess;
import csc207.g2.entities.AssignmentGroup;
import csc207.g2.entities.Configuration;
import csc207.g2.entities.Course;
import csc207.g2.usecase.gateway.CanvasDataAccessInterface;
import csc207.g2.usecase.login.LoginInputData;
import csc207.g2.usecase.login.LoginInteractor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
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

        assertTrue(settings.getState());
        assertEquals("https://q.utoronto.ca", config.loadConfig().getCanvasDomain());
    }

    @Test
    void rejectedCredentialsAreNotSaved() {
        JsonConfigDataAccess config = save(false);

        assertFalse(settings.getState());
        assertNull(config.loadConfig().getCanvasDomain());
        assertTrue(dashboard.getErrorMessage().startsWith("Couldn't save Canvas credentials"));
    }

    private JsonConfigDataAccess save(boolean accepted) {
        JsonConfigDataAccess config = new JsonConfigDataAccess(directory.resolve("config.json"));
        CanvasDataAccessInterface canvas = new CanvasDataAccessInterface() {
            @Override
            public List<Course> getCourses() {
                return List.of();
            }

            @Override
            public List<AssignmentGroup> getAssignmentGroups(int id) {
                return List.of();
            }

            @Override
            public boolean validateCredentials(Configuration candidate) {
                return accepted;
            }
        };
        new LoginInteractor(new SettingsPresenter(settings, dashboard), config, canvas)
                .execute(new LoginInputData("q.utoronto.ca/", "token"));
        return config;
    }
}
