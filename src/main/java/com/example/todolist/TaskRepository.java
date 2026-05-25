package com.example.todolist;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

@Repository
public class TaskRepository {

    private final Path taskFilePath;
    private final ObjectMapper objectMapper;

    public TaskRepository(@Value("${task.file.path:data/tasks.json}") String taskFilePath,
                          ObjectMapper objectMapper) {
        this.taskFilePath = Path.of(taskFilePath);
        this.objectMapper = objectMapper;
    }

    public List<Task> findAll() {
        try {
            if (!Files.exists(taskFilePath)) {
                return new ArrayList<>();
            }

            return objectMapper.readValue(
                    taskFilePath.toFile(),
                    new TypeReference<List<Task>>() {}
            );
        } catch (IOException exception) {
            throw new RuntimeException("Unable to read tasks file.", exception);
        }
    }

    public void saveAll(List<Task> tasks) {
        try {
            Path parent = taskFilePath.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }

            objectMapper.writerWithDefaultPrettyPrinter().writeValue(taskFilePath.toFile(), tasks);
        } catch (IOException exception) {
            throw new RuntimeException("Unable to save tasks file.", exception);
        }
    }
}
