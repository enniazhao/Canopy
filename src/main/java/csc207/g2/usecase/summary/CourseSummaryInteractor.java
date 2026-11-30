package csc207.g2.usecase.summary;

import csc207.g2.entities.Assignment;
import csc207.g2.entities.AssignmentGroup;
import csc207.g2.entities.Course;
import csc207.g2.usecase.sync.SyncCanvasDataAccessInterface;
import lombok.RequiredArgsConstructor;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjuster;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static csc207.g2.utilities.DateUtil.toMillis;

@RequiredArgsConstructor
public class CourseSummaryInteractor implements SummarizeTasksInputBoundary {
    private final SummarizeTasksOutputBoundary outputBoundary;
    private final SyncCanvasDataAccessInterface canvasDataAccess;
    private final ZoneId zone;

    @Override
    public void execute(SummarizeTasksInputData inputData) {
        int all = 0;
        int todo = 0;
        int upcoming = 0;
        int completed = 0;
        int overdue = 0;
        long now = System.currentTimeMillis();
        LocalDate today = LocalDate.now();
        LocalDate weekStart = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate end = today.plusDays(7);

        long upcomingStart = weekStart.atStartOfDay(zone).toEpochSecond();
        long upcomingEnd = end.atStartOfDay(zone).toEpochSecond();

        for (Course course : canvasDataAccess.getCourses()) {
            for (AssignmentGroup assignmentGroup : canvasDataAccess.getAssignmentGroups(course.getId())) {
                for (Assignment assignment : assignmentGroup.getAssignments()) {
                    all++;
                    long due = toMillis(assignment.getDueDate());
                    if (assignment.isSubmitted()) {
                        completed++;
                    }
                    if (now <= due) {// before duedate
                        if (assignment.isSubmitted()) {
                            completed++;
                        }
                        if (!assignment.isSubmitted()) {
                            todo++;
                        }
                    }
                    if (now > due) {// after duedate
                        if (assignment.isSubmitted()) {
                            completed++;//completed after duedate
                        }
                        if (!assignment.isSubmitted()) {
                            overdue++; // not completed after duedate
                        }
                    }
                    if (!assignment.isSubmitted() && upcomingStart <= due && due <= upcomingEnd) {
                        upcoming++;
                    }

                }
            }
        }
        TaskCountsData counts = new TaskCountsData(todo, all, upcoming, overdue, completed);
        List<CourseProgressData> courses = new ArrayList<>();
        outputBoundary.prepareSuccessView(new SummarizeTasksOutputData(counts, courses));
    }
}