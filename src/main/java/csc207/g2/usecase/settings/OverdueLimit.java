package csc207.g2.usecase.settings;

import csc207.g2.entities.OverdueCutoff;

import java.time.LocalDateTime;

/**
 * Use-case representation of the overdue cutoff setting so adapters and views do not depend on entities.
 */
public enum OverdueLimit {
    ONE_WEEK(OverdueCutoff.ONE_WEEK),
    TWO_WEEKS(OverdueCutoff.TWO_WEEKS),
    ONE_MONTH(OverdueCutoff.ONE_MONTH),
    THREE_MONTHS(OverdueCutoff.THREE_MONTHS),
    NEVER(OverdueCutoff.NEVER);

    public static final OverdueLimit DEFAULT = ONE_MONTH;

    private final OverdueCutoff cutoff;

    OverdueLimit(OverdueCutoff cutoff) {
        this.cutoff = cutoff;
    }

    public OverdueCutoff toEntity() {
        return cutoff;
    }

    public static OverdueLimit fromEntity(OverdueCutoff cutoff) {
        if (cutoff == null) {
            return DEFAULT;
        }
        return switch (cutoff) {
            case ONE_WEEK -> ONE_WEEK;
            case TWO_WEEKS -> TWO_WEEKS;
            case ONE_MONTH -> ONE_MONTH;
            case THREE_MONTHS -> THREE_MONTHS;
            case NEVER -> NEVER;
        };
    }

    public boolean isHidden(LocalDateTime dueAt, LocalDateTime now) {
        return cutoff.isHidden(dueAt, now);
    }
}
