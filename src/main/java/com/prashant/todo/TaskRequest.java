package com.prashant.todo;

import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;

public record TaskRequest(
        @NotBlank(message = "Description must not be blank") String description,
        Boolean completed,
        LocalDate dueDate) {
    public Task toEntity() {
        Task t = new Task();
        t.setDescription(description);
        t.setCompleted(completed != null && completed);
        t.setDueDate(dueDate);
        return t;
    }
}