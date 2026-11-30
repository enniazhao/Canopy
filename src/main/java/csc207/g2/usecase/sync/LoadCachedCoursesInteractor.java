package csc207.g2.usecase.sync;

import csc207.g2.entities.LocalTaskData;
import csc207.g2.usecase.tasks.LocalTaskDataAccessInterface;
import lombok.RequiredArgsConstructor;

import java.util.Optional;

/** Shows the Canvas data saved by the last sync, so the dashboard has content before the next sync finishes. */
@RequiredArgsConstructor
public class LoadCachedCoursesInteractor implements LoadCachedCoursesInputBoundary {

    private final LoadCachedCoursesOutputBoundary outputBoundary;
    private final LoadCachedCoursesDataAccessInterface cacheDataAccess;
    private final LocalTaskDataAccessInterface localTaskDataAccess;

    @Override
    public void execute() {
        // The cache is only a head start: with nothing usable to show, the coming sync fills the dashboard.
        Optional<CanvasSnapshot> snapshot;
        LocalTaskData localData;
        try {
            snapshot = cacheDataAccess.loadSnapshot();
            if (snapshot.isEmpty()) {
                return;
            }
            localData = localTaskDataAccess.loadLocalData();
        } catch (RuntimeException e) {
            return;
        }
        outputBoundary.prepareCachedView(SyncedCourses.toOutputData(snapshot.get(), localData));
    }
}
