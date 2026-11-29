package csc207.g2.adapters.coursesummary;

import java.util.List;

/** A synced course and which tasks belong to each of its assignment groups. */
public record CourseOutline(String code, String title, List<Group> groups) {

    public record Group(String name, double weightPercent, List<String> taskIds) { }
}
