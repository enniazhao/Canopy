package csc207.g2.entities;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LocalTaskData {

    private Set<Integer> completedAssignmentIds = new HashSet<>();
    private List<CustomTask> customTasks = new ArrayList<>();
    /** Canvas ids of the courses the user hid in the sidebar. */
    private Set<Integer> hiddenCourseIds = new HashSet<>();

    /** Task data with no hidden courses. */
    public LocalTaskData(Set<Integer> completedAssignmentIds, List<CustomTask> customTasks) {
        this(completedAssignmentIds, customTasks, new HashSet<>());
    }
}
