package csc207.g2.usecase.summary;

import csc207.g2.usecase.settings.OverdueLimit;

import java.util.List;

public record SummarizeTasksInputData(List<TaskSnapshot> tasks,
                                      List<CourseGroups> courses,
                                      OverdueLimit overdueLimit) {

    public SummarizeTasksInputData(List<TaskSnapshot> tasks, List<CourseGroups> courses) {
        this(tasks, courses, OverdueLimit.DEFAULT);
    }
}
