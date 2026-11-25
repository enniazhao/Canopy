package csc207.g2.framework.canvas;

import com.google.gson.*;
import csc207.g2.entities.*;
import csc207.g2.usecase.ConfigDataAccessInterface;
import csc207.g2.usecase.gateway.CanvasDataAccessInterface;
import lombok.SneakyThrows;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class CanvasDataAccess implements CanvasDataAccessInterface {

    private final ConfigDataAccessInterface configDataAccess;
    private final OkHttpClient client = new OkHttpClient();

    public CanvasDataAccess(ConfigDataAccessInterface configDataAccess) {
        this.configDataAccess = configDataAccess;
    }

    @SneakyThrows
    public String makeRequest(String path) {
        Configuration config = configDataAccess.loadConfig();
        String domain = config.getCanvasDomain();
        if (domain == null || config.getApiKey() == null) {
            throw new IllegalStateException("Canvas credentials have not been configured");
        }
        Request request = new Request.Builder()
                .url(normalizeDomain(domain) + path)
                .addHeader("Authorization", "Bearer " + config.getApiKey())
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new RuntimeException("SERVER RETURNED: " + response.code());
            }
            return response.body().string();
        }
    }

    private static String normalizeDomain(String domain) {
        if (!domain.startsWith("https://") && !domain.startsWith("http://")) {
            domain = "https://" + domain;
        }
        if (domain.endsWith("/")) {
            domain = domain.substring(0, domain.length() - 1);
        }
        return domain;
    }

    @Override
    public List<Course> getCourses() {
        List<Course> courses = new ArrayList<>();
        String path = "/api/v1/courses?enrollment_state=active&per_page=100";
        String json = makeRequest(path);
        JsonArray array = JsonParser.parseString(json).getAsJsonArray();
        for (JsonElement jsonElement : array) {
            Course assignment = new Gson().fromJson(jsonElement, Course.class);
            courses.add(assignment);
        }
        return courses;
    }

    @Override
    public List<AssignmentGroup> getAssignmentGroups(int id) {
        String path = "/api/v1/courses/" + id
                + "/assignment_groups?include[]=assignments&include[]=submission&per_page=100";
        String json = makeRequest(path);
        List<AssignmentGroup> assignmentGroups = new ArrayList<>();

        JsonArray array = JsonParser.parseString(json).getAsJsonArray();
        for (JsonElement jsonElement : array) {
            JsonObject obj = jsonElement.getAsJsonObject();
            AssignmentGroup assignmentGroup = new Gson().fromJson(obj, AssignmentGroup.class);
            assignmentGroups.add(assignmentGroup);
        }
        return assignmentGroups;
    }

    @Override
    public boolean validateCredentials(Configuration config) {
        if (config == null || config.getCanvasDomain() == null || config.getApiKey() == null) {
            return false;
        }
        Request request = new Request.Builder()
                .url(normalizeDomain(config.getCanvasDomain()) + "/api/v1/users/self")
                .addHeader("Authorization", "Bearer " + config.getApiKey())
                .build();
        try (Response response = client.newCall(request).execute()) {
            return response.isSuccessful();
        } catch (IOException e) {
            return false;
        }
    }

    private List<Assignment> getAssignments(JsonArray array) {
        List<Assignment> assignments = new ArrayList<>();
        if (array == null) {
            return assignments; // group has no "assignments" key
        }
        Gson gson = new Gson();
        for (JsonElement jsonElement : array) {
            Assignment assignment = gson.fromJson(jsonElement, Assignment.class);
            assignments.add(assignment);
        }
        return assignments;
    }
}
