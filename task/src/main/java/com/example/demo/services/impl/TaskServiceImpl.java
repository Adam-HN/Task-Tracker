package com.example.demo.services.impl;

import com.example.demo.domain.entities.Task;
import com.example.demo.domain.entities.TaskList;
import com.example.demo.domain.entities.TaskPriority;
import com.example.demo.domain.entities.TaskStatus;
import com.example.demo.repositories.TaskListRepository;
import com.example.demo.repositories.TaskRepository;
import com.example.demo.services.TaskService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@Service
public class TaskServiceImpl implements TaskService {
    TaskListRepository taskListRepository;
    TaskRepository taskRepository;

    public TaskServiceImpl(TaskListRepository taskListRepository, TaskRepository taskRepository) {
        this.taskListRepository = taskListRepository;
        this.taskRepository = taskRepository;
    }

    @Override
    public List<Task> listTasks(UUID taskListId) {
        return taskRepository.findByTaskListId(taskListId);
    }

    @Override
    public Task createTask(UUID taskListId, Task task) {
        if(task.getId() != null) throw new IllegalArgumentException("Task already has an ID!");

        if(task.getTitle() == null || task.getTitle().isBlank()) {
            throw new IllegalArgumentException("Task must have a title");
        }

        TaskPriority priority = Optional.ofNullable(task.getPriority())
                                    .orElse(TaskPriority.MEDIUM);

        TaskList taskList = taskListRepository
                                .findById(taskListId)
                                .orElseThrow(() ->
                                        new IllegalArgumentException("Invalid Task List ID provided!")
                                );
        LocalDateTime now = LocalDateTime.now();
        return taskRepository.save(new Task(
                null,
                task.getTitle(),
                task.getDescription(),
                task.getDueDate(),
                priority,
                TaskStatus.OPEN,
                now,
                now,
                taskList
        ));
    }

    @Override
    public Optional<Task> getTask(UUID taskListId, UUID taskId) {
        return taskRepository.findByTaskListIdAndId(taskListId, taskId);
    }

    @Override
    public Task updateTask(UUID taskListId, UUID taskId, Task task) {
        if(task.getId() == null) throw new IllegalArgumentException("Task must have an ID!");

        if(!Objects.equals(taskId, task.getId())) throw new IllegalArgumentException("Task IDs do not match");

        if(task.getPriority() == null) throw new IllegalArgumentException("Task must have a priority");

        if(task.getStatus() == null) throw new IllegalArgumentException("Task must have a valid status");

        Task existingTask = taskRepository.findByTaskListIdAndId(
                taskListId, task.getId()
        ).orElseThrow(() -> new IllegalArgumentException("Task not found!"));

        existingTask.setTitle(task.getTitle());
        existingTask.setDescription(task.getDescription());
        existingTask.setDueDate(task.getDueDate());
        existingTask.setPriority(task.getPriority());
        existingTask.setStatus(task.getStatus());
        existingTask.setUpdated(LocalDateTime.now());

        return taskRepository.save(existingTask);
    }

    @Transactional
    @Override
    public void deleteTask(UUID taskListId, UUID taskId) {
        taskRepository.deleteByTaskListIdAndId(taskListId, taskId);
    }
}
