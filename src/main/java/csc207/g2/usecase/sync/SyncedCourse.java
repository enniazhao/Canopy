package csc207.g2.usecase.sync;

import java.util.List;

/**
 * Plain course summary passed from the sync use cases to the presenter.
 *
 * @param code   the short course code to show
 * @param loaded false when the course's assignments could not be read, in which case there are no groups
 */
public record SyncedCourse(int id, String code, String title, boolean loaded, List<SyncedGroup> groups) {}
