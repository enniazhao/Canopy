package csc207.g2.usecase.summary;

import java.util.List;

public record SummarizeTasksInputData(List<TaskSnapshot> tasks, List<CourseGroups> courses) { }
