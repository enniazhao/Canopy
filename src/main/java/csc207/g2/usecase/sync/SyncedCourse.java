package csc207.g2.usecase.sync;

import java.util.List;

/**
 * @param code   the short course code to show
 * @param loaded false when the course's assignments could not be read, in which case there are no groups
 * @param hidden true when the user hid the course in the sidebar
 */
public record SyncedCourse(int id, String code, String title, boolean loaded, boolean hidden,
                           List<SyncedGroup> groups) { }
