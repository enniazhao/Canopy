package csc207.g2.usecase.gateway;

import csc207.g2.entities.AssignmentGroup;
import csc207.g2.entities.Configuration;
import csc207.g2.entities.Course;

import java.util.List;

public interface CanvasDataAccessInterface {

    List<Course> getCourses();

    List<AssignmentGroup> getAssignmentGroups(int id);

    boolean validateCredentials(Configuration config);
}
