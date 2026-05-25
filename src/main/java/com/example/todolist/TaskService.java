package com.example.todolist;

import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
public class TaskService {

    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    public Task addTask(String description, String category) {
        validateInput(description, category);

        List<Task> tasks = taskRepository.findAll();
        int nextId = getNextId(tasks);

        Task task = new Task(nextId, description.trim(), category.trim().toLowerCase());
        tasks.add(task);
        taskRepository.saveAll(tasks);

        return task;
    }

    public boolean removeTask(int id) {
        List<Task> tasks = taskRepository.findAll();
        boolean removed = tasks.removeIf(task -> task.getId() == id);

        if (removed) {
            taskRepository.saveAll(tasks);
        }

        return removed;
    }

    public List<Task> listTasks() {
        return taskRepository.findAll();
    }

    public List<Task> listTasksByCategory(String category) {
        if (category == null || category.trim().isEmpty()) {
            throw new IllegalArgumentException("Category cannot be empty.");
        }

        return taskRepository.findAll()
                .stream()
                .filter(task -> task.getCategory().equalsIgnoreCase(category.trim()))
                .toList();
    }

    private int getNextId(List<Task> tasks) {
        return tasks.stream()
                .map(Task::getId)
                .max(Comparator.naturalOrder())
                .orElse(0) + 1;
    }

    private void validateInput(String description, String category) {
        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Task description cannot be empty.");
        }

        if (category == null || category.trim().isEmpty()) {
            throw new IllegalArgumentException("Category cannot be empty.");
        }
    }
}
