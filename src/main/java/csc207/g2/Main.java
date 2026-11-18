package csc207.g2;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonParser;
import com.google.gson.internal.GsonBuildConfig;
import csc207.g2.entities.Assignment;
import csc207.g2.entities.AssignmentGroup;
import csc207.g2.entities.Configuration;
import csc207.g2.entities.Course;
import csc207.g2.framework.CanvasDataAccess;
import csc207.g2.usecase.CanvasDataAccessInterface;
import lombok.SneakyThrows;
import okhttp3.Call;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class Main {
    @SneakyThrows
    static void main() {

        Configuration config; // config var
        String rawJson = Files.readString(Path.of("settings.json"));
        config = new Gson().fromJson(rawJson, Configuration.class);

//        System.out.println(config.getCanvasDomain());
//
//        CanvasDataAccessInterface dataAccess = new CanvasDataAccess(config);
//        List<Course> courses = dataAccess.getCourses();
//        System.out.println("Courses: " + courses.size());
//        for (Course course : courses) {
//            List<AssignmentGroup> groupList = dataAccess.getAssignmentGroups(course.getId());
//            for (AssignmentGroup assignmentGroup : groupList) {
//                System.out.println("AssignmentGroup: " + assignmentGroup.getName());
//                for (Assignment assignment : assignmentGroup.getAssignments()) {
//                    System.out.println(" - Assignment: " + assignment.getName());
//                }
//            }
//        }

        CanvasDataAccess cda = new CanvasDataAccess(config);

        List<AssignmentGroup> groups = cda.getAssignmentGroups(455906);
        for (AssignmentGroup group : groups) {
            System.out.println(group.getName() + " (" + group.getWeight() + "%)");
            for (Assignment assignment : group.getAssignments()) {
                System.out.println("  - " + assignment.getName()
                        + " | " + assignment.getPoints() + " pts"
                        + " | due " + assignment.getDueDate());
            }
        }



    }
}
