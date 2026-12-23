package com.devtrack.task;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "tasks")
public class Task {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "project_id", nullable = false, updatable = false)
    private Long projectId;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(name = "completed_at")
    private Instant completedAt;

    protected Task() {
    }

    public Task(Long projectId, String title, boolean completed) {
        this.projectId = projectId;
        this.title = title;
        this.completedAt = completed ? Instant.now() : null;
    }

    public void update(String title, boolean completed) {
        this.title = title;
        if (completed && completedAt == null) {
            completedAt = Instant.now();
        } else if (!completed) {
            completedAt = null;
        }
    }

    public Long getId() { return id; }
    public Long getProjectId() { return projectId; }
    public String getTitle() { return title; }
    public Instant getCompletedAt() { return completedAt; }
}