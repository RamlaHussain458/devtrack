package com.devtrack.learning;

import com.devtrack.common.CurrentUser;
import com.devtrack.common.NotFoundException;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class LearningService {

    private final LearningGoalRepository goals;
    private final StudySessionRepository sessions;
    private final CurrentUser currentUser;
    private final Clock clock;

    public LearningService(LearningGoalRepository goals, StudySessionRepository sessions,
                           CurrentUser currentUser, Clock clock) {
        this.goals = goals;
        this.sessions = sessions;
        this.currentUser = currentUser;
        this.clock = clock;
    }

    public List<LearningGoalResponse> listGoals() {
        List<LearningGoal> found = goals.findByUserIdOrderByIdAsc(currentUser.id());
        if (found.isEmpty()) {
            return List.of();
        }
        List<Long> ids = found.stream().map(LearningGoal::getId).toList();
        Map<Long, Long> minutesByGoal = new HashMap<>();
        for (GoalMinutes row : sessions.sumMinutesByGoal(ids, startOfWeek())) {
            minutesByGoal.put(row.getGoalId(), row.getMinutes());
        }
        return found.stream()
                .map(goal -> LearningGoalResponse.from(goal, minutesByGoal.getOrDefault(goal.getId(), 0L)))
                .toList();
    }

    @Transactional
    public LearningGoalResponse createGoal(LearningGoalRequest request) {
        LearningGoal goal = new LearningGoal(currentUser.id(), request.name(), request.weeklyTargetHours());
        return LearningGoalResponse.from(goals.save(goal), 0L);
    }

    @Transactional
    public void deleteGoal(Long goalId) {
        goals.delete(findGoal(goalId));
    }

    @Transactional
    public StudySessionResponse logSession(Long goalId, StudySessionRequest request) {
        findGoal(goalId);
        LocalDate date = request.studiedOn() != null ? request.studiedOn() : LocalDate.now(clock);
        return StudySessionResponse.from(sessions.save(new StudySession(goalId, date, request.minutes())));
    }

    public List<DayActivityResponse> activity(int days) {
        int count = Math.clamp(days, 1, 90);
        LocalDate today = LocalDate.now(clock);
        LocalDate first = today.minusDays(count - 1L);

        Map<LocalDate, Long> minutesByDay = new HashMap<>();
        for (DayMinutes row : sessions.sumMinutesByDay(currentUser.id(), first, today)) {
            minutesByDay.put(row.getStudyDate(), row.getMinutes());
        }
        return first.datesUntil(today.plusDays(1))
                .map(date -> new DayActivityResponse(date, minutesByDay.getOrDefault(date, 0L)))
                .toList();
    }

    private LocalDate startOfWeek() {
        return LocalDate.now(clock).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }

    private LearningGoal findGoal(Long goalId) {
        return goals.findByIdAndUserId(goalId, currentUser.id())
                .orElseThrow(() -> new NotFoundException("Learning goal " + goalId + " not found"));
    }
}