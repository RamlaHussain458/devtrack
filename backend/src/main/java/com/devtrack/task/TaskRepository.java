package com.devtrack.task;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findByProjectIdOrderByIdAsc(Long projectId);

    Optional<Task> findByIdAndProjectId(Long id, Long projectId);
}