package csc207.g2.framework.canvas;

import com.sun.net.httpserver.HttpServer;
import csc207.g2.entities.Assignment;
import csc207.g2.entities.AssignmentGroup;
import csc207.g2.entities.Configuration;
import csc207.g2.entities.Course;
import csc207.g2.entities.SubmissionState;
import csc207.g2.framework.storage.JsonConfigDataAccess;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CanvasDataAccessTest {

    private HttpServer server;
    private CanvasDataAccess dataAccess;
    private JsonConfigDataAccess configDataAccess;

    @TempDir
    private Path configDirectory;

    @BeforeEach
    void setUp() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.start();

        configDataAccess = new JsonConfigDataAccess(configDirectory.resolve("config.json"));
        dataAccess = new CanvasDataAccess(configDataAccess);
        String canvasDomain = "http://127.0.0.1:" + server.getAddress().getPort();
        assertTrue(configDataAccess.saveConfig(canvasDomain, "secret-token"));
    }

    @AfterEach
    void tearDown() {
        server.stop(0);
    }

    @Test
    void getCoursesSendsBearerAuthAndParsesCourses() {
        AtomicReference<String> authHeader = new AtomicReference<>();
        AtomicReference<String> requestMethod = new AtomicReference<>();
        AtomicReference<String> requestPath = new AtomicReference<>();

        String responseBody = """
                [
                  {
                    "id": 101,
                    "course_code": "CSC207",
                    "name": "Software Design"
                  },
                  {
                    "id": 202,
                    "course_code": "MAT223",
                    "name": "Linear Algebra I"
                  }
                ]
                """;

        server.createContext("/api/v1/courses", exchange -> {
            authHeader.set(exchange.getRequestHeaders().getFirst("Authorization"));
            requestMethod.set(exchange.getRequestMethod());
            requestPath.set(exchange.getRequestURI().toString());
            sendJson(exchange, 200, responseBody);
        });

        List<Course> courses = dataAccess.getCourses();

        assertEquals("GET", requestMethod.get());
        assertEquals("/api/v1/courses?per_page=100&include[]=term&include[]=concluded", requestPath.get());
        assertEquals("Bearer secret-token", authHeader.get());
        assertEquals(2, courses.size());

        assertEquals(101, courses.get(0).getId());
        assertEquals("CSC207", courses.get(0).getCode());
        assertEquals("Software Design", courses.get(0).getTitle());

        assertEquals(202, courses.get(1).getId());
        assertEquals("MAT223", courses.get(1).getCode());
        assertEquals("Linear Algebra I", courses.get(1).getTitle());
    }

    @Test
    void getCoursesReturnsEmptyListForEmptyJsonArray() {
        server.createContext("/api/v1/courses", exchange -> sendJson(exchange, 200, "[]"));

        List<Course> courses = dataAccess.getCourses();

        assertTrue(courses.isEmpty());
    }

    @Test
    void getCoursesUsesCredentialsSavedAfterConstruction() {
        AtomicReference<String> authHeader = new AtomicReference<>();
        server.createContext("/api/v1/courses", exchange -> {
            authHeader.set(exchange.getRequestHeaders().getFirst("Authorization"));
            sendJson(exchange, 200, "[]");
        });

        dataAccess.getCourses();
        assertEquals("Bearer secret-token", authHeader.get());
        String canvasDomain = configDataAccess.loadConfig().getCanvasDomain();
        assertTrue(configDataAccess.saveConfig(canvasDomain, "updated-token"));

        dataAccess.getCourses();
        assertEquals("Bearer updated-token", authHeader.get());
    }

    @Test
    void getAssignmentGroupsRequestsIncludeParamsAndParsesNestedAssignments() {
        AtomicReference<String> authHeader = new AtomicReference<>();
        AtomicReference<String> requestUri = new AtomicReference<>();

        String responseBody = """
                [
                  {
                    "name": "Problem Sets",
                    "group_weight": 30.0,
                    "assignments": [
                      {
                        "id": 5001,
                        "name": "PS1",
                        "description": "First problem set",
                        "points_possible": 50.0,
                        "due_at": "2026-11-30T23:59:00Z"
                      },
                      {
                        "id": 5002,
                        "name": "PS2",
                        "description": null,
                        "points_possible": 50.0,
                        "due_at": null
                      }
                    ]
                  }
                ]
                """;

        server.createContext("/api/v1/courses/101/assignment_groups", exchange -> {
            authHeader.set(exchange.getRequestHeaders().getFirst("Authorization"));
            requestUri.set(exchange.getRequestURI().toString());
            sendJson(exchange, 200, responseBody);
        });

        List<AssignmentGroup> groups = dataAccess.getAssignmentGroups(101);

        assertEquals("Bearer secret-token", authHeader.get());
        assertEquals(
                "/api/v1/courses/101/assignment_groups?include[]=assignments&include[]=submission&per_page=100",
                requestUri.get()
        );
        assertEquals(1, groups.size());

        AssignmentGroup group = groups.get(0);
        assertEquals("Problem Sets", group.getName());
        assertEquals(30.0f, group.getWeight(), 0.0001f);
        assertEquals(2, group.getAssignments().size());

        Assignment ps1 = group.getAssignments().get(0);
        assertEquals(5001, ps1.getId());
        assertEquals("PS1", ps1.getName());
        assertEquals("First problem set", ps1.getDescription());
        assertEquals(50.0f, ps1.getPoints(), 0.0001f);
        assertEquals("2026-11-30T23:59:00Z", ps1.getDueDate());

        Assignment ps2 = group.getAssignments().get(1);
        assertEquals(5002, ps2.getId());
        assertNull(ps2.getDescription());
        assertNull(ps2.getDueDate());
    }

    @Test
    void getAssignmentGroupsParsesSubmissionWorkflowState() {
        String responseBody = """
                [
                  {
                    "name": "Labs",
                    "group_weight": 20.0,
                    "assignments": [
                      { "id": 1, "name": "Submitted", "submission": { "workflow_state": "submitted" } },
                      { "id": 2, "name": "Graded", "submission": { "workflow_state": "graded", "submitted_at": "2026-11-20T12:00:00Z" } },
                      { "id": 3, "name": "Pending", "submission": { "workflow_state": "pending_review" } },
                      { "id": 4, "name": "Unsubmitted", "submission": { "workflow_state": "unsubmitted" } },
                      { "id": 5, "name": "Deleted", "submission": { "workflow_state": "deleted" } },
                      { "id": 6, "name": "No submission" },
                      { "id": 7, "name": "Null submission", "submission": null },
                      { "id": 8, "name": "Unknown state", "submission": { "workflow_state": "something_new" } },
                      { "id": 9, "name": "Graded, never handed in", "submission": { "workflow_state": "graded", "submitted_at": null, "grade": "85" } },
                      { "id": 10, "name": "Unsubmitted with grade", "submission": { "workflow_state": "unsubmitted", "grade": "0" } }
                    ]
                  }
                ]
                """;

        server.createContext("/api/v1/courses/101/assignment_groups", exchange ->
                sendJson(exchange, 200, responseBody));

        List<Assignment> assignments = dataAccess.getAssignmentGroups(101).get(0).getAssignments();

        assertEquals(SubmissionState.SUBMITTED, assignments.get(0).getSubmissionState());
        assertEquals(SubmissionState.GRADED, assignments.get(1).getSubmissionState());
        assertEquals(SubmissionState.PENDING_REVIEW, assignments.get(2).getSubmissionState());
        assertEquals(SubmissionState.UNSUBMITTED, assignments.get(3).getSubmissionState());
        assertEquals(SubmissionState.DELETED, assignments.get(4).getSubmissionState());
        assertEquals(SubmissionState.UNSUBMITTED, assignments.get(5).getSubmissionState());
        assertEquals(SubmissionState.UNSUBMITTED, assignments.get(6).getSubmissionState());
        assertEquals(SubmissionState.UNSUBMITTED, assignments.get(7).getSubmissionState());

        assertTrue(assignments.get(0).isSubmitted());
        assertTrue(assignments.get(1).isSubmitted());
        assertTrue(assignments.get(2).isSubmitted());
        assertFalse(assignments.get(3).isSubmitted());
        assertFalse(assignments.get(4).isSubmitted());
        assertFalse(assignments.get(5).isSubmitted());
        assertEquals("No submission", assignments.get(5).getName());

        assertEquals("2026-11-20T12:00:00Z", assignments.get(1).getSubmittedAt());
        assertTrue(assignments.get(1).isGraded());
        assertEquals(SubmissionState.GRADED, assignments.get(8).getSubmissionState());
        assertNull(assignments.get(8).getSubmittedAt());
        assertEquals("85", assignments.get(8).getGrade());
        assertFalse(assignments.get(8).isSubmitted());
        assertTrue(assignments.get(8).isGraded());

        assertEquals(SubmissionState.UNSUBMITTED, assignments.get(9).getSubmissionState());
        assertEquals("0", assignments.get(9).getGrade());
        assertFalse(assignments.get(9).isSubmitted());
        assertTrue(assignments.get(9).isGraded());
        assertFalse(assignments.get(3).isGraded());
    }

    @Test
    void validateCredentialsReturnsTrueOnSuccess() {
        AtomicReference<String> authHeader = new AtomicReference<>();
        server.createContext("/api/v1/users/self", exchange -> {
            authHeader.set(exchange.getRequestHeaders().getFirst("Authorization"));
            sendJson(exchange, 200, "{\"id\": 1, \"name\": \"Student\"}");
        });

        Configuration candidate = new Configuration();
        candidate.setCanvasDomain("http://127.0.0.1:" + server.getAddress().getPort());
        candidate.setApiKey("valid-token");

        assertTrue(dataAccess.validateCredentials(candidate));
        assertEquals("Bearer valid-token", authHeader.get());
    }

    @Test
    void validateCredentialsReturnsFalseOnUnauthorized() {
        server.createContext("/api/v1/users/self", exchange ->
                sendJson(exchange, 401, "{\"errors\":[{\"message\":\"Invalid access token.\"}]}")
        );

        Configuration candidate = new Configuration();
        candidate.setCanvasDomain("http://127.0.0.1:" + server.getAddress().getPort());
        candidate.setApiKey("bad-token");

        assertFalse(dataAccess.validateCredentials(candidate));
        assertFalse(dataAccess.validateCredentials(null));
    }

    @Test
    void validateCredentialsReturnsFalseOnMalformedUrlOrBlankFields() {
        Configuration malformed = new Configuration();
        malformed.setCanvasDomain("not a valid url");
        malformed.setApiKey("some-token");

        Configuration blank = new Configuration();
        blank.setCanvasDomain("   ");
        blank.setApiKey("some-token");

        assertFalse(dataAccess.validateCredentials(malformed));
        assertFalse(dataAccess.validateCredentials(blank));
    }

    @Test
    void getCoursesFollowsEveryPageOnTheConfiguredHost() {
        AtomicReference<String> secondPageAuth = new AtomicReference<>();
        server.createContext("/api/v1/courses", exchange -> {
            if (exchange.getRequestURI().getQuery().contains("page=2")) {
                secondPageAuth.set(exchange.getRequestHeaders().getFirst("Authorization"));
                sendJson(exchange, 200, "[{\"id\": 2, \"course_code\": \"MAT223\"}]");
                return;
            }
            // A different host in the header must not receive the token.
            exchange.getResponseHeaders().set("Link",
                    "<https://elsewhere.invalid/api/v1/courses?page=2&per_page=100>; rel=\"next\"");
            sendJson(exchange, 200, "[{\"id\": 1, \"course_code\": \"CSC207\"}]");
        });

        List<Course> courses = dataAccess.getCourses();

        assertEquals(List.of(1, 2), courses.stream().map(Course::getId).toList());
        assertEquals("Bearer secret-token", secondPageAuth.get());
    }

    @Test
    void getCoursesSkipsDateRestrictedCourses() {
        server.createContext("/api/v1/courses", exchange -> sendJson(exchange, 200,
                "[{\"id\": 1, \"access_restricted_by_date\": true}, {\"id\": 2, \"course_code\": \"MAT223\"}]"));

        assertEquals(List.of(2), dataAccess.getCourses().stream().map(Course::getId).toList());
    }

    @Test
    void errorStatusIsReported() {
        server.createContext("/api/v1/courses", exchange -> sendJson(exchange, 401, "{\"errors\": []}"));

        CanvasRequestException failure = assertThrows(CanvasRequestException.class, dataAccess::getCourses);

        assertEquals("Canvas returned HTTP 401", failure.getMessage());
    }

    private static void sendJson(com.sun.net.httpserver.HttpExchange exchange, int statusCode, String body)
            throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(statusCode, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }
}
