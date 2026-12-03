package dev.kamil.taskapi.service;

import dev.kamil.taskapi.domain.Project;
import dev.kamil.taskapi.dto.CreateProjectRequest;
import dev.kamil.taskapi.dto.ProjectResponse;
import dev.kamil.taskapi.dto.UpdateProjectRequest;
import dev.kamil.taskapi.repository.ProjectRepository;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ProjectService {
    private final ProjectRepository repository;

    @Autowired
    public ProjectService(ProjectRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<ProjectResponse> findAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ProjectResponse findById(Long id) {
        return toResponse(getProject(id));
    }

    public ProjectResponse create(CreateProjectRequest request) {
        return toResponse(repository.save(new Project(request.name().trim(), request.description())));
    }

    public ProjectResponse update(Long id, UpdateProjectRequest request) {
        Project project = getProject(id);
        project.setName(request.name().trim());
        project.setDescription(request.description());
        return toResponse(repository.save(project));
    }

    public void delete(Long id) {
        repository.delete(getProject(id));
    }

    public Project getProject(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Project " + id + " was not found"));
    }

    private ProjectResponse toResponse(Project project) {
        return new ProjectResponse(project.getId(), project.getName(), project.getDescription());
    }
}
