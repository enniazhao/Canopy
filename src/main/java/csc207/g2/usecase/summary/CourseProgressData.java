package csc207.g2.usecase.summary;

import java.util.List;

public record CourseProgressData(String code,
                                 String title,
                                 int completedCount,
                                 int totalCount,
                                 List<Group> groups) {

    public record Group(String name, double weightPercent, int taskCount) { }
}
