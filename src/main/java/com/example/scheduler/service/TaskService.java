package com.example.scheduler.service;

import com.example.scheduler.model.Priority;
import com.example.scheduler.model.Task;
import com.example.scheduler.model.TaskComparator;
import com.example.scheduler.utils.FileManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.PriorityQueue;
import java.util.stream.Collectors;

/**
 * Service layer for task management.
 * Uses PriorityQueue for automatic sorting.
 */
public class TaskService {
    
    private static final Logger logger = LoggerFactory.getLogger(TaskService.class);
    
    private PriorityQueue<Task> taskQueue;
    private List<Task> allTasks; // For quick access and filtering
    private FileManager fileManager;
    private ReminderService reminderService;

    public TaskService() {
        this.taskQueue = new PriorityQueue<>(new TaskComparator());
        this.allTasks = new ArrayList<>();
        this.fileManager = new FileManager();
        this.reminderService = new ReminderService();
        loadTasks();
    }

    /**
     * Add a new task.
     */
    public void addTask(Task task) {
        if (task == null || task.getTitle() == null || task.getTitle().trim().isEmpty()) {
            throw new IllegalArgumentException("Task title cannot be empty");
        }
        
        allTasks.add(task);
        taskQueue.add(task);
        saveTasks();
        
        // Schedule reminder if deadline exists
        if (task.getDeadline() != null && !task.isCompleted()) {
            reminderService.scheduleReminder(task);
        }
        
        logger.info("Task added: {}", task.getTitle());
    }

    /**
     * Update an existing task.
     */
    public void updateTask(Task updatedTask) {
        Task existing = allTasks.stream()
                .filter(t -> t.getId().equals(updatedTask.getId()))
                .findFirst()
                .orElse(null);
        
        if (existing != null) {
            allTasks.remove(existing);
            taskQueue.remove(existing);
            
            allTasks.add(updatedTask);
            taskQueue.add(updatedTask);
            
            saveTasks();
            
            // Reschedule reminder
            reminderService.cancelReminder(updatedTask.getId());
            if (updatedTask.getDeadline() != null && !updatedTask.isCompleted()) {
                reminderService.scheduleReminder(updatedTask);
            }
            
            logger.info("Task updated: {}", updatedTask.getTitle());
        }
    }

    /**
     * Delete a task.
     */
    public void deleteTask(String taskId) {
        Task task = allTasks.stream()
                .filter(t -> t.getId().equals(taskId))
                .findFirst()
                .orElse(null);
        
        if (task != null) {
            allTasks.remove(task);
            taskQueue.remove(task);
            saveTasks();
            
            reminderService.cancelReminder(taskId);
            logger.info("Task deleted: {}", task.getTitle());
        }
    }

    /**
     * Get all tasks sorted by priority.
     */
    public List<Task> getAllTasks() {
        return new ArrayList<>(allTasks).stream()
                .sorted(new TaskComparator())
                .collect(Collectors.toList());
    }

    /**
     * Filter: Today's tasks.
     */
    public List<Task> getTodaysTasks() {
        return allTasks.stream()
                .filter(Task::isDueToday)
                .sorted(new TaskComparator())
                .collect(Collectors.toList());
    }

    /**
     * Filter: High priority tasks.
     */
    public List<Task> getHighPriorityTasks() {
        return allTasks.stream()
                .filter(t -> t.getPriority() == Priority.HIGH || t.getPriority() == Priority.URGENT)
                .sorted(new TaskComparator())
                .collect(Collectors.toList());
    }

    /**
     * Filter: Upcoming tasks (next 7 days).
     */
    public List<Task> getUpcomingTasks() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime weekLater = now.plusDays(7);
        
        return allTasks.stream()
                .filter(t -> t.getDeadline() != null)
                .filter(t -> t.getDeadline().isAfter(now) && t.getDeadline().isBefore(weekLater))
                .sorted(new TaskComparator())
                .collect(Collectors.toList());
    }

    /**
     * Filter: Overdue tasks.
     */
    public List<Task> getOverdueTasks() {
        return allTasks.stream()
                .filter(Task::isOverdue)
                .sorted(new TaskComparator())
                .collect(Collectors.toList());
    }

    /**
     * Filter: Completed tasks.
     */
    public List<Task> getCompletedTasks() {
        return allTasks.stream()
                .filter(Task::isCompleted)
                .sorted(new TaskComparator())
                .collect(Collectors.toList());
    }

    /**
     * Mark task as completed.
     */
    public void markTaskCompleted(String taskId, boolean completed) {
        Task task = allTasks.stream()
                .filter(t -> t.getId().equals(taskId))
                .findFirst()
                .orElse(null);
        
        if (task != null) {
            task.setCompleted(completed);
            saveTasks();
            
            if (completed) {
                reminderService.cancelReminder(taskId);
            } else if (task.getDeadline() != null) {
                reminderService.scheduleReminder(task);
            }
        }
    }

    /**
     * Save tasks to file.
     */
    private void saveTasks() {
        fileManager.saveTasks(allTasks);
    }

    /**
     * Load tasks from file.
     */
    private void loadTasks() {
        List<Task> loadedTasks = fileManager.loadTasks();
        allTasks.clear();
        taskQueue.clear();
        
        allTasks.addAll(loadedTasks);
        taskQueue.addAll(loadedTasks);
        
        // Schedule reminders for all non-completed tasks
        loadedTasks.stream()
                .filter(t -> !t.isCompleted() && t.getDeadline() != null)
                .forEach(reminderService::scheduleReminder);
        
        logger.info("Loaded {} tasks", loadedTasks.size());
    }

    /**
     * Get task statistics.
     */
    public String getStatistics() {
        int total = allTasks.size();
        int completed = (int) allTasks.stream().filter(Task::isCompleted).count();
        int overdue = (int) allTasks.stream().filter(Task::isOverdue).count();
        int dueToday = (int) allTasks.stream().filter(Task::isDueToday).count();
        
        return String.format("Total: %d | Completed: %d | Overdue: %d | Due Today: %d",
                total, completed, overdue, dueToday);
    }
}
