package com.devtrack.learning;

import java.time.LocalDate;

public record DayActivityResponse(LocalDate date, long minutes) {
}