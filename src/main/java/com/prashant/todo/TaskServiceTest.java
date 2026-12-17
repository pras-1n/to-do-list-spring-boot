package com.prashant.todo;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
class TaskServiceTest {

    @Autowired
    TaskService service;
    @Autowired
    TaskRepository repo;

    @BeforeEach
    void clean() {
        repo.deleteAll();
    }

    private Task task(String description, LocalDate due) {
        Task t = new Task();
        t.setDescription(description);
        t.setDueDate(due);
        return t;
    }

    @Test
    void createSavesTaskAsNotCompleted() {
        Task saved = service.create(task("Write tests", null));

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.isCompleted()).isFalse();
    }

    @Test
    void filtersByCompletedStatus() {
        Task done = task("Done task", null);
        done.setCompleted(true);
        service.create(done);
        service.create(task("Open task", null));

        assertThat(service.findAll(true)).hasSize(1);
        assertThat(service.findAll(false)).hasSize(1);
        assertThat(service.findAll(null)).hasSize(2);
    }

    @Test
    void overdueReturnsOnlyPastDueIncompleteTasks() {
        service.create(task("Late", LocalDate.now().minusDays(3)));
        service.create(task("Future", LocalDate.now().plusDays(3)));

        Task lateDone = task("Late but done", LocalDate.now().minusDays(5));
        lateDone.setCompleted(true);
        service.create(lateDone);

        List<Task> overdue = service.overdue();

        assertThat(overdue).hasSize(1);
        assertThat(overdue.get(0).getDescription()).isEqualTo("Late");
    }

    @Test
    void updateChangesFields() {
        Task saved = service.create(task("Old", null));

        Task changes = task("New", LocalDate.of(2026, 12, 30));
        changes.setCompleted(true);
        Task updated = service.update(saved.getId(), changes);

        assertThat(updated.getDescription()).isEqualTo("New");
        assertThat(updated.isCompleted()).isTrue();
    }

    @Test
    void updateAndDeleteThrowWhenTaskMissing() {
        assertThatThrownBy(() -> service.update(999L, task("x", null)))
                .isInstanceOf(TaskNotFoundException.class);
        assertThatThrownBy(() -> service.delete(999L))
                .isInstanceOf(TaskNotFoundException.class);
    }
}