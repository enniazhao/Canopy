package csc207.g2.entities;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LocalTaskData {

    private Set<Integer> completedAssignmentIds = new HashSet<>();
    private List<CustomTask> customTasks = new ArrayList<>();

    /** The student's own due date for a task, by task id. The Canvas date is never changed. */
    private Map<String, LocalDateTime> customDueDates = new HashMap<>();

    /** Canvas assignments explicitly put back on the local task list. */
    private Set<Integer> reopenedAssignmentIds = new HashSet<>();

    public LocalTaskData(Set<Integer> completedAssignmentIds, List<CustomTask> customTasks,
                         Map<String, LocalDateTime> customDueDates) {
        this(completedAssignmentIds, customTasks, customDueDates, new HashSet<>());
    }

    /** Keeps the old two-argument shape, so existing code and tests that build one still compile. */
    public LocalTaskData(Set<Integer> completedAssignmentIds, List<CustomTask> customTasks) {
        this.completedAssignmentIds = completedAssignmentIds;
        this.customTasks = customTasks;
    }
}