package com.devtrack.learning;

import static org.assertj.core.api.Assertions.assertThat;

import com.devtrack.TestcontainersConfiguration;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;
import com.devtrack.TestUserConfiguration;

@SpringBootTest
@Import({TestcontainersConfiguration.class, TestUserConfiguration.class})
@Transactional
class LearningServiceTest {

    @Autowired
    LearningService learning;

    @Test
    void activityFillsMissingDaysWithZero() {
        Long goalId = learning.createGoal(new LearningGoalRequest("React", 6)).id();
        learning.logSession(goalId, new StudySessionRequest(null, 30));

        List<DayActivityResponse> days = learning.activity(14);

        assertThat(days).hasSize(14);
        assertThat(days.getFirst().minutes()).isZero();
        assertThat(days.getLast().minutes()).isEqualTo(30L);
    }

    @Test
    void weeklyProgressCountsThisWeeksMinutes() {
        Long goalId = learning.createGoal(new LearningGoalRequest("AWS", 4)).id();
        learning.logSession(goalId, new StudySessionRequest(null, 45));

        LearningGoalResponse goal = learning.listGoals().stream()
                .filter(g -> g.id().equals(goalId))
                .findFirst()
                .orElseThrow();

        assertThat(goal.minutesThisWeek()).isEqualTo(45L);
    }
}