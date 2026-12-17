package com.prashant.todo;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;

@Entity
public class Task {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Description must not be blank")
    private String description;

    private boolean completed = false;
    private LocalDate dueDate; // stretch goal

    // getters and setters for all fields
}