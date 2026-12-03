package dev.kamil.taskapi.repository;

import dev.kamil.taskapi.domain.Project;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProjectRepository extends JpaRepository<Project, Long> { }
