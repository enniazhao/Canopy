package csc207.g2.usecase.sync;

import csc207.g2.entities.AssignmentGroup;
import csc207.g2.entities.Course;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class FakeSyncCanvasDataAccess implements SyncCanvasDataAccessInterface {
    public List<Course> courses = List.of();
    public final Map<Integer, List<AssignmentGroup>> assignmentGroupsByCourseId = new HashMap<>();
    /** Thrown by {@link #getCourses()} when set. */
    public RuntimeException coursesFailure;
    /** Thrown by {@link #getAssignmentGroups(int)} for the given course id. */
    public final Map<Integer, RuntimeException> assignmentGroupsFailures = new HashMap<>();
    public final List<Integer> requestedCourseIds = new ArrayList<>();

    @Override
    public List<Course> getCourses() {
        if (coursesFailure != null) {
            throw coursesFailure;
        }
        return courses;
    }

    @Override
    public List<AssignmentGroup> getAssignmentGroups(int id) {
        requestedCourseIds.add(id);
        RuntimeException failure = assignmentGroupsFailures.get(id);
        if (failure != null) {
            throw failure;
        }
        return assignmentGroupsByCourseId.getOrDefault(id, List.of());
    }
}
