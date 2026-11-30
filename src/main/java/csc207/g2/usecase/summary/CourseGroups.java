package csc207.g2.usecase.summary;

import java.util.List;

/** A course and which tasks belong to each of its assignment groups. */
public record CourseGroups(String code, String title, List<Group> groups) {

    public record Group(String name, double weightPercent, List<String> taskIds) { }
}
