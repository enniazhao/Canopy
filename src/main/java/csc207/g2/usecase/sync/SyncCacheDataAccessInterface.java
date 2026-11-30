package csc207.g2.usecase.sync;

/** What syncing needs from the local cache of Canvas data. */
public interface SyncCacheDataAccessInterface {

    /** Replaces the cached Canvas data with the given snapshot. */
    void saveSnapshot(CanvasSnapshot snapshot);
}
