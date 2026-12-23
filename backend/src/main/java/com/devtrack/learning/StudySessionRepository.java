package com.devtrack.learning;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

interface StudySessionRepository extends JpaRepository<StudySession, Long> {

    @Query("""
            select s.goalId as goalId, sum(s.minutes) as minutes
            from StudySession s
            where s.goalId in :goalIds and s.studiedOn >= :fromDate
            group by s.goalId
            """)
    List<GoalMinutes> sumMinutesByGoal(@Param("goalIds") Collection<Long> goalIds,
                                       @Param("fromDate") LocalDate fromDate);

    @Query("""
            select s.studiedOn as studyDate, sum(s.minutes) as minutes
            from StudySession s
            where s.goalId in (select g.id from LearningGoal g where g.userId = :userId)
              and s.studiedOn between :fromDate and :toDate
            group by s.studiedOn
            """)
    List<DayMinutes> sumMinutesByDay(@Param("userId") Long userId,
                                     @Param("fromDate") LocalDate fromDate,
                                     @Param("toDate") LocalDate toDate);
}