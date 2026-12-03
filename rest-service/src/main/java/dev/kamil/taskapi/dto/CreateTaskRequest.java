package dev.kamil.taskapi.dto;

import dev.kamil.taskapi.domain.TaskStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateTaskRequest(
        @NotBlank @Size(max = 160) String title,
        @NotNull TaskStatus status
) { }
