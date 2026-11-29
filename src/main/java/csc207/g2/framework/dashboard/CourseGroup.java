package csc207.g2.framework.dashboard;

/** Which sidebar section a course is listed under. */
public enum CourseGroup {
    ACTIVE("Active"),
    MISC("Miscellaneous"),
    ARCHIVED("Archived");

    private final String label;

    CourseGroup(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}