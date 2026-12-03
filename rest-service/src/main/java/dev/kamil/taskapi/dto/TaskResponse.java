package dev.kamil.taskapi.dto;

import dev.kamil.taskapi.domain.TaskStatus;

public record TaskResponse(Long id, String title, TaskStatus status, Long projectId, String projectName) { }
