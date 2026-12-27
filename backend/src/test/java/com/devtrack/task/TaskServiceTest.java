package com.devtrack.task;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.devtrack.TestcontainersConfiguration;
import com.devtrack.common.NotFoundException;
import com.devtrack.project.ProjectRequest;
import com.devtrack.project.ProjectService;
import com.devtrack.project.ProjectStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;
import com.devtrack.TestUserConfiguration;

@SpringBootTest
@Import({TestcontainersConfiguration.class, TestUserConfiguration.class})
@Transactional
class TaskServiceTest {

    @Autowired
    ProjectService projects;

    @Autowired
    TaskService tasks;

    @Test
    void completingATaskSetsItsCompletionTime() {
        Long projectId = projects.create(new ProjectRequest("Test project", ProjectStatus.ACTIVE)).id();
        TaskResponse created = tasks.create(projectId, new TaskRequest("Write tests", false));

        assertThat(created.completed()).isFalse();

        TaskResponse updated = tasks.update(projectId, created.id(), new TaskRequest("Write tests", true));

        assertThat(updated.completed()).isTrue();
        assertThat(updated.completedAt()).isNotNull();
    }

    @Test
    void tasksOfAnUnknownProjectAreNotFound() {
        assertThatThrownBy(() -> tasks.list(999_999L)).isInstanceOf(NotFoundException.class);
    }
}