package com.devtrack.task;

import com.devtrack.common.NotFoundException;
import com.devtrack.project.ProjectService;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class TaskService {

    private final TaskRepository repository;
    private final ProjectService projects;

    public TaskService(TaskRepository repository, ProjectService projects) {
        this.repository = repository;
        this.projects = projects;
    }

    public List<TaskResponse> list(Long projectId) {
        projects.requireOwned(projectId);
        return repository.findByProjectIdOrderByIdAsc(projectId).stream()
                .map(TaskResponse::from)
                .toList();
    }

    @Transactional
    public TaskResponse create(Long projectId, TaskRequest request) {
        projects.requireOwned(projectId);
        Task task = new Task(projectId, request.title(), request.completed());
        return TaskResponse.from(repository.save(task));
    }

    @Transactional
    public TaskResponse update(Long projectId, Long taskId, TaskRequest request) {
        projects.requireOwned(projectId);
        Task task = find(projectId, taskId);
        task.update(request.title(), request.completed());
        return TaskResponse.from(task);
    }

    @Transactional
    public void delete(Long projectId, Long taskId) {
        projects.requireOwned(projectId);
        repository.delete(find(projectId, taskId));
    }

    private Task find(Long projectId, Long taskId) {
        return repository.findByIdAndProjectId(taskId, projectId)
                .orElseThrow(() -> new NotFoundException("Task " + taskId + " not found"));
    }
}