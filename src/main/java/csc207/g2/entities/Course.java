package csc207.g2.entities;

import lombok.Getter;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Getter
public class Course {
    private static final Pattern COURSE_CODE_REGEX =
            Pattern.compile("\\b([A-Z]{3}[A-D0-9]\\d{2})(?=[HY]\\d|\\b)");
    private int id;
    private String code;
    private String title;
    /** True once the course's term (or the course's own end date) has passed. */
    private boolean concluded;
    /** The term the course runs in, or null when it is not known (e.g. data saved by an older version). */
    private Term term;

    public Course(int id, String code, String title) {
        this(id, code, title, false, null);
    }

    public Course(int id, String code, String title, boolean concluded, Term term) {
        this.id = id;
        this.code = code;
        this.title = title;
        this.concluded = concluded;
        this.term = term;
    }

    /**
     * A school term.
     *
     * @param startAt when the term starts, as an ISO-8601 timestamp, or null if it has no start date
     * @param endAt   when the term ends, as an ISO-8601 timestamp, or null if it has no end date
     */
    public record Term(String name, String startAt, String endAt) {
    }

    /**
     * True for a course outside any dated term, such as a resource hub or help centre that stays open
     * year-round rather than being a class.
     */
    public boolean isOutsideTerms() {
        return term != null && term.startAt() == null && term.endAt() == null;
    }

    public String getFormattedCode() {
        if (code == null || code.isBlank()) {
            return title == null || title.isBlank() ? "Course " + id : title;
        }
        Matcher matcher = COURSE_CODE_REGEX.matcher(code);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return code;
    }
}
