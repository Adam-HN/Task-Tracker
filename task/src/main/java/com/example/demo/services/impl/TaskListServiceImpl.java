package com.example.demo.services.impl;

import com.example.demo.domain.entities.TaskList;
import com.example.demo.repositories.TaskListRepository;
import com.example.demo.services.TaskListService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@Service
public class TaskListServiceImpl implements TaskListService {
    private final TaskListRepository taskListRepository;

    public TaskListServiceImpl(TaskListRepository taskListRepository) {
        this.taskListRepository = taskListRepository;
    }

    @Override
    public List<TaskList> listTaskLists() {
        return taskListRepository.findAll();
    }

    @Override
    public TaskList createTaskList(TaskList taskList) {
        if(taskList.getId() != null) throw new IllegalArgumentException("Task list already has an ID");

        if(taskList.getTitle() == null || taskList.getTitle().isBlank()) throw new IllegalArgumentException(("Task list title must be present"));

        LocalDateTime now = LocalDateTime.now();

        return taskListRepository.save(new TaskList(
                null,
                taskList.getTitle(),
                taskList.getDescription(),
                null,
                now,
                now
        ));
    }

    @Override
    public Optional<TaskList> getTaskList(UUID id) {
        return taskListRepository.findById(id);
    }

    @Override
    public TaskList updateTaskList(UUID taskListId, TaskList taskList) {
        if(taskList.getId() == null) throw new IllegalArgumentException("Task list must have an Id");

        if(!Objects.equals(taskList.getId().toString(),taskListId.toString())) throw new IllegalArgumentException("Changing task list Id is not permitted!");

        TaskList existingTaskList = taskListRepository.findById(taskListId)
                .orElseThrow(
                        () -> new IllegalStateException("Task list not found!")
                );
        existingTaskList.setTitle(taskList.getTitle());
        existingTaskList.setDescription(taskList.getDescription());
        existingTaskList.setUpdated(LocalDateTime.now());

        return taskListRepository.save(existingTaskList);

    }

    @Override
    public void deleteTaskList(UUID taskListId) {
        taskListRepository.deleteById(taskListId);
    }
}
