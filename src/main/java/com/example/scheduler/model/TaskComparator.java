package com.example.scheduler.model;

import java.util.Comparator;

/**
 * Comparator for tasks: Priority (desc) → Deadline (asc) → Title (asc).
 * Higher priority comes first, earlier deadline comes first.
 */
public class TaskComparator implements Comparator<Task> {

    @Override
    public int compare(Task t1, Task t2) {
        // 1. Compare by priority (higher priority first)
        int priorityCompare = Integer.compare(t2.getPriority().getLevel(), t1.getPriority().getLevel());
        if (priorityCompare != 0) {
            return priorityCompare;
        }

        // 2. Compare by deadline (earlier deadline first)
        if (t1.getDeadline() != null && t2.getDeadline() != null) {
            int deadlineCompare = t1.getDeadline().compareTo(t2.getDeadline());
            if (deadlineCompare != 0) {
                return deadlineCompare;
            }
        } else if (t1.getDeadline() == null && t2.getDeadline() != null) {
            return 1; // Tasks with deadline come first
        } else if (t1.getDeadline() != null && t2.getDeadline() == null) {
            return -1;
        }

        // 3. Compare by title (alphabetical)
        return t1.getTitle().compareToIgnoreCase(t2.getTitle());
    }
}
