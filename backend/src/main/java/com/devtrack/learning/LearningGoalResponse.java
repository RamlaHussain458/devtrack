package com.devtrack.learning;

public record LearningGoalResponse(Long id, String name, int weeklyTargetHours, long minutesThisWeek) {

    static LearningGoalResponse from(LearningGoal goal, long minutesThisWeek) {
        return new LearningGoalResponse(goal.getId(), goal.getName(), goal.getWeeklyTargetHours(), minutesThisWeek);
    }
}