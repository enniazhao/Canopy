package csc207.g2.adapters.dashboard;

public record TaskFilter(Kind kind, String courseCode) {

    public enum Kind {
        TODO, ALL, UPCOMING, OVERDUE, COMPLETED, PERSONAL, COURSE
    }

    public static TaskFilter of(Kind kind) {
        return new TaskFilter(kind, null);
    }
}