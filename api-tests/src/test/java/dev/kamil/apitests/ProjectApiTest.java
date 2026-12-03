package dev.kamil.apitests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class ProjectApiTest {
    private static String baseUrl;
    private static String dbUrl;
    private static String dbUser;
    private static String dbPassword;
    private static HttpClient http;
    private static ObjectMapper mapper;

    @BeforeAll
    static void configure() {
        baseUrl = env("APP_BASE_URL", "http://localhost:8080");
        dbUrl = env("DB_URL", "jdbc:postgresql://localhost:5433/pet_projects");
        dbUser = env("DB_USER", "pet_user");
        dbPassword = env("DB_PASSWORD", "pet_password");
        http = HttpClient.newHttpClient();
        mapper = new ObjectMapper();
    }

    @Test
    void createTaskPersistsProjectRelationshipAndCrudWorks() throws Exception {
        String unique = UUID.randomUUID().toString().substring(0, 8);
        HttpResponse<String> createdProject = send("POST", "/api/projects",
                Map.of("name", "API test " + unique, "description", "Created over HTTP"));
        assertEquals(201, createdProject.statusCode(), createdProject.body());
        long projectId = mapper.readTree(createdProject.body()).get("id").asLong();

        HttpResponse<String> createdTask = send("POST", "/api/projects/" + projectId + "/tasks",
                Map.of("title", "Verify committed row " + unique, "status", "TODO"));
        assertEquals(201, createdTask.statusCode(), createdTask.body());
        JsonNode taskJson = mapper.readTree(createdTask.body());
        long taskId = taskJson.get("id").asLong();
        assertEquals("API test " + unique, taskJson.get("projectName").asText());

        // Read from a separate connection after the HTTP response: the service transaction has committed.
        try (Connection connection = DriverManager.getConnection(dbUrl, dbUser, dbPassword)) {
            connection.setReadOnly(true);
            connection.setAutoCommit(false);
            try (PreparedStatement statement = connection.prepareStatement(
                    "SELECT p.name, t.title, t.status FROM tasks t " +
                    "JOIN projects p ON p.id = t.project_id WHERE t.id = ?")) {
                statement.setLong(1, taskId);
                try (ResultSet rows = statement.executeQuery()) {
                    assertTrue(rows.next(), "Expected task row to be committed");
                    assertEquals("API test " + unique, rows.getString("name"));
                    assertEquals("Verify committed row " + unique, rows.getString("title"));
                    assertEquals("TODO", rows.getString("status"));
                }
            } finally {
                connection.rollback(); // This test transaction is read-only.
            }
        }

        HttpResponse<String> updated = send("PUT", "/api/projects/" + projectId,
                Map.of("name", "Updated " + unique, "description", "Updated over HTTP"));
        assertEquals(200, updated.statusCode(), updated.body());
        assertEquals("Updated " + unique, mapper.readTree(updated.body()).get("name").asText());
        assertEquals(200, send("GET", "/api/projects/" + projectId, null).statusCode());
        assertEquals(204, send("DELETE", "/api/projects/" + projectId, null).statusCode());
    }

    @Test
    void returnsNotFoundForUnknownProject() throws Exception {
        HttpResponse<String> response = send("GET", "/api/projects/999999", null);
        assertEquals(404, response.statusCode(), response.body());
    }

    @Test
    void rejectsUnknownTaskStatus() throws Exception {
        String unique = UUID.randomUUID().toString().substring(0, 8);
        HttpResponse<String> createdProject = send("POST", "/api/projects",
                Map.of("name", "Status test " + unique, "description", "Invalid enum test"));
        assertEquals(201, createdProject.statusCode(), createdProject.body());
        long projectId = mapper.readTree(createdProject.body()).get("id").asLong();

        HttpResponse<String> invalidTask = send("POST", "/api/projects/" + projectId + "/tasks",
                Map.of("title", "Invalid status", "status", "BLOCKED"));
        assertEquals(400, invalidTask.statusCode(), invalidTask.body());
        assertEquals(204, send("DELETE", "/api/projects/" + projectId, null).statusCode());
    }

    @Test
    void rejectsBlankProjectName() throws Exception {
        HttpResponse<String> response = send("POST", "/api/projects",
                Map.of("name", " ", "description", "invalid"));
        assertEquals(400, response.statusCode(), response.body());
    }

    private static HttpResponse<String> send(String method, String path, Object body) throws Exception {
        HttpRequest.Builder request = HttpRequest.newBuilder(URI.create(baseUrl + path))
                .header("Accept", "application/json");
        if (body != null) {
            request.header("Content-Type", "application/json")
                    .method(method, HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(body)));
        } else {
            request.method(method, HttpRequest.BodyPublishers.noBody());
        }
        return http.send(request.build(), HttpResponse.BodyHandlers.ofString());
    }

    private static String env(String key, String fallback) {
        String value = System.getenv(key);
        return value == null || value.isBlank() ? fallback : value;
    }
}
