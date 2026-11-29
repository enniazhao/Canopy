package csc207.g2.usecase.summary;

import java.util.List;

public record SummarizeTasksOutputData(TaskCountsData counts, List<CourseProgressData> courses) { }
