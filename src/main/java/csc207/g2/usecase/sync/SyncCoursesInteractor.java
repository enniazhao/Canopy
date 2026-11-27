package csc207.g2.usecase.sync;

import csc207.g2.entities.Assignment;
import csc207.g2.entities.AssignmentGroup;
import csc207.g2.entities.Course;
import csc207.g2.entities.TaskFilter.Kind;
import csc207.g2.framework.canvas.CanvasDataAccess;
import csc207.g2.usecase.gateway.CanvasDataAccessInterface;
import lombok.RequiredArgsConstructor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
public class SyncCoursesInteractor implements SyncCoursesInputBoundary {

    private final SyncCoursesOutputBoundary outputBoundary;
    private final CanvasDataAccessInterface canvasDataAccess;

    @Override
    public void execute() {
        outputBoundary.prepareSyncStarted();

        // Replace with real Canvas data access / interactor logic when ready
//        List<String> syncedCourses = List.of("CSC207", "MAT223", "STA247");
        Map<Kind, Integer> counts = Map.of(
                Kind.ALL, 12,
                Kind.UPCOMING, 8,
                Kind.OVERDUE, 1,
                Kind.COMPLETED, 3
        );
        List<Course> syncedCourses = new ArrayList<>();
        syncedCourses.addAll(canvasDataAccess.getCourses());

        //do u want a list that has all course's AssignmentGRoup
        // Course -> List<AssignmentGroup> Assignement?

        List<String> courseNames = new ArrayList<>();
        Map<Course, List<AssignmentGroup>> main = new HashMap<>();
        for (Course course : syncedCourses){
            courseNames.add(course.getTitle());
            int id = course.getId();
            main.put(course, canvasDataAccess.getAssignmentGroups(id));
        }

        outputBoundary.prepareSuccessView(new SyncCoursesOutputData(courseNames, counts));
    }


}