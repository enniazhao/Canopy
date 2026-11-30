package csc207.g2.adapters.settings;

import csc207.g2.usecase.settings.OverdueLimit;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;

/** The overdue-hiding choices shown in Settings. */
@RequiredArgsConstructor
public enum OverdueCutoffOption {
    ONE_WEEK("1 week", OverdueLimit.ONE_WEEK),
    TWO_WEEKS("2 weeks", OverdueLimit.TWO_WEEKS),
    ONE_MONTH("1 month", OverdueLimit.ONE_MONTH),
    THREE_MONTHS("3 months", OverdueLimit.THREE_MONTHS),
    NEVER("Never (show all)", OverdueLimit.NEVER);

    public static final OverdueCutoffOption DEFAULT = ONE_MONTH;

    private final String label;
    @Getter
    private final OverdueLimit limit;

    public boolean isHidden(LocalDateTime dueAt, LocalDateTime now) {
        return limit.isHidden(dueAt, now);
    }

    public static OverdueCutoffOption fromLimit(OverdueLimit limit) {
        if (limit == null) {
            return DEFAULT;
        }
        for (OverdueCutoffOption option : values()) {
            if (option.limit == limit) {
                return option;
            }
        }
        return DEFAULT;
    }

    @Override
    public String toString() {
        return label;
    }
}
