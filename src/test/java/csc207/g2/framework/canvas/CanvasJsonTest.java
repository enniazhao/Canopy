package csc207.g2.framework.canvas;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import csc207.g2.entities.Assignment;
import csc207.g2.entities.AssignmentGroup;
import csc207.g2.entities.Configuration;
import csc207.g2.entities.Course;
import csc207.g2.entities.CustomTask;
import csc207.g2.entities.LocalTaskData;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CanvasJsonTest {

    private final Gson gson = CanvasJson.builder().create();

    @Test
    void deserializesCourseFromCanvasJson() {
        String json = """
                {
                  "id": 401234,
                  "course_code": "CSC207H1F",
                  "name": "Software Design",
                  "workflow_state": "available"
                }
                """;

        Course course = gson.fromJson(json, Course.class);

        assertEquals(401234, course.getId());
        assertEquals("CSC207H1F", course.getCode());
        assertEquals("Software Design", course.getTitle());
    }

    @Test
    void deserializesCourseTermAndConclusion() {
        String json = """
                {
                  "id": 1,
                  "course_code": "CSC148H1F 20259",
                  "concluded": true,
                  "term": {"id": 9, "name": "2025 Fall", "start_at": "2025-05-04T04:00:00Z",
                           "end_at": "2026-01-31T05:00:00Z"}
                }
                """;

        Course course = gson.fromJson(json, Course.class);

        assertTrue(course.isConcluded());
        assertEquals(new Course.Term("2025 Fall", "2025-05-04T04:00:00Z", "2026-01-31T05:00:00Z"), course.getTerm());
        assertFalse(course.isOutsideTerms());
    }

    @Test
    void deserializesAssignmentFromCanvasJson() {
        String json = """
                {
                  "id": 9001,
                  "course_id": 401234,
                  "name": "Project Demo",
                  "description": "<p>Build a Swing app</p>",
                  "points_possible": 100.5,
                  "due_at": "2026-12-04T23:59:00Z",
                  "html_url": "https://q.utoronto.ca/courses/401234/assignments/9001"
                }
                """;

        Assignment assignment = gson.fromJson(json, Assignment.class);

        assertEquals(9001, assignment.getId());
        assertEquals(401234, assignment.getCourseId());
        assertEquals("Project Demo", assignment.getName());
        assertEquals("<p>Build a Swing app</p>", assignment.getDescription());
        assertEquals(100.5f, assignment.getPoints(), 0.0001f);
        assertEquals("2026-12-04T23:59:00Z", assignment.getDueDate());
        assertEquals("https://q.utoronto.ca/courses/401234/assignments/9001", assignment.getHtmlUrl());
        assertFalse(assignment.isSubmitted());
        assertEquals(0.0f, assignment.getGroupWeight(), 0.0001f);
    }

    @Test
    void deserializesAssignmentWithNullOptionalFields() {
        String json = """
                {
                  "id": 9002,
                  "name": "Ungraded Survey",
                  "description": null,
                  "points_possible": 0,
                  "due_at": null
                }
                """;

        Assignment assignment = gson.fromJson(json, Assignment.class);

        assertEquals(9002, assignment.getId());
        assertEquals("Ungraded Survey", assignment.getName());
        assertNull(assignment.getDescription());
        assertEquals(0.0f, assignment.getPoints(), 0.0001f);
        assertNull(assignment.getDueDate());
    }

    @Test
    void deserializesAssignmentGroupWithNestedAssignments() {
        String json = """
                {
                  "name": "Labs",
                  "group_weight": 20.0,
                  "assignments": [
                    {
                      "id": 101,
                      "name": "Lab 1",
                      "description": "Git basics",
                      "points_possible": 10,
                      "due_at": "2026-10-01T23:59:00Z"
                    },
                    {
                      "id": 102,
                      "name": "Lab 2",
                      "description": "Clean Architecture",
                      "points_possible": 15,
                      "due_at": null
                    }
                  ]
                }
                """;

        AssignmentGroup group = gson.fromJson(json, AssignmentGroup.class);

        assertEquals("Labs", group.getName());
        assertEquals(20.0f, group.getWeight(), 0.0001f);
        assertNotNull(group.getAssignments());
        assertEquals(2, group.getAssignments().size());
        assertEquals("Lab 1", group.getAssignments().get(0).getName());
        assertEquals(15.0f, group.getAssignments().get(1).getPoints(), 0.0001f);
        assertNull(group.getAssignments().get(1).getDueDate());
    }

    @Test
    void deserializesAssignmentGroupWithEmptyAssignments() {
        String json = """
                {
                  "name": "Participation",
                  "group_weight": 5.0,
                  "assignments": []
                }
                """;

        AssignmentGroup group = gson.fromJson(json, AssignmentGroup.class);

        assertEquals("Participation", group.getName());
        assertEquals(5.0f, group.getWeight(), 0.0001f);
        assertNotNull(group.getAssignments());
        assertTrue(group.getAssignments().isEmpty());
    }

    @Test
    void roundTripsConfigurationJson() {
        Gson prettyGson = new GsonBuilder().setPrettyPrinting().create();
        Configuration original = new Configuration();
        original.setCanvasDomain("https://q.utoronto.ca");
        original.setApiKey("test-token-123");

        String json = prettyGson.toJson(original);
        Configuration restored = prettyGson.fromJson(json, Configuration.class);

        assertEquals(original, restored);
        assertEquals("https://q.utoronto.ca", restored.getCanvasDomain());
        assertEquals("test-token-123", restored.getApiKey());
    }

    @Test
    void roundTripsLocalTaskDataJson() {
        CustomTask personalTask = new CustomTask(
                "task-1", "Buy notebook", "For MAT223 lectures", "2026-12-01", null, false
        );
        CustomTask courseTask = new CustomTask(
                "task-2", "Review slides", "Week 10", "2026-12-03", 401234, true
        );
        LocalTaskData original = new LocalTaskData(
                Set.of(9001, 9002),
                List.of(personalTask, courseTask)
        );

        String json = gson.toJson(original);
        LocalTaskData restored = gson.fromJson(json, LocalTaskData.class);

        assertEquals(original, restored);
        assertNull(restored.getCustomTasks().get(0).getCourseId());
        assertEquals(401234, restored.getCustomTasks().get(1).getCourseId());
        assertTrue(restored.getCustomTasks().get(1).isCompleted());
    }

    @Test
    void deserializesEmptyLocalTaskDataWithNonNullCollections() {
        LocalTaskData data = gson.fromJson("{}", LocalTaskData.class);

        assertNotNull(data.getCompletedAssignmentIds());
        assertTrue(data.getCompletedAssignmentIds().isEmpty());
        assertNotNull(data.getCustomTasks());
        assertTrue(data.getCustomTasks().isEmpty());
    }
}
