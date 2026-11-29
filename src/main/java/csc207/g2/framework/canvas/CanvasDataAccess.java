package csc207.g2.framework.canvas;

import com.google.gson.*;
import csc207.g2.entities.*;
import csc207.g2.usecase.ConfigDataAccessInterface;
import csc207.g2.usecase.gateway.CanvasDataAccessInterface;
import lombok.SneakyThrows;
import okhttp3.Call;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CanvasDataAccess implements CanvasDataAccessInterface {

    /** Parses entities using only their field annotations; used inside the custom Assignment deserializer. */
    private static final Gson PLAIN_GSON = new Gson();

    /**
     * Canvas nests the submission status at {@code assignment.submission.workflow_state}, which the
     * entity's annotations can't express, so Assignment gets a deserializer that fills it in.
     */
    private static final Gson GSON = new GsonBuilder()
            .registerTypeAdapter(Assignment.class,
                    (JsonDeserializer<Assignment>) (json, type, context) -> deserializeAssignment(json))
            .create();

    private final ConfigDataAccessInterface configDataAccess;

    public CanvasDataAccess(ConfigDataAccessInterface configDataAccess) {
        this.configDataAccess = configDataAccess;
    }

    @SneakyThrows
    public String makeRequest(String path) {
        Configuration config = configDataAccess.loadConfig();
        if (config.getCanvasDomain() == null || config.getApiKey() == null) {
            throw new IllegalStateException("Canvas credentials have not been configured");
        }
        OkHttpClient client = new OkHttpClient();
        Request request = new Request.Builder()
                .url(config.getCanvasDomain() + path)
                .addHeader("Authorization", "Bearer " + config.getApiKey())
                .build();

        Call call = client.newCall(request);
        Response response = call.execute();

        return response.body().string();
    }

    @Override
    public List<Course> getCourses() {
        List<Course> courses = new ArrayList<>();
        String path = "/api/v1/courses";
        String json = makeRequest(path);
        JsonArray array = JsonParser.parseString(json).getAsJsonArray();
        for (JsonElement jsonElement : array) {
            Course course = GSON.fromJson(jsonElement, Course.class);
            courses.add(course);
        }
        return courses;
    }

    @Override
    public List<AssignmentGroup> getAssignmentGroups(int id) {
        String path = "/api/v1/courses/" + id + "/assignment_groups?include[]=assignments&include[]=submission";
        String json = makeRequest(path);
        List<AssignmentGroup> assignmentGroups = new ArrayList<>();

        JsonArray array = JsonParser.parseString(json).getAsJsonArray();
        for (JsonElement jsonElement : array) {
            JsonObject obj = jsonElement.getAsJsonObject();
            AssignmentGroup assignmentGroup = GSON.fromJson(obj, AssignmentGroup.class);
            assignmentGroups.add(assignmentGroup);
        }
        return assignmentGroups;
    }

    @Override
    public boolean validateCredentials(Configuration config) {
        if (config == null
                || config.getCanvasDomain() == null || config.getCanvasDomain().isBlank()
                || config.getApiKey() == null || config.getApiKey().isBlank()) {
            return false;
        }
        OkHttpClient client = new OkHttpClient();
        try {
            Request request = new Request.Builder()
                    .url(config.getCanvasDomain() + "/api/v1/users/self")
                    .addHeader("Authorization", "Bearer " + config.getApiKey())
                    .build();
            try (Response response = client.newCall(request).execute()) {
                return response.isSuccessful();
            }
        } catch (IOException | IllegalArgumentException e) {
            return false;
        }
    }

    private List<Assignment> getAssignments(JsonArray array) {
        List<Assignment> assignments = new ArrayList<>();
        if (array == null) {
            return assignments; // group has no "assignments" key
        }
        for (JsonElement jsonElement : array) {
            Assignment assignment = GSON.fromJson(jsonElement, Assignment.class);
            assignments.add(assignment);
        }
        return assignments;
    }

    private static Assignment deserializeAssignment(JsonElement json) {
        Assignment assignment = PLAIN_GSON.fromJson(json, Assignment.class);
        if (assignment != null && json.isJsonObject()) {
            JsonObject submission = getObject(json.getAsJsonObject(), "submission");
            assignment.setSubmissionState(parseSubmissionState(submission));
            assignment.setSubmittedAt(getString(submission, "submitted_at"));
        }
        return assignment;
    }

    /**
     * Reads {@code workflow_state} ("submitted", "unsubmitted", "graded", "pending_review", ...) from the
     * assignment's submission object. A missing submission or an unrecognised state counts as UNSUBMITTED
     * so the UI never claims a hand-in that Canvas didn't report.
     */
    static SubmissionState parseSubmissionState(JsonObject submission) {
        String state = getString(submission, "workflow_state");
        if (state == null) {
            return SubmissionState.UNSUBMITTED;
        }
        try {
            return SubmissionState.valueOf(state.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            return SubmissionState.UNSUBMITTED;
        }
    }

    private static JsonObject getObject(JsonObject parent, String key) {
        JsonElement element = parent == null ? null : parent.get(key);
        return element != null && element.isJsonObject() ? element.getAsJsonObject() : null;
    }

    private static String getString(JsonObject parent, String key) {
        JsonElement element = parent == null ? null : parent.get(key);
        return element != null && element.isJsonPrimitive() ? element.getAsString() : null;
    }
}
