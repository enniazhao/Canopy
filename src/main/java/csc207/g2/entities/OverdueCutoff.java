package csc207.g2.entities;

import java.time.LocalDateTime;

/**
 * How far in the past an unfinished task may be overdue before it is hidden from overdue and to-do views.
 */
public enum OverdueCutoff {
    ONE_WEEK,
    TWO_WEEKS,
    ONE_MONTH,
    THREE_MONTHS,
    NEVER;

    public static final OverdueCutoff DEFAULT = ONE_MONTH;

    /**
     * Returns whether an unfinished task due at {@code dueAt} is older than this cutoff at {@code now}.
     */
    public boolean isHidden(LocalDateTime dueAt, LocalDateTime now) {
        if (dueAt == null || this == NEVER) {
            return false;
        }
        return dueAt.isBefore(earliestIncluded(now));
    }

    /**
     * Returns the earliest due date still shown as overdue at {@code now}, or null when no cutoff applies.
     */
    public LocalDateTime earliestIncluded(LocalDateTime now) {
        return switch (this) {
            case ONE_WEEK -> now.minusWeeks(1);
            case TWO_WEEKS -> now.minusWeeks(2);
            case ONE_MONTH -> now.minusMonths(1);
            case THREE_MONTHS -> now.minusMonths(3);
            case NEVER -> null;
        };
    }
}
