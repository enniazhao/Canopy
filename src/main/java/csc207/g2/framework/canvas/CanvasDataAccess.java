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

public class CanvasDataAccess implements CanvasDataAccessInterface {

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
        String path = "/api/v1/courses/";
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
        String path = "/api/v1/courses/" + id + "/assignment_groups?include[]=assignments&include[]=submission";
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
        Gson gson = new Gson();
        for (JsonElement jsonElement : array) {
            Assignment assignment = gson.fromJson(jsonElement, Assignment.class);
            assignments.add(assignment);
        }
        return assignments;
    }
}
