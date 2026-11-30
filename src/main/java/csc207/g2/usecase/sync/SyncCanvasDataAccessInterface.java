package csc207.g2.usecase.sync;

import csc207.g2.entities.AssignmentGroup;
import csc207.g2.entities.Course;

import java.util.List;

/** What syncing needs from Canvas. */
public interface SyncCanvasDataAccessInterface {

    List<Course> getCourses();

    List<AssignmentGroup> getAssignmentGroups(int id);
}
