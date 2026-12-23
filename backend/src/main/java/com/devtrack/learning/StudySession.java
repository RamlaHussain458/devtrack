package com.devtrack.learning;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "study_sessions")
public class StudySession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "goal_id", nullable = false, updatable = false)
    private Long goalId;

    @Column(name = "studied_on", nullable = false)
    private LocalDate studiedOn;

    @Column(nullable = false)
    private int minutes;

    protected StudySession() {
    }

    public StudySession(Long goalId, LocalDate studiedOn, int minutes) {
        this.goalId = goalId;
        this.studiedOn = studiedOn;
        this.minutes = minutes;
    }

    public Long getId() { return id; }
    public Long getGoalId() { return goalId; }
    public LocalDate getStudiedOn() { return studiedOn; }
    public int getMinutes() { return minutes; }
}