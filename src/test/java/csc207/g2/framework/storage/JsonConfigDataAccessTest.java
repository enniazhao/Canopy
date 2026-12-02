package csc207.g2.framework.storage;

import csc207.g2.entities.Configuration;
import csc207.g2.entities.OverdueCutoff;
import csc207.g2.entities.TextSize;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JsonConfigDataAccessTest {

    @TempDir
    private Path configDirectory;

    @Test
    void loadConfigReusesTheFirstRead() throws IOException {
        Path configFile = configDirectory.resolve("config.json");
        Files.writeString(configFile, """
                {"canvasDomain":"https://canvas.example","apiKey":"saved-token"}
                """);
        JsonConfigDataAccess store = new JsonConfigDataAccess(configFile);

        Configuration loaded = store.loadConfig();
        assertEquals("https://canvas.example", loaded.getCanvasDomain());
        assertEquals("saved-token", loaded.getApiKey());
        Files.delete(configFile);

        assertSame(loaded, store.loadConfig());
    }

    @Test
    void saveAndClearUpdateTheCacheAndDisk() {
        Path configFile = configDirectory.resolve("config.json");
        JsonConfigDataAccess store = new JsonConfigDataAccess(configFile);
        Configuration empty = store.loadConfig();
        assertNull(empty.getApiKey());
        assertSame(empty, store.loadConfig());

        Configuration candidate = new Configuration();
        candidate.setCanvasDomain("https://canvas.example");
        candidate.setApiKey("saved-token");
        assertTrue(store.saveConfig(candidate));
        assertSame(candidate, store.loadConfig());
        assertEquals(candidate, new JsonConfigDataAccess(configFile).loadConfig());

        store.clearConfig();
        Configuration cleared = store.loadConfig();
        assertNull(cleared.getApiKey());
        assertNull(cleared.getCanvasDomain());
        assertEquals(cleared, new JsonConfigDataAccess(configFile).loadConfig());
    }

    @Test
    void failedSaveKeepsTheCachedConfiguration() throws IOException {
        Path configFile = configDirectory.resolve("config.json");
        JsonConfigDataAccess store = new JsonConfigDataAccess(configFile);
        Configuration cached = store.loadConfig();
        Files.createDirectory(configFile);

        assertFalse(store.saveConfig("https://canvas.example", "unsaved-token"));
        assertSame(cached, store.loadConfig());
    }

    @Test
    void malformedConfigFileReturnsEmptyConfiguration() throws IOException {
        Path configFile = configDirectory.resolve("config.json");
        Files.writeString(configFile, "{not valid json");
        JsonConfigDataAccess store = new JsonConfigDataAccess(configFile);

        Configuration loaded = store.loadConfig();
        assertNull(loaded.getCanvasDomain());
        assertNull(loaded.getApiKey());
        assertEquals(OverdueCutoff.ONE_MONTH, loaded.effectiveOverdueCutoff());
    }

    @Test
    void missingOverdueCutoffDefaultsToOneMonthAndCustomValuePersists() throws IOException {
        Path configFile = configDirectory.resolve("config.json");
        Files.writeString(configFile, """
                {"canvasDomain":"https://canvas.example","apiKey":"saved-token"}
                """);
        JsonConfigDataAccess store = new JsonConfigDataAccess(configFile);

        Configuration loaded = store.loadConfig();
        assertEquals(OverdueCutoff.ONE_MONTH, loaded.effectiveOverdueCutoff());

        Configuration updated = new Configuration();
        updated.setCanvasDomain("https://canvas.example");
        updated.setApiKey("saved-token");
        updated.setOverdueCutoff(OverdueCutoff.NEVER);
        assertTrue(store.saveConfig(updated));

        assertEquals(OverdueCutoff.NEVER, new JsonConfigDataAccess(configFile).loadConfig().effectiveOverdueCutoff());
    }

    @Test
    void configSavedBeforeTextSizeExistedUsesTheDefaultSize() throws IOException {
        Path configFile = configDirectory.resolve("config.json");
        Files.writeString(configFile, """
                {"canvasDomain":"https://canvas.example","apiKey":"saved-token","overdueCutoff":"NEVER"}
                """);

        assertEquals(TextSize.DEFAULT, new JsonConfigDataAccess(configFile).loadConfig().effectiveTextSize());
    }

    @Test
    void clearingKeepsTheTextSize() {
        Path configFile = configDirectory.resolve("config.json");
        JsonConfigDataAccess store = new JsonConfigDataAccess(configFile);
        Configuration saved = new Configuration();
        saved.setCanvasDomain("https://canvas.example");
        saved.setApiKey("saved-token");
        saved.setOverdueCutoff(OverdueCutoff.NEVER);
        saved.setTextSize(TextSize.EXTRA_LARGE);
        assertTrue(store.saveConfig(saved));

        assertTrue(store.clearConfig());

        Configuration cleared = new JsonConfigDataAccess(configFile).loadConfig();
        assertNull(cleared.getCanvasDomain());
        assertNull(cleared.getApiKey());
        assertEquals(OverdueCutoff.DEFAULT, cleared.effectiveOverdueCutoff());
        assertEquals(TextSize.EXTRA_LARGE, cleared.effectiveTextSize());
    }
}
