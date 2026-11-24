package csc207.g2.adapters.sync;

import csc207.g2.usecase.sync.SyncCoursesInputBoundary;

public class SyncController {

    private final SyncCoursesInputBoundary syncInteractor;

    public SyncController(SyncCoursesInputBoundary syncInteractor) {
        this.syncInteractor = syncInteractor;
    }

    public void onSyncClicked() {
        syncInteractor.execute();
    }
}