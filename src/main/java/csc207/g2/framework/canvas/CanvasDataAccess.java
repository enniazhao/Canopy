package csc207.g2.framework.canvas;

import com.google.gson.Gson;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import csc207.g2.entities.Assignment;
import csc207.g2.entities.AssignmentGroup;
import csc207.g2.entities.Configuration;
import csc207.g2.entities.Course;
import csc207.g2.entities.SubmissionState;
import csc207.g2.usecase.ConfigLoader;
import csc207.g2.usecase.login.CredentialsValidatorInterface;
import csc207.g2.usecase.sync.SyncCanvasDataAccessInterface;
import okhttp3.HttpUrl;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class CanvasDataAccess implements SyncCanvasDataAccessInterface, CredentialsValidatorInterface {

    /** Parses entities using only their field annotations; used inside the custom Assignment deserializer. */
    private static final Gson PLAIN_GSON = CanvasJson.builder().create();

    /**
     * Canvas nests the submission status at {@code assignment.submission.workflow_state}, which the
     * entity's fields can't express, so Assignment gets a deserializer that fills it in.
     */
    private static final Gson GSON = CanvasJson.builder()
            .registerTypeAdapter(Assignment.class,
                    (JsonDeserializer<Assignment>) (json, type, context) -> deserializeAssignment(json))
            .create();

    private static final Pattern NEXT_LINK = Pattern.compile("<([^>]*)>\\s*;\\s*rel=\"next\"");

    private final ConfigLoader configDataAccess;
    private final OkHttpClient client = new OkHttpClient();

    public CanvasDataAccess(ConfigLoader configDataAccess) {
        this.configDataAccess = configDataAccess;
    }

    /**
     * Requests every page of a Canvas list endpoint. Canvas returns lists in pages and names the following
     * page in the {@code Link} response header.
     */
    private List<JsonElement> getAllPages(String path) {
        Configuration config = configDataAccess.loadConfig();
        if (config.getCanvasDomain() == null || config.getApiKey() == null) {
            throw new IllegalStateException("Canvas credentials have not been configured");
        }
        HttpUrl url = HttpUrl.parse(config.getCanvasDomain() + path);
        if (url == null) {
            throw new CanvasRequestException("The saved Canvas URL is not valid");
        }

        List<JsonElement> elements = new ArrayList<>();
        Set<HttpUrl> requested = new HashSet<>();
        while (url != null && requested.add(url)) {
            Request request = new Request.Builder()
                    .url(url)
                    .addHeader("Authorization", "Bearer " + config.getApiKey())
                    .build();
            try (Response response = client.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    throw new CanvasRequestException("Canvas returned HTTP " + response.code());
                }
                JsonElement body = JsonParser.parseString(response.body().string());
                if (!body.isJsonArray()) {
                    throw new CanvasRequestException("Canvas sent an unexpected response");
                }
                body.getAsJsonArray().forEach(elements::add);
                url = nextPage(url, response.headers("Link"));
            } catch (IOException e) {
                throw new CanvasRequestException("Could not reach Canvas: " + e.getMessage(), e);
            } catch (JsonParseException e) {
                throw new CanvasRequestException("Canvas sent an unreadable response", e);
            }
        }
        return elements;
    }

    /**
     * Returns the {@code rel="next"} page, or null on the last page. Only the path and query are taken from
     * the header, so the access token is never sent to a different host.
     */
    private static HttpUrl nextPage(HttpUrl current, List<String> linkHeaders) {
        for (String header : linkHeaders) {
            Matcher matcher = NEXT_LINK.matcher(header);
            if (matcher.find()) {
                HttpUrl next = HttpUrl.parse(matcher.group(1));
                if (next != null) {
                    return current.newBuilder()
                            .encodedPath(next.encodedPath())
                            .encodedQuery(next.encodedQuery())
                            .build();
                }
            }
        }
        return null;
    }

    @Override
    public List<Course> getCourses() {
        List<Course> courses = new ArrayList<>();
        // "term" and "concluded" tell current courses apart from finished ones and year-round resource hubs.
        String path = "/api/v1/courses?per_page=100&include[]=term&include[]=concluded";
        for (JsonElement jsonElement : getAllPages(path)) {
            // Canvas lists date-restricted courses with only an id; none of their content can be read.
            if (!isRestricted(jsonElement)) {
                courses.add(GSON.fromJson(jsonElement, Course.class));
            }
        }
        return courses;
    }

    @Override
    public List<AssignmentGroup> getAssignmentGroups(int id) {
        String path = "/api/v1/courses/" + id
                + "/assignment_groups?include[]=assignments&include[]=submission&per_page=100";
        List<AssignmentGroup> assignmentGroups = new ArrayList<>();
        for (JsonElement jsonElement : getAllPages(path)) {
            assignmentGroups.add(GSON.fromJson(jsonElement, AssignmentGroup.class));
        }
        return assignmentGroups;
    }

    private static boolean isRestricted(JsonElement course) {
        JsonElement flag = course.getAsJsonObject().get("access_restricted_by_date");
        return flag != null && flag.isJsonPrimitive() && flag.getAsBoolean();
    }

    @Override
    public boolean validateCredentials(Configuration config) {
        if (config == null
                || config.getCanvasDomain() == null || config.getCanvasDomain().isBlank()
                || config.getApiKey() == null || config.getApiKey().isBlank()) {
            return false;
        }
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

    private static Assignment deserializeAssignment(JsonElement json) {
        Assignment assignment = PLAIN_GSON.fromJson(json, Assignment.class);
        if (assignment != null && json.isJsonObject()) {
            JsonObject submission = getObject(json.getAsJsonObject(), "submission");
            assignment.setSubmissionState(parseSubmissionState(submission));
            assignment.setSubmittedAt(getString(submission, "submitted_at"));
            assignment.setGrade(getString(submission, "grade"));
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
