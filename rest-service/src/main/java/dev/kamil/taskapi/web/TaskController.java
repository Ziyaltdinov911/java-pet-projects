package dev.kamil.taskapi.web;

import dev.kamil.taskapi.dto.CreateTaskRequest;
import dev.kamil.taskapi.dto.TaskResponse;
import dev.kamil.taskapi.service.TaskService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/projects/{projectId}/tasks")
public class TaskController {
    private final TaskService service;

    @Autowired
    public TaskController(TaskService service) { this.service = service; }

    @GetMapping
    public List<TaskResponse> findByProject(@PathVariable Long projectId) {
        return service.findByProject(projectId);
    }

    @PostMapping
    public ResponseEntity<TaskResponse> create(@PathVariable Long projectId,
                                                @Valid @RequestBody CreateTaskRequest request) {
        TaskResponse created = service.create(projectId, request);
        return ResponseEntity.created(URI.create("/api/projects/" + projectId + "/tasks/" + created.id()))
                .body(created);
    }
}
