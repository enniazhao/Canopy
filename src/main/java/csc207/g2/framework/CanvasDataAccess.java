package csc207.g2.framework;

import com.google.gson.*;
import csc207.g2.entities.*;
import csc207.g2.usecase.CanvasDataAccessInterface;
import lombok.SneakyThrows;
import okhttp3.Call;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
public class CanvasDataAccess implements CanvasDataAccessInterface {

    private final Configuration config;
    private final OkHttpClient client = new OkHttpClient();


    public CanvasDataAccess(Configuration config) {
        this.config = config;
    }


    @SneakyThrows
    public String makeRequest(String path) {

        String domain = config.getCanvasDomain();
        domain = properDomain(domain);

        Request request = new Request.Builder()
                .url(domain + path)
                .addHeader("Authorization", "Bearer " + config.getApiKey())
                .build();

        Call call = client.newCall(request);
        Response response = call.execute();

        if (!response.isSuccessful()) {
            throw new RuntimeException("SERVER RETURNED: "+response.code());
        }

        return response.body().string();

    }

    private static String properDomain(String domain) {
        boolean hasHttps = domain.startsWith("https://");
        boolean endsWithSlah = domain.endsWith("/");

        if (!hasHttps){
            domain = "https://" + domain;
        }
        if (endsWithSlah){
            domain =  domain.substring(0,domain.length() - 1);
        }
        return domain;
    }

    @Override
    public List<Course> getCourses() {
        List<Course> courses = new ArrayList<>();
        String path = "/api/v1/courses?enrollment_state=active&per_page=100";
        String json = makeRequest(path);
        // JsonElement:
        // { "hello": 1 } JsonObject
        // [{ "hi": 1 }, "", true, 1, { "hi": 2 }, { "hi": 3 }] JsonArray
        JsonArray array = JsonParser.parseString(json).getAsJsonArray();
        for (JsonElement jsonElement : array) {
            Course assignment = new Gson().fromJson(jsonElement, Course.class);
            courses.add(assignment);
        }
        return courses;
    }

    @Override
    public List<AssignmentGroup> getAssignmentGroups(int id) {
        String path = "/api/v1/courses/"+id+"/assignment_groups?include[]=assignments&include[]=submission&per_page=100";
        String json = makeRequest(path);
        List<AssignmentGroup> assignmentGroups = new ArrayList<>();

        JsonArray array = JsonParser.parseString(json).getAsJsonArray();
        for (JsonElement jsonElement : array) {
            JsonObject obj = jsonElement.getAsJsonObject();
//
//            String name = obj.get("name").getAsString();
//            float weight = obj.get("group_weight").getAsFloat();
//            List<Assignment> assignments = getAssignments(obj.getAsJsonArray("assignments"));
//
//            // Canvas doesn't send a description or due date for groups, so those are null.
//            AssignmentGroup assignmentGroup = new AssignmentGroup(name, null, weight, null, assignments);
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
        OkHttpClient client = new OkHttpClient();
        Request request = new Request.Builder()
                .url(config.getCanvasDomain() + "/api/v1/users/self")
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