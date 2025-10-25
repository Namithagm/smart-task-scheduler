package com.example.scheduler.model;

/**
 * Priority levels for tasks.
 * Higher priority = more urgent.
 */
public enum Priority {
    LOW(1, "Low"),
    MEDIUM(2, "Medium"),
    HIGH(3, "High"),
    URGENT(4, "Urgent");

    private final int level;
    private final String displayName;

    Priority(int level, String displayName) {
        this.level = level;
        this.displayName = displayName;
    }

    public int getLevel() {
        return level;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }

    /**
     * Get Priority from display name (case-insensitive).
     */
    public static Priority fromString(String text) {
        for (Priority p : Priority.values()) {
            if (p.displayName.equalsIgnoreCase(text)) {
                return p;
            }
        }
        return MEDIUM; // default
    }
}
