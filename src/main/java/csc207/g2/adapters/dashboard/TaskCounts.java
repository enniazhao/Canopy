package csc207.g2.adapters.dashboard;

import csc207.g2.adapters.tasks.TaskRowData;
import csc207.g2.entities.TaskFilter.Kind;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/** The sidebar's task counts. Submitted or checked-off tasks are neither upcoming nor overdue. */
final class TaskCounts {

    private TaskCounts() {
    }

    static Map<Kind, Integer> of(List<TaskRowData> rows, LocalDateTime now) {
        int upcoming = 0;
        int overdue = 0;
        int completed = 0;
        for (TaskRowData row : rows) {
            if (row.completed()) {
                completed++;
            } else if (!row.submitted() && row.dueAt() != null) {
                if (row.dueAt().isBefore(now)) {
                    overdue++;
                } else {
                    upcoming++;
                }
            }
        }
        return Map.of(Kind.ALL, rows.size(), Kind.UPCOMING, upcoming,
                Kind.OVERDUE, overdue, Kind.COMPLETED, completed);
    }
}
