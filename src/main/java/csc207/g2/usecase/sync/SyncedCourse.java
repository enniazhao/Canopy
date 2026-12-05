package csc207.g2.usecase.sync;

import java.util.List;

/**
 * Plain course summary passed from the sync use cases to the presenter.
 *
 * @param code   the short course code to show, unique among the synced courses
 * @param loaded false when the course's assignments could not be read, in which case there are no groups
 * @param status whether the course is current, finished or not a class
 */
public record SyncedCourse(int id, String code, String title, boolean loaded, List<SyncedGroup> groups,
                           CourseStatus status) {

    /** A current course. */
    public SyncedCourse(int id, String code, String title, boolean loaded, List<SyncedGroup> groups) {
        this(id, code, title, loaded, groups, CourseStatus.CURRENT);
    }
}
