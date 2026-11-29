package csc207.g2.adapters.sync;

import csc207.g2.adapters.coursesummary.CourseOutline;
import csc207.g2.adapters.dashboard.DashboardViewModel;
import csc207.g2.adapters.tasks.CustomTaskRows;
import csc207.g2.adapters.tasks.TaskRowData;
import csc207.g2.entities.Assignment;
import csc207.g2.entities.AssignmentGroup;
import csc207.g2.entities.Course;
import csc207.g2.usecase.sync.SyncCoursesOutputBoundary;
import csc207.g2.usecase.sync.SyncCoursesOutputData;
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

public class SyncPresenter implements SyncCoursesOutputBoundary {

    private final DashboardViewModel dashboardViewModel;
    private final ZoneId zone;

    public SyncPresenter(DashboardViewModel dashboardViewModel) {
        this(dashboardViewModel, ZoneId.systemDefault());
    }

    /** @param zone the time zone due dates are shown in; tests pass a fixed one. */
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

        Map<String, Integer> courseIds = new LinkedHashMap<>();
        for (Course course : outputData.courses()) {
            courseIds.putIfAbsent(course.getFormattedCode(), course.getId());
        }
        dashboardViewModel.setCourses(List.copyOf(courseIds.keySet()), courseIds);
        List<TaskRowData> taskRows = new ArrayList<>();
        List<CourseOutline> outlines = new ArrayList<>();
        for (Course course : outputData.courses()) {
            List<AssignmentGroup> groups = outputData.assignmentGroupsByCourseId().get(course.getId());
            if (groups == null) {
                continue; // could not be loaded, so there is nothing truthful to summarize
            }
            List<CourseOutline.Group> outlineGroups = new ArrayList<>();
            for (AssignmentGroup assignmentGroup : groups) {
                List<String> taskIds = new ArrayList<>();
                List<Assignment> assignments = assignmentGroup.getAssignments() == null
                        ? List.of() : assignmentGroup.getAssignments();
                for (Assignment assignment : assignments) {
                    String id = String.valueOf(assignment.getId());
                    taskIds.add(id);
                    taskRows.add(new TaskRowData(
                            id,
                            assignment.getName(),
                            course.getFormattedCode(),
                            toLocalDueDate(assignment.getDueDate()),
                            assignmentGroup.getWeight(),
                            outputData.completedAssignmentIds().contains(assignment.getId()),
                            assignment.isSubmitted(),
                            true,
                            assignment.getDescription(),
                            (double) assignment.getPoints(),
                            assignment.getHtmlUrl()));
                }
                outlineGroups.add(new CourseOutline.Group(
                        assignmentGroup.getName(), assignmentGroup.getWeight(), taskIds));
            }
            outlines.add(new CourseOutline(course.getFormattedCode(), course.getTitle(), outlineGroups));
        }
        dashboardViewModel.setCourseOutlines(outlines);
        for (CustomTaskData task : outputData.customTasks()) {
            taskRows.add(CustomTaskRows.toRow(task, courseIds));
        }
        dashboardViewModel.setTaskRows(taskRows);

        if (!outputData.failedCourses().isEmpty()) {
            dashboardViewModel.setErrorMessage("Couldn't load assignments for "
                    + outputData.failedCourses().stream()
                    .map(Course::getFormattedCode)
                    .collect(Collectors.joining(", ")));
        }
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
