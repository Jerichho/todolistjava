package com.example.todolist;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.List;

@SpringBootApplication
public class TodoListApplication implements CommandLineRunner {

    private final TaskService taskService;

    public TodoListApplication(TaskService taskService) {
        this.taskService = taskService;
    }

    public static void main(String[] args) {
        SpringApplication.run(TodoListApplication.class, args);
    }

    @Override
    public void run(String... args) {
        if (args.length == 0) {
            printHelp();
            return;
        }

        String command = args[0].toLowerCase();

        try {
            switch (command) {
                case "add" -> handleAdd(args);
                case "remove" -> handleRemove(args);
                case "list" -> handleList(args);
                default -> printHelp();
            }
        } catch (IllegalArgumentException exception) {
            System.out.println("Error: " + exception.getMessage());
            printHelp();
        }
    }

    private void handleAdd(String[] args) {
        if (args.length < 4 || !args[2].equalsIgnoreCase("--category")) {
            throw new IllegalArgumentException("Usage: add \"Task description\" --category categoryName");
        }

        String description = args[1];
        String category = args[3];

        Task task = taskService.addTask(description, category);
        System.out.printf("Added task %d: [%s] %s%n", task.getId(), task.getCategory(), task.getDescription());
    }

    private void handleRemove(String[] args) {
        if (args.length < 2) {
            throw new IllegalArgumentException("Usage: remove taskId");
        }

        int id = Integer.parseInt(args[1]);
        boolean removed = taskService.removeTask(id);

        if (removed) {
            System.out.printf("Removed task %d.%n", id);
        } else {
            System.out.printf("Task %d was not found.%n", id);
        }
    }

    private void handleList(String[] args) {
        List<Task> tasks;

        if (args.length == 3 && args[1].equalsIgnoreCase("--category")) {
            tasks = taskService.listTasksByCategory(args[2]);
        } else {
            tasks = taskService.listTasks();
        }

        if (tasks.isEmpty()) {
            System.out.println("No tasks found.");
            return;
        }

        for (Task task : tasks) {
            System.out.printf("%d. [%s] %s%n", task.getId(), task.getCategory(), task.getDescription());
        }
    }

    private void printHelp() {
        System.out.println("Todo List Application");
        System.out.println();
        System.out.println("Commands:");
        System.out.println("  add \"Task description\" --category categoryName");
        System.out.println("  remove taskId");
        System.out.println("  list");
        System.out.println("  list --category categoryName");
    }
}
