package csc207.g2.usecase.sync;

import csc207.g2.usecase.tasks.CustomTaskData;

import java.util.List;

/**
 * Output data produced by syncing or loading cached Canvas courses and custom tasks.
 *
 * @param courses     the user's courses, in the order Canvas returned them
 * @param customTasks the user's saved personal tasks
 */
public record SyncCoursesOutputData(List<SyncedCourse> courses, List<CustomTaskData> customTasks) {}
