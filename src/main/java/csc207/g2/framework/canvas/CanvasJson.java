package csc207.g2.framework.canvas;

import com.google.gson.FieldNamingPolicy;
import com.google.gson.GsonBuilder;

import java.util.Map;

/** How entity fields are named in Canvas JSON. Entities themselves know nothing about the format. */
public final class CanvasJson {

    private static final Map<String, String> NAMES = Map.of(
            "Course.code", "course_code",
            "Course.title", "name",
            "Assignment.points", "points_possible",
            "Assignment.dueDate", "due_at",
            "Assignment.htmlUrl", "html_url",
            "Assignment.courseId", "course_id",
            "AssignmentGroup.weight", "group_weight",
            "Term.startAt", "start_at",
            "Term.endAt", "end_at");

    private CanvasJson() {
    }

    /** A new builder that reads and writes entities using Canvas's names. */
    public static GsonBuilder builder() {
        return new GsonBuilder().setFieldNamingStrategy(field -> NAMES.getOrDefault(
                field.getDeclaringClass().getSimpleName() + "." + field.getName(),
                FieldNamingPolicy.IDENTITY.translateName(field)));
    }
}
