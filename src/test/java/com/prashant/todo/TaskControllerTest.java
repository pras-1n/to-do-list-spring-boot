package com.prashant.todo;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TaskController.class)
class TaskControllerTest {

    @Autowired
    MockMvc mvc;
    @MockitoBean
    TaskService service;

    private Task task(Long id, String description) {
        Task t = new Task();
        t.setId(id);
        t.setDescription(description);
        t.setDueDate(LocalDate.of(2026, 12, 30));
        return t;
    }

    @Test
    void getAllReturnsTasks() throws Exception {
        when(service.findAll(null)).thenReturn(List.of(task(1L, "Learn Spring")));

        mvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].description").value("Learn Spring"))
                .andExpect(jsonPath("$[0].completed").value(false));
    }

    @Test
    void createReturns201() throws Exception {
        when(service.create(any(Task.class))).thenReturn(task(1L, "New task"));

        mvc.perform(post("/api/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"description\":\"New task\",\"dueDate\":\"2026-12-30\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.description").value("New task"));
    }

    @Test
    void createWithBlankDescriptionReturns400() throws Exception {
        mvc.perform(post("/api/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"description\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Description must not be blank"));
    }

    @Test
    void updateMissingTaskReturns404() throws Exception {
        when(service.update(eq(99L), any(Task.class))).thenThrow(new TaskNotFoundException(99L));

        mvc.perform(put("/api/tasks/99")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"description\":\"x\"}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Task 99 not found"));
    }

    @Test
    void deleteReturns204() throws Exception {
        mvc.perform(delete("/api/tasks/1"))
                .andExpect(status().isNoContent());
    }
}