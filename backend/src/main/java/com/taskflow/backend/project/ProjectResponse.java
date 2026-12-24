package com.taskflow.backend.project;

import java.time.Instant;

public record ProjectResponse(
        Long id,
        String name,
        String description,
        Instant createdAt,
        long totalTasks,
        long doneTasks
) {

    static ProjectResponse from(Project project, long totalTasks, long doneTasks) {
        return new ProjectResponse(
                project.getId(),
                project.getName(),
                project.getDescription(),
                project.getCreatedAt(),
                totalTasks,
                doneTasks
        );
    }
}