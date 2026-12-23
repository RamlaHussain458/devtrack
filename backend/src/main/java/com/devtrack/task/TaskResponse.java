package com.devtrack.task;

import java.time.Instant;

public record TaskResponse(Long id, Long projectId, String title, boolean completed, Instant completedAt) {

    static TaskResponse from(Task task) {
        return new TaskResponse(task.getId(), task.getProjectId(), task.getTitle(),
                task.getCompletedAt() != null, task.getCompletedAt());
    }
}