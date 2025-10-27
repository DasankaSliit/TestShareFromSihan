package com.medistore.medistore.service;

import com.medistore.medistore.model.Task;
import com.medistore.medistore.repository.TaskRepository;
import com.medistore.medistore.task.dto.CreateTaskRequest;
import com.medistore.medistore.task.dto.TaskResponse;
import org.springframework.stereotype.Service;

@Service
public class TaskService {
    private final TaskRepository taskRepo;

    public TaskService(TaskRepository taskRepo) {
        this.taskRepo = taskRepo;
    }

    public TaskResponse create(CreateTaskRequest req) {
        Task t = new Task();
        t.setCode(req.getCode());
        t.setLabel(req.getLabel());
        taskRepo.save(t);
        return new TaskResponse(t.getCode(), t.getLabel());
    }
}
