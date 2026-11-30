package csc207.g2.usecase.sync;

import java.util.Optional;

public final class InMemoryCourseCache implements SyncCacheDataAccessInterface, LoadCachedCoursesDataAccessInterface {
    public CanvasSnapshot saved;
    /** Thrown by both methods when set. */
    public RuntimeException failure;

    @Override
    public void saveSnapshot(CanvasSnapshot snapshot) {
        if (failure != null) {
            throw failure;
        }
        saved = snapshot;
    }

    @Override
    public Optional<CanvasSnapshot> loadSnapshot() {
        if (failure != null) {
            throw failure;
        }
        return Optional.ofNullable(saved);
    }
}
