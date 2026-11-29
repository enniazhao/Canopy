package csc207.g2.adapters.coursesummary;

import csc207.g2.adapters.tasks.TaskRowData;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** Builds the course summary cards from the synced courses and the current completion state. */
public final class CourseCards {

    private CourseCards() {
    }

    public static List<CourseCardData> of(List<CourseOutline> courses, List<TaskRowData> rows) {
        Set<String> completedIds = rows.stream()
                .filter(row -> row.canvasAssignment() && row.completed())
                .map(TaskRowData::id)
                .collect(Collectors.toSet());
        return courses.stream().map(course -> {
            List<String> taskIds = course.groups().stream().flatMap(group -> group.taskIds().stream()).toList();
            int completed = (int) taskIds.stream().filter(completedIds::contains).count();
            List<GroupRow> groups = course.groups().stream()
                    .map(group -> new GroupRow(group.name(), group.weightPercent(), group.taskIds().size()))
                    .toList();
            return new CourseCardData(course.code(), course.title(), completed, taskIds.size(), groups);
        }).toList();
    }
}
