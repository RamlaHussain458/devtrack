package com.devtrack.learning;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.PastOrPresent;
import java.time.LocalDate;

public record StudySessionRequest(
        @PastOrPresent LocalDate studiedOn,
        @Min(1) @Max(1440) int minutes) {
}