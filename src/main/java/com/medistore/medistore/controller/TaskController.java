package com.medistore.medistore.controller;

import com.medistore.medistore.repository.TaskRepository;
import com.medistore.medistore.task.dto.TaskResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskRepository taskRepo;

    public TaskController(TaskRepository taskRepo) {
        this.taskRepo = taskRepo;
    }

    // Dropdown data: GET /api/tasks
    @GetMapping
    public List<TaskResponse> getTasks() {
        return taskRepo.findByEnabledTrue()
                .stream()
                .map(t -> new TaskResponse(t.getCode(), t.getLabel()))
                .toList();
    }
}