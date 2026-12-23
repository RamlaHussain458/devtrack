package com.devtrack.task;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/projects/{projectId}/tasks")
public class TaskController {

    private final TaskService service;

    public TaskController(TaskService service) {
        this.service = service;
    }

    @GetMapping
    List<TaskResponse> list(@PathVariable Long projectId) {
        return service.list(projectId);
    }

    @PostMapping
    ResponseEntity<TaskResponse> create(@PathVariable Long projectId, @Valid @RequestBody TaskRequest request) {
        TaskResponse created = service.create(projectId, request);
        return ResponseEntity.created(URI.create("/api/v1/projects/" + projectId + "/tasks/" + created.id()))
                .body(created);
    }

    @PutMapping("/{taskId}")
    TaskResponse update(@PathVariable Long projectId, @PathVariable Long taskId,
                        @Valid @RequestBody TaskRequest request) {
        return service.update(projectId, taskId, request);
    }

    @DeleteMapping("/{taskId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable Long projectId, @PathVariable Long taskId) {
        service.delete(projectId, taskId);
    }
}