package com.devtrack.project;

import com.devtrack.common.CurrentUser;
import com.devtrack.common.NotFoundException;
import com.devtrack.common.PageResponse;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ProjectService {

    private final ProjectRepository repository;
    private final CurrentUser currentUser;

    public ProjectService(ProjectRepository repository, CurrentUser currentUser) {
        this.repository = repository;
        this.currentUser = currentUser;
    }

    public PageResponse<ProjectResponse> list(int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.clamp(size, 1, 100),
                Sort.by("createdAt").descending());
        return PageResponse.from(repository.findByUserId(currentUser.id(), pageable)
                .map(ProjectResponse::from));
    }

    public ProjectResponse get(Long id) {
        return ProjectResponse.from(find(id));
    }

    public void requireOwned(Long id) {
        find(id);
    }

    @Transactional
    public ProjectResponse create(ProjectRequest request) {
        Project project = new Project(currentUser.id(), request.name(), request.status());
        return ProjectResponse.from(repository.save(project));
    }

    @Transactional
    public ProjectResponse update(Long id, ProjectRequest request) {
        Project project = find(id);
        project.update(request.name(), request.status());
        return ProjectResponse.from(project);
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(find(id));
    }

    private Project find(Long id) {
        return repository.findByIdAndUserId(id, currentUser.id())
                .orElseThrow(() -> new NotFoundException("Project " + id + " not found"));
    }
}