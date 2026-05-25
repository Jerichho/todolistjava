package com.example.todolist;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TaskServiceTest {

    @TempDir
    Path tempDir;

    private TaskService taskService;

    @BeforeEach
    void setUp() {
        Path taskFile = tempDir.resolve("tasks.json");
        TaskRepository taskRepository = new TaskRepository(taskFile.toString(), new ObjectMapper());
        taskService = new TaskService(taskRepository);
    }

    @Test
    void addTaskCreatesNewTask() {
        Task task = taskService.addTask("Finish assignment", "school");

        assertEquals(1, task.getId());
        assertEquals("Finish assignment", task.getDescription());
        assertEquals("school", task.getCategory());
        assertEquals(1, taskService.listTasks().size());
    }

    @Test
    void removeTaskDeletesExistingTask() {
        taskService.addTask("Task to remove", "testing");

        boolean removed = taskService.removeTask(1);

        assertTrue(removed);
        assertTrue(taskService.listTasks().isEmpty());
    }

    @Test
    void removeMissingTaskReturnsFalse() {
        taskService.addTask("Existing task", "testing");

        boolean removed = taskService.removeTask(99);

        assertFalse(removed);
        assertEquals(1, taskService.listTasks().size());
    }

    @Test
    void listTasksByCategoryReturnsOnlyMatchingTasks() {
        taskService.addTask("Write code", "devops");
        taskService.addTask("Buy groceries", "personal");
        taskService.addTask("Write tests", "devops");

        List<Task> devopsTasks = taskService.listTasksByCategory("devops");

        assertEquals(2, devopsTasks.size());
        assertTrue(devopsTasks.stream().allMatch(task -> task.getCategory().equals("devops")));
    }

    @Test
    void tasksPersistToFile() {
        taskService.addTask("Persist this task", "storage");

        List<Task> tasks = taskService.listTasks();

        assertEquals(1, tasks.size());
        assertEquals("Persist this task", tasks.get(0).getDescription());
        assertEquals("storage", tasks.get(0).getCategory());
    }
}
