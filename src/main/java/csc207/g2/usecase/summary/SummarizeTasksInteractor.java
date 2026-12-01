package csc207.g2.usecase.summary;

import csc207.g2.usecase.settings.OverdueLimit;
import lombok.RequiredArgsConstructor;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** Counts tasks and works out each course's progress. A task counts as done once submitted, graded, or checked off. */
@RequiredArgsConstructor
public class SummarizeTasksInteractor implements SummarizeTasksInputBoundary {

    private final SummarizeTasksOutputBoundary presenter;
    private final Clock clock;

    @Override
    public void execute(SummarizeTasksInputData inputData) {
        presenter.prepareSuccessView(new SummarizeTasksOutputData(
                count(visibleTasks(inputData.tasks(), inputData.hiddenCourses()),
                        inputData.overdueLimit()),
                progress(inputData.courses(), inputData.tasks())));
    }

    /** The tasks outside hidden courses. A hidden course's own progress still counts all of its tasks. */
    private static List<TaskSnapshot> visibleTasks(List<TaskSnapshot> tasks, Set<String> hiddenCourses) {
        if (hiddenCourses == null || hiddenCourses.isEmpty()) {
            return tasks;
        }
        return tasks.stream()
                .filter(task -> task.courseCode() == null || !hiddenCourses.contains(task.courseCode()))
                .toList();
    }

    private TaskCountsData count(List<TaskSnapshot> tasks, OverdueLimit rawLimit) {
        OverdueLimit limit = rawLimit != null ? rawLimit : OverdueLimit.DEFAULT;
        LocalDateTime now = LocalDateTime.now(clock);
        int upcoming = 0;
        int overdue = 0;
        int completed = 0;
        int todo = 0;
        for (TaskSnapshot task : tasks) {
            if (task.completed() || task.submitted() || task.graded()) {
                completed++;
                continue;
            }
            if (task.dueAt() != null && task.dueAt().isBefore(now)) {
                if (!limit.isHidden(task.dueAt(), now)) {
                    overdue++;
                    todo++;
                }
            } else {
                todo++;
                if (task.dueAt() != null) {
                    upcoming++;
                }
            }
        }
        return new TaskCountsData(todo, tasks.size(), upcoming, overdue, completed);
    }

    private static List<CourseProgressData> progress(List<CourseGroups> courses, List<TaskSnapshot> tasks) {
        Set<String> completedIds = tasks.stream()
                .filter(task -> task.canvasAssignment() && task.completed())
                .map(TaskSnapshot::id)
                .collect(Collectors.toSet());
        return courses.stream().map(course -> {
            List<String> taskIds = course.groups().stream().flatMap(group -> group.taskIds().stream()).toList();
            int completed = (int) taskIds.stream().filter(completedIds::contains).count();
            List<CourseProgressData.Group> groups = course.groups().stream()
                    .map(group -> new CourseProgressData.Group(
                            group.name(), group.weightPercent(), group.taskIds().size()))
                    .toList();
            return new CourseProgressData(course.code(), course.title(), completed, taskIds.size(), groups);
        }).toList();
    }
}
