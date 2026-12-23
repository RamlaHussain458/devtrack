package com.devtrack.learning;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

interface LearningGoalRepository extends JpaRepository<LearningGoal, Long> {

    List<LearningGoal> findByUserIdOrderByIdAsc(Long userId);

    Optional<LearningGoal> findByIdAndUserId(Long id, Long userId);
}