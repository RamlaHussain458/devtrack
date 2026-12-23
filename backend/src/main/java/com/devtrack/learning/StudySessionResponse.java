package com.devtrack.learning;

import java.time.LocalDate;

public record StudySessionResponse(Long id, Long goalId, LocalDate studiedOn, int minutes) {

    static StudySessionResponse from(StudySession session) {
        return new StudySessionResponse(session.getId(), session.getGoalId(),
                session.getStudiedOn(), session.getMinutes());
    }
}