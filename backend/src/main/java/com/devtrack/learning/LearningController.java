package com.devtrack.learning;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/learning-goals")
public class LearningController {

    private final LearningService service;

    public LearningController(LearningService service) {
        this.service = service;
    }

    @GetMapping
    List<LearningGoalResponse> list() {
        return service.listGoals();
    }

    @PostMapping
    ResponseEntity<LearningGoalResponse> create(@Valid @RequestBody LearningGoalRequest request) {
        LearningGoalResponse created = service.createGoal(request);
        return ResponseEntity.created(URI.create("/api/v1/learning-goals/" + created.id())).body(created);
    }

    @DeleteMapping("/{goalId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable Long goalId) {
        service.deleteGoal(goalId);
    }

    @PostMapping("/{goalId}/sessions")
    ResponseEntity<StudySessionResponse> logSession(@PathVariable Long goalId,
                                                    @Valid @RequestBody StudySessionRequest request) {
        StudySessionResponse created = service.logSession(goalId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
}