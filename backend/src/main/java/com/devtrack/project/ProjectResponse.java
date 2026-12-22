package com.devtrack.project;

import java.time.Instant;

public record ProjectResponse(Long id, String name, ProjectStatus status, Instant createdAt) {

    static ProjectResponse from(Project project) {
        return new ProjectResponse(project.getId(), project.getName(),
                project.getStatus(), project.getCreatedAt());
    }
}