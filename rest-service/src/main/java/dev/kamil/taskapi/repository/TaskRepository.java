package dev.kamil.taskapi.repository;

import dev.kamil.taskapi.domain.Task;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TaskRepository extends JpaRepository<Task, Long> {
    @Query("select t from Task t join fetch t.project where t.project.id = :projectId order by t.id")
    List<Task> findAllWithProjectByProjectId(@Param("projectId") Long projectId);
}
