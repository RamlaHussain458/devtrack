package com.devtrack.learning;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LearningGoalRequest(
        @NotBlank @Size(max = 100) String name,
        @Min(1) @Max(80) int weeklyTargetHours) {
}