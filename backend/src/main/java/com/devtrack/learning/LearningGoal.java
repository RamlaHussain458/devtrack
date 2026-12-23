package com.devtrack.learning;

import jakarta.persistence.*;

@Entity
@Table(name = "learning_goals")
public class LearningGoal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false, updatable = false)
    private Long userId;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(name = "weekly_target_hours", nullable = false)
    private int weeklyTargetHours;

    protected LearningGoal() {
    }

    public LearningGoal(Long userId, String name, int weeklyTargetHours) {
        this.userId = userId;
        this.name = name;
        this.weeklyTargetHours = weeklyTargetHours;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public int getWeeklyTargetHours() { return weeklyTargetHours; }
}