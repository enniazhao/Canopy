package csc207.g2.framework.storage;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import csc207.g2.usecase.logout.LogoutCacheDataAccessInterface;
import csc207.g2.usecase.sync.CanvasSnapshot;
import csc207.g2.usecase.sync.LoadCachedCoursesDataAccessInterface;
import csc207.g2.usecase.sync.SyncCacheDataAccessInterface;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Objects;
import java.util.Optional;

/** Keeps the last synced Canvas data in a JSON file, so it can be shown before the next sync finishes. */
public class JsonCourseCacheDataAccess implements SyncCacheDataAccessInterface,
        LoadCachedCoursesDataAccessInterface, LogoutCacheDataAccessInterface {
    private static final Gson GSON = new Gson();

    private final Path cacheFile;

    public JsonCourseCacheDataAccess() {
        this(Path.of("canvas-cache.json"));
    }

    public JsonCourseCacheDataAccess(Path cacheFile) {
        this.cacheFile = cacheFile.toAbsolutePath();
    }

    @Override
    public synchronized void saveSnapshot(CanvasSnapshot snapshot) {
        Objects.requireNonNull(snapshot, "snapshot");
        try {
            Path temporaryFile = Files.createTempFile(cacheFile.getParent(), ".canvas-cache-", ".tmp");
            try {
                Files.writeString(temporaryFile, GSON.toJson(snapshot));
                Files.move(temporaryFile, cacheFile,
                        StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } finally {
                Files.deleteIfExists(temporaryFile);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Could not write " + cacheFile, e);
        }
    }

    @Override
    public synchronized Optional<CanvasSnapshot> loadSnapshot() {
        CanvasSnapshot snapshot;
        try {
            snapshot = GSON.fromJson(Files.readString(cacheFile), CanvasSnapshot.class);
        } catch (IOException | JsonParseException e) {
            // A missing or damaged cache is the same as no cache: the next sync rewrites it.
            return Optional.empty();
        }
        if (snapshot == null || snapshot.courses() == null || snapshot.groupsByCourseId() == null
                || snapshot.courses().contains(null)) {
            return Optional.empty();
        }
        return Optional.of(snapshot);
    }

    @Override
    public synchronized boolean clearSnapshot() {
        try {
            Files.deleteIfExists(cacheFile);
        } catch (IOException e) {
            return false;
        }
        return true;
    }
}
