package com.prashant.todo;

import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;

@Service
public class TaskService {
    private final TaskRepository repo;

    public TaskService(TaskRepository repo) {
        this.repo = repo;
    }

    public List<Task> findAll(Boolean completed) {
        return completed == null ? repo.findAll() : repo.findByCompleted(completed);
    }

    public Task create(Task t) {
        return repo.save(t);
    }

    public Task update(Long id, Task in) {
        Task t = repo.findById(id).orElseThrow(() -> new TaskNotFoundException(id));
        t.setDescription(in.getDescription());
        t.setCompleted(in.isCompleted());
        t.setDueDate(in.getDueDate());
        return repo.save(t);
    }

    public void delete(Long id) {
        if (!repo.existsById(id))
            throw new TaskNotFoundException(id);
        repo.deleteById(id);
    }

    public List<Task> overdue() {
        return repo.findByDueDateBeforeAndCompletedFalse(LocalDate.now());
    }
}