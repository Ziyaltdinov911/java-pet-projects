package dev.kamil.taskapi.service;

import dev.kamil.taskapi.domain.Project;
import dev.kamil.taskapi.domain.Task;
import dev.kamil.taskapi.dto.CreateTaskRequest;
import dev.kamil.taskapi.dto.TaskResponse;
import dev.kamil.taskapi.repository.TaskRepository;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class TaskService {
    private final ProjectService projectService;
    private final TaskRepository taskRepository;

    @Autowired
    public TaskService(ProjectService projectService, TaskRepository taskRepository) {
        this.projectService = projectService;
        this.taskRepository = taskRepository;
    }

    public TaskResponse create(Long projectId, CreateTaskRequest request) {
        Project project = projectService.getProject(projectId);
        Task task = taskRepository.save(new Task(project, request.title().trim(), request.status()));
        return toResponse(task);
    }

    @Transactional(readOnly = true)
    public List<TaskResponse> findByProject(Long projectId) {
        projectService.getProject(projectId);
        return taskRepository.findAllWithProjectByProjectId(projectId).stream()
                .map(this::toResponse).toList();
    }

    private TaskResponse toResponse(Task task) {
        return new TaskResponse(task.getId(), task.getTitle(), task.getStatus(),
                task.getProject().getId(), task.getProject().getName());
    }
}
