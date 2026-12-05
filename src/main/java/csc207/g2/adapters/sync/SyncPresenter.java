package csc207.g2.adapters.sync;

import csc207.g2.adapters.coursesummary.CourseOutline;
import csc207.g2.adapters.dashboard.CourseGroup;
import csc207.g2.adapters.dashboard.DashboardViewModel;
import csc207.g2.adapters.tasks.CustomTaskRows;
import csc207.g2.adapters.tasks.TaskRowData;
import csc207.g2.usecase.sync.LoadCachedCoursesOutputBoundary;
import csc207.g2.usecase.sync.SyncCoursesOutputBoundary;
import csc207.g2.usecase.sync.SyncCoursesOutputData;
import csc207.g2.usecase.sync.SyncedAssignment;
import csc207.g2.usecase.sync.SyncedCourse;
import csc207.g2.usecase.sync.SyncedGroup;
import csc207.g2.usecase.tasks.CustomTaskData;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Shows Canvas courses on the dashboard, whether just synced or read from the cache. */
public class SyncPresenter implements SyncCoursesOutputBoundary, LoadCachedCoursesOutputBoundary {

    private final DashboardViewModel dashboardViewModel;
    private final ZoneId zone;

    public SyncPresenter(DashboardViewModel dashboardViewModel) {
        this(dashboardViewModel, ZoneId.systemDefault());
    }

    /**
     * Creates a sync presenter using a specific time zone.
     *
     * @param zone the time zone due dates are shown in; tests pass a fixed one
     */
    SyncPresenter(DashboardViewModel dashboardViewModel, ZoneId zone) {
        this.dashboardViewModel = dashboardViewModel;
        this.zone = zone;
    }

    @Override
    public void prepareSyncStarted() {
        dashboardViewModel.setSyncing(true);
    }

    @Override
    public void prepareSuccessView(SyncCoursesOutputData outputData) {
        dashboardViewModel.setSyncing(false);
        showCourses(outputData);

        String failed = outputData.courses().stream()
                .filter(course -> !course.loaded())
                .map(SyncedCourse::code)
                .collect(Collectors.joining(", "));
        if (!failed.isEmpty()) {
            dashboardViewModel.setErrorMessage("Couldn't load assignments for " + failed);
        } else {
            dashboardViewModel.setLastSynced(LocalDateTime.now());
        }
    }

    @Override
    public void prepareCachedView(SyncCoursesOutputData outputData) {
        // No warnings here: the sync that follows reports anything that is still wrong.
        showCourses(outputData);
    }

    private void showCourses(SyncCoursesOutputData outputData) {
        Map<String, Integer> courseIds = new LinkedHashMap<>();
        Map<String, CourseGroup> defaultGroups = new LinkedHashMap<>();
        for (SyncedCourse course : outputData.courses()) {
            courseIds.putIfAbsent(course.code(), course.id());
            // Courses sharing a code are listed once, in the section of the most current of them.
            defaultGroups.merge(course.code(), defaultGroup(course),
                    (a, b) -> a.ordinal() <= b.ordinal() ? a : b);
        }
        dashboardViewModel.setCourses(List.copyOf(courseIds.keySet()), courseIds, defaultGroups);

        List<TaskRowData> taskRows = new ArrayList<>();
        List<CourseOutline> outlines = new ArrayList<>();
        for (SyncedCourse course : outputData.courses()) {
            if (!course.loaded()) {
                continue; // there is nothing truthful to summarize
            }
            List<CourseOutline.Group> outlineGroups = new ArrayList<>();
            for (SyncedGroup group : course.groups()) {
                List<String> taskIds = new ArrayList<>();
                for (SyncedAssignment assignment : group.assignments()) {
                    String id = String.valueOf(assignment.id());
                    taskIds.add(id);
                    LocalDateTime canvasDue = toLocalDueDate(assignment.dueAt());
                    LocalDateTime custom = assignment.customDueAt();
                    taskRows.add(new TaskRowData(
                            id,
                            assignment.title(),
                            course.code(),
                            custom != null ? custom : canvasDue,
                            group.weightPercent(),
                            assignment.completed(),
                            assignment.submitted(),
                            assignment.graded(),
                            true,
                            assignment.description(),
                            assignment.pointsPossible(),
                            assignment.htmlUrl(),
                            custom != null,
                            canvasDue,
                            assignment.reopened()));
                }
                outlineGroups.add(new CourseOutline.Group(group.name(), group.weightPercent(), taskIds));
            }
            outlines.add(new CourseOutline(course.code(), course.title(), outlineGroups));
        }
        dashboardViewModel.setCourseOutlines(outlines);
        for (CustomTaskData task : outputData.customTasks()) {
            taskRows.add(CustomTaskRows.toRow(task, courseIds));
        }
        dashboardViewModel.setTaskRows(taskRows);
    }

    /** Finished courses start out archived and resource hubs under Miscellaneous, until the user moves them. */
    private static CourseGroup defaultGroup(SyncedCourse course) {
        if (course.status() == null) {
            return CourseGroup.ACTIVE;
        }
        return switch (course.status()) {
            case CURRENT -> CourseGroup.ACTIVE;
            case OUTSIDE_TERMS -> CourseGroup.MISC;
            case CONCLUDED -> CourseGroup.ARCHIVED;
        };
    }

    @Override
    public void prepareFailView(String errorMessage) {
        dashboardViewModel.setSyncing(false);
        dashboardViewModel.setErrorMessage(errorMessage);
    }

    /**
     * Canvas sends {@code due_at} as a UTC ISO-8601 timestamp (e.g. "2026-11-30T23:59:00Z"), or null when the
     * assignment has no due date. Converts it to local wall-clock time; returns null for missing or unparseable values.
     */
    private LocalDateTime toLocalDueDate(String dueAt) {
        if (dueAt == null || dueAt.isBlank()) {
            return null;
        }
        try {
            return OffsetDateTime.parse(dueAt).atZoneSameInstant(zone).toLocalDateTime();
        } catch (DateTimeParseException e) {
            return null;
        }
    }
}
