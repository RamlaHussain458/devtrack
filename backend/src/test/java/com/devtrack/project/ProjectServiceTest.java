package com.devtrack.project;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.devtrack.TestcontainersConfiguration;
import com.devtrack.common.NotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;
import com.devtrack.TestUserConfiguration;

@SpringBootTest
@Import({TestcontainersConfiguration.class, TestUserConfiguration.class})
@Transactional
class ProjectServiceTest {

    @Autowired
    ProjectService service;

    @Test
    void createdProjectAppearsInList() {
        service.create(new ProjectRequest("Test project", ProjectStatus.ACTIVE));

        var page = service.list(0, 20);

        assertThat(page.items()).extracting(ProjectResponse::name).contains("Test project");
    }

    @Test
    void missingProjectThrowsNotFound() {
        assertThatThrownBy(() -> service.get(999_999L)).isInstanceOf(NotFoundException.class);
    }
}