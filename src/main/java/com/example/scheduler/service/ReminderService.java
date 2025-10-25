package com.example.scheduler.service;

import com.example.scheduler.model.Task;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

/**
 * Service for scheduling task reminders.
 * Uses ScheduledExecutorService for efficient scheduling.
 */
public class ReminderService {
    
    private static final Logger logger = LoggerFactory.getLogger(ReminderService.class);
    
    private final ScheduledExecutorService scheduler;
    private final Map<String, ScheduledFuture<?>> scheduledReminders;
    
    // Reminder intervals (minutes before deadline)
    private static final long[] REMINDER_INTERVALS = {60, 30, 10, 5}; // 1 hour, 30 min, 10 min, 5 min

    public ReminderService() {
        this.scheduler = Executors.newScheduledThreadPool(2);
        this.scheduledReminders = new ConcurrentHashMap<>();
    }

    /**
     * Schedule reminders for a task.
     */
    public void scheduleReminder(Task task) {
        if (task.getDeadline() == null || task.isCompleted()) {
            return;
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime deadline = task.getDeadline();

        // Schedule multiple reminders
        for (long minutesBefore : REMINDER_INTERVALS) {
            LocalDateTime reminderTime = deadline.minusMinutes(minutesBefore);
            
            if (reminderTime.isAfter(now)) {
                long delay = Duration.between(now, reminderTime).toMillis();
                
                ScheduledFuture<?> future = scheduler.schedule(
                    () -> showReminder(task, minutesBefore),
                    delay,
                    TimeUnit.MILLISECONDS
                );
                
                String key = task.getId() + "-" + minutesBefore;
                scheduledReminders.put(key, future);
                
                logger.info("Scheduled reminder for task '{}' at {} minutes before deadline", 
                           task.getTitle(), minutesBefore);
            }
        }

        // Schedule final reminder at deadline
        if (deadline.isAfter(now)) {
            long delay = Duration.between(now, deadline).toMillis();
            ScheduledFuture<?> future = scheduler.schedule(
                () -> showDeadlineAlert(task),
                delay,
                TimeUnit.MILLISECONDS
            );
            
            scheduledReminders.put(task.getId() + "-deadline", future);
        }
    }

    /**
     * Cancel all reminders for a task.
     */
    public void cancelReminder(String taskId) {
        scheduledReminders.entrySet().removeIf(entry -> {
            if (entry.getKey().startsWith(taskId)) {
                entry.getValue().cancel(false);
                logger.info("Cancelled reminder for task ID: {}", taskId);
                return true;
            }
            return false;
        });
    }

    /**
     * Show reminder notification.
     */
    private void showReminder(Task task, long minutesBefore) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Task Reminder");
            alert.setHeaderText(String.format("Task due in %d minutes!", minutesBefore));
            alert.setContentText(String.format(
                "Task: %s\nPriority: %s\nDeadline: %s",
                task.getTitle(),
                task.getPriority(),
                task.getFormattedDeadline()
            ));
            alert.show();
            
            logger.info("Reminder shown for task: {}", task.getTitle());
        });
    }

    /**
     * Show deadline alert.
     */
    private void showDeadlineAlert(Task task) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Task Deadline Reached!");
            alert.setHeaderText("A task has reached its deadline!");
            alert.setContentText(String.format(
                "Task: %s\nPriority: %s\nDeadline: %s",
                task.getTitle(),
                task.getPriority(),
                task.getFormattedDeadline()
            ));
            alert.show();
            
            logger.warn("Deadline reached for task: {}", task.getTitle());
        });
    }

    /**
     * Shutdown scheduler.
     */
    public void shutdown() {
        scheduler.shutdown();
        try {
            if (!scheduler.awaitTermination(5, TimeUnit.SECONDS)) {
                scheduler.shutdownNow();
            }
        } catch (InterruptedException e) {
            scheduler.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
