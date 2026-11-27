package csc207.g2.framework.storage;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import csc207.g2.entities.Configuration;
import csc207.g2.usecase.ConfigDataAccessInterface;
import lombok.SneakyThrows;

import javax.swing.JOptionPane;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Objects;

public class JsonConfigDataAccess implements ConfigDataAccessInterface {
    private static final Gson GSON = new GsonBuilder()
            .serializeNulls()
            .setPrettyPrinting()
            .create();

    private final Path configFile;
    private Configuration cachedConfig;

    public JsonConfigDataAccess() {
        this(Path.of("config.json"));
    }

    public JsonConfigDataAccess(Path configFile) {
        this.configFile = configFile.toAbsolutePath();
    }

    @SneakyThrows(IOException.class)
    @Override
    public synchronized Configuration loadConfig() {
        if (cachedConfig == null) {
            try {
                cachedConfig = GSON.fromJson(Files.readString(configFile), Configuration.class);
            } catch (NoSuchFileException | JsonParseException ignored) {
                // A new or unreadable installation starts with an empty configuration.
            }
            if (cachedConfig == null) {
                cachedConfig = new Configuration();
            }
        }
        return cachedConfig;
    }

    @Override
    public boolean saveConfig(Configuration config, boolean silent) {
        Objects.requireNonNull(config, "config");
        try {
            writeConfig(config);
        } catch (IOException e) {
            if (!silent) {
                JOptionPane.showMessageDialog(null, "Couldn't save " + configFile + ": " + e.getMessage(),
                        "Canopy", JOptionPane.ERROR_MESSAGE);
            }
            return false;
        }
        if (!silent) {
            JOptionPane.showMessageDialog(null, "Saved to " + configFile, "Canopy",
                    JOptionPane.INFORMATION_MESSAGE);
        }
        return true;
    }

    @Override
    public void clearConfig(boolean silent) {
        saveConfig(new Configuration(), silent);
    }

    private synchronized void writeConfig(Configuration config) throws IOException {
        Path temporaryFile = Files.createTempFile(configFile.getParent(), ".config-", ".tmp");
        try {
            Files.writeString(temporaryFile, GSON.toJson(config));
            Files.move(temporaryFile, configFile, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            cachedConfig = config;
        } finally {
            Files.deleteIfExists(temporaryFile);
        }
    }
}
