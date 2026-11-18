package csc207.g2.usecase;

import csc207.g2.entities.Assignment;
import csc207.g2.entities.AssignmentGroup;
import csc207.g2.entities.Course;

import java.util.List;

public interface CanvasDataAccessInterface {

    List<Course> getCourses();

    List<AssignmentGroup> getAssignmentGroups(int id);
}
