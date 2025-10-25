package com.example.scheduler.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

/**
 * Task model representing a single task with priority and deadline.
 */
public class Task {
    
    private String id;
    private String title;
    private String description;
    private Priority priority;
    private LocalDateTime deadline;
    private boolean completed;
    
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    // Constructors
    public Task() {
        this.id = generateId();
        this.completed = false;
    }

    public Task(String title, String description, Priority priority, LocalDateTime deadline) {
        this();
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.deadline = deadline;
    }

    // Generate unique ID
    private String generateId() {
        return "TASK-" + System.currentTimeMillis() + "-" + (int)(Math.random() * 1000);
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Priority getPriority() {
        return priority;
    }

    public void setPriority(Priority priority) {
        this.priority = priority;
    }

    public LocalDateTime getDeadline() {
        return deadline;
    }

    public void setDeadline(LocalDateTime deadline) {
        this.deadline = deadline;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    // Utility methods
    public String getFormattedDeadline() {
        return deadline != null ? deadline.format(FORMATTER) : "No deadline";
    }

    public boolean isOverdue() {
        return deadline != null && LocalDateTime.now().isAfter(deadline) && !completed;
    }

    public boolean isDueToday() {
        if (deadline == null) return false;
        LocalDateTime now = LocalDateTime.now();
        return deadline.toLocalDate().equals(now.toLocalDate());
    }

    public boolean isDueSoon() {
        if (deadline == null) return false;
        LocalDateTime now = LocalDateTime.now();
        return deadline.isAfter(now) && deadline.isBefore(now.plusHours(24));
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Task task = (Task) o;
        return Objects.equals(id, task.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return String.format("Task{id='%s', title='%s', priority=%s, deadline=%s, completed=%s}",
                id, title, priority, getFormattedDeadline(), completed);
    }
}
