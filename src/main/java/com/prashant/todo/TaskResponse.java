package com.prashant.todo;

import java.time.LocalDate;

public record TaskResponse(
        Long id,
        String description,
        boolean completed,
        LocalDate dueDate) {
    public static TaskResponse from(Task t) {
        return new TaskResponse(t.getId(), t.getDescription(), t.isCompleted(), t.getDueDate());
    }
}