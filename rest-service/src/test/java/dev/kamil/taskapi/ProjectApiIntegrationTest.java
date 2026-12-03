package dev.kamil.taskapi;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ProjectApiIntegrationTest {
    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void cleanDatabase() {
        jdbcTemplate.update("DELETE FROM tasks");
        jdbcTemplate.update("DELETE FROM projects");
    }

    @Test
    void createsProjectAndTaskThenVerifiesPersistedJoinAndCrud() throws Exception {
        MvcResult projectResult = mockMvc.perform(post("/api/projects")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(Map.of("name", "Test project", "description", "Integration test"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Test project"))
                .andReturn();
        long projectId = readId(projectResult);

        MvcResult taskResult = mockMvc.perform(post("/api/projects/{id}/tasks", projectId)
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(Map.of("title", "Check SQL join", "status", "TODO"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.projectName").value("Test project"))
                .andReturn();
        long taskId = readId(taskResult);

        List<Map<String, Object>> joinedRows = jdbcTemplate.queryForList(
                "SELECT p.name AS project_name, t.title AS task_title, t.status " +
                "FROM tasks t JOIN projects p ON p.id = t.project_id WHERE t.id = ?", taskId);
        assertEquals(1, joinedRows.size());
        assertEquals("Test project", joinedRows.get(0).get("project_name"));
        assertEquals("Check SQL join", joinedRows.get(0).get("task_title"));

        mockMvc.perform(put("/api/projects/{id}", projectId)
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(Map.of("name", "Updated project", "description", "Updated"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated project"));
        mockMvc.perform(get("/api/projects/{id}", projectId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description").value("Updated"));
        mockMvc.perform(delete("/api/projects/{id}", projectId)).andExpect(status().isNoContent());
        assertEquals(0, jdbcTemplate.queryForList("SELECT id FROM projects WHERE id = ?", projectId).size());
        assertEquals(0, jdbcTemplate.queryForObject("SELECT COUNT(*) FROM tasks WHERE id = ?", Integer.class, taskId));
    }

    @Test
    void returnsNotFoundForUnknownProject() throws Exception {
        mockMvc.perform(get("/api/projects/{id}", 999999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Project 999999 was not found"));
    }

    @Test
    void rejectsBlankProjectName() throws Exception {
        mockMvc.perform(post("/api/projects")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(Map.of("name", "  ", "description", "invalid"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }

    private long readId(MvcResult result) throws Exception {
        JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString());
        return body.get("id").asLong();
    }
}
