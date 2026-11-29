package csc207.g2.usecase.sync;

import csc207.g2.entities.AssignmentGroup;
import csc207.g2.entities.Course;
import csc207.g2.entities.TaskFilter.Kind;
import csc207.g2.usecase.gateway.CanvasDataAccessInterface;
import lombok.RequiredArgsConstructor;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
public class SyncCoursesInteractor implements SyncCoursesInputBoundary {

    private final SyncCoursesOutputBoundary outputBoundary;
    private final CanvasDataAccessInterface canvasDataAccess;

    @Override
    public void execute() {
        outputBoundary.prepareSyncStarted();

        // Replace with real counts once filtering is implemented
        Map<Kind, Integer> counts = Map.of(
                Kind.TODO, 9,
                Kind.ALL, 12,
                Kind.UPCOMING, 8,
                Kind.OVERDUE, 1,
                Kind.COMPLETED, 3
        );

        List<Course> syncedCourses;
        Map<Integer, List<AssignmentGroup>> assignmentGroupsByCourseId = new LinkedHashMap<>();
        try {
            syncedCourses = new ArrayList<>(canvasDataAccess.getCourses());
            for (Course course : syncedCourses) {
                assignmentGroupsByCourseId.put(course.getId(), canvasDataAccess.getAssignmentGroups(course.getId()));
            }
        } catch (Exception e) {
            // Catches Exception, not RuntimeException: CanvasDataAccess rethrows IOException via @SneakyThrows.
            String reason = e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
            outputBoundary.prepareFailView("Couldn't sync with Canvas: " + reason);
            return;
        }

        outputBoundary.prepareSuccessView(new SyncCoursesOutputData(syncedCourses, assignmentGroupsByCourseId, counts));
    }
}
