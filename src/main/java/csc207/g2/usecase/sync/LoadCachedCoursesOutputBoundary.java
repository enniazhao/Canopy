package csc207.g2.usecase.sync;

public interface LoadCachedCoursesOutputBoundary {

    /** Shows courses from the last sync; they may be out of date. */
    void prepareCachedView(SyncCoursesOutputData outputData);
}
