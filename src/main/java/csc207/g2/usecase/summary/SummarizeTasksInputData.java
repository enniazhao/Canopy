package csc207.g2.usecase.summary;

import csc207.g2.usecase.settings.OverdueLimit;

import java.util.List;
import java.util.Set;

/** @param hiddenCourses the codes of the courses the user hid; their tasks are left out of the counts */
public record SummarizeTasksInputData(List<TaskSnapshot> tasks,
                                      List<CourseGroups> courses,
                                      OverdueLimit overdueLimit,
                                      Set<String> hiddenCourses) {

    public SummarizeTasksInputData(List<TaskSnapshot> tasks, List<CourseGroups> courses, OverdueLimit overdueLimit) {
        this(tasks, courses, overdueLimit, Set.of());
    }

    public SummarizeTasksInputData(List<TaskSnapshot> tasks, List<CourseGroups> courses) {
        this(tasks, courses, OverdueLimit.DEFAULT);
    }
}
