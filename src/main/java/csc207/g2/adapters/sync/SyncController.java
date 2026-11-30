package csc207.g2.adapters.sync;

import csc207.g2.usecase.sync.SyncCoursesInputBoundary;

import java.util.concurrent.atomic.AtomicBoolean;

public class SyncController {

    private final SyncCoursesInputBoundary syncInteractor;
    private final AtomicBoolean running = new AtomicBoolean();

    public SyncController(SyncCoursesInputBoundary syncInteractor) {
        this.syncInteractor = syncInteractor;
    }

    /**
     * Runs a sync, whether the user clicked Sync or the dashboard just opened.
     * Does nothing if a sync is already running, so the two can never overlap.
     */
    public void onSyncClicked() {
        if (!running.compareAndSet(false, true)) {
            return;
        }
        try {
            syncInteractor.execute();
        } finally {
            running.set(false);
        }
    }
}
