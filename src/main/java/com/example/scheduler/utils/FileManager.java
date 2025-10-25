package com.example.scheduler.utils;

import com.example.scheduler.model.Task;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles file operations for task persistence.
 */
public class FileManager {
    
    private static final Logger logger = LoggerFactory.getLogger(FileManager.class);
    private static final String DATA_DIR = "data";
    private static final String TASKS_FILE = "tasks.json";
    
    private final Path dataPath;
    private final JsonUtil jsonUtil;

    public FileManager() {
        this.jsonUtil = new JsonUtil();
        this.dataPath = Paths.get(DATA_DIR, TASKS_FILE);
        initializeDataDirectory();
    }

    /**
     * Initialize data directory if it doesn't exist.
     */
    private void initializeDataDirectory() {
        try {
            Path dir = Paths.get(DATA_DIR);
            if (!Files.exists(dir)) {
                Files.createDirectories(dir);
                logger.info("Created data directory: {}", dir.toAbsolutePath());
            }
            
            // Create sample tasks if file doesn't exist
            if (!Files.exists(dataPath)) {
                createSampleTasks();
            }
        } catch (IOException e) {
            logger.error("Error initializing data directory", e);
        }
    }

    /**
     * Save tasks to JSON file.
     */
    public void saveTasks(List<Task> tasks) {
        try {
            String json = jsonUtil.toJson(tasks);
            Files.writeString(dataPath, json);
            logger.info("Saved {} tasks to file", tasks.size());
        } catch (IOException e) {
            logger.error("Error saving tasks", e);
            throw new RuntimeException("Failed to save tasks: " + e.getMessage());
        }
    }

    /**
     * Load tasks from JSON file.
     */
    public List<Task> loadTasks() {
        try {
            if (!Files.exists(dataPath)) {
                logger.info("Tasks file not found, returning empty list");
                return new ArrayList<>();
            }
            
            String json = Files.readString(dataPath);
            List<Task> tasks = jsonUtil.fromJson(json);
            logger.info("Loaded {} tasks from file", tasks.size());
            return tasks;
            
        } catch (IOException e) {
            logger.error("Error loading tasks", e);
            return new ArrayList<>();
        }
    }

    /**
     * Create sample tasks for first-time users.
     */
    private void createSampleTasks() {
        try {
            InputStream sampleStream = getClass().getResourceAsStream("/sample-tasks.json");
            if (sampleStream != null) {
                String sampleJson = new String(sampleStream.readAllBytes());
                Files.writeString(dataPath, sampleJson);
                logger.info("Created sample tasks file");
            }
        } catch (IOException e) {
            logger.error("Error creating sample tasks", e);
        }
    }

    /**
     * Backup current tasks file.
     */
    public void backupTasks() {
        try {
            if (Files.exists(dataPath)) {
                Path backupPath = Paths.get(DATA_DIR, "tasks_backup.json");
                Files.copy(dataPath, backupPath);
                logger.info("Tasks backed up to: {}", backupPath.toAbsolutePath());
            }
        } catch (IOException e) {
            logger.error("Error backing up tasks", e);
        }
    }
}
