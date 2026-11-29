package csc207.g2.usecase.sync;

import csc207.g2.entities.TaskFilter.Kind;

import java.util.List;
import java.util.Map;

public class SyncCoursesInteractor implements SyncCoursesInputBoundary {

    private final SyncCoursesOutputBoundary outputBoundary;

    public SyncCoursesInteractor(SyncCoursesOutputBoundary outputBoundary) {
        this.outputBoundary = outputBoundary;
    }

    @Override
    public void execute() {
        outputBoundary.prepareSyncStarted();

        // Replace with real Canvas data access / interactor logic when ready
        List<String> syncedCourses = List.of("CSC207", "MAT223", "STA247");
        Map<Kind, Integer> counts = Map.of(
                Kind.TODO, 9,
                Kind.ALL, 12,
                Kind.UPCOMING, 8,
                Kind.OVERDUE, 1,
                Kind.COMPLETED, 3
        );

        outputBoundary.prepareSuccessView(new SyncCoursesOutputData(syncedCourses, counts));
    }
}