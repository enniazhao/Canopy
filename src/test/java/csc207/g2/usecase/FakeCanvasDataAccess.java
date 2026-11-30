package csc207.g2.usecase;

import csc207.g2.entities.AssignmentGroup;
import csc207.g2.entities.Configuration;
import csc207.g2.entities.Course;
import csc207.g2.usecase.gateway.CanvasDataAccessInterface;
import lombok.SneakyThrows;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class FakeCanvasDataAccess implements CanvasDataAccessInterface {
    public boolean valid;
    public Configuration validatedCandidate;

    public List<Course> courses = List.of();
    public final Map<Integer, List<AssignmentGroup>> assignmentGroupsByCourseId = new HashMap<>();
    /** Thrown by {@link #getCourses()} when set. May be checked, like the real DAO's sneaky-thrown IOException. */
    public Exception coursesFailure;
    /** Thrown by {@link #getAssignmentGroups(int)} for the given course id. */
    public final Map<Integer, Exception> assignmentGroupsFailures = new HashMap<>();
    public final List<Integer> requestedCourseIds = new ArrayList<>();

    @Override
    public boolean validateCredentials(Configuration candidate) {
        validatedCandidate = candidate;
        return valid;
    }

    @Override
    @SneakyThrows
    public List<Course> getCourses() {
        if (coursesFailure != null) {
            throw coursesFailure;
        }
        return courses;
    }

    @Override
    @SneakyThrows
    public List<AssignmentGroup> getAssignmentGroups(int id) {
        requestedCourseIds.add(id);
        Exception failure = assignmentGroupsFailures.get(id);
        if (failure != null) {
            throw failure;
        }
        return assignmentGroupsByCourseId.getOrDefault(id, List.of());
    }
}
