package csc207.g2.adapters.coursesummary;

/** One assignment group line on a course summary card. */
public record GroupRow(String name, double weightPercent, int taskCount) { }
