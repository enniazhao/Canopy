package csc207.g2.usecase.search;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Comparator;

/**
 * Smart Priority: the tasks to work on next come first.
 *
 * <p>score = 0.6 * urgency + 0.4 * impact, each between 0 and 1.
 * <ul>
 *   <li>urgency: 1.0 when overdue; otherwise 1 / (1 + daysUntilDue / 7), so due today is about 1.0, due in a
 *       week is 0.5 and due in a month is about 0.2; 0 when there is no due date.</li>
 *   <li>impact: the assignment group's weight as a fraction of 100% (0 for custom tasks).</li>
 * </ul>
 * Finished tasks (checked off, submitted or graded) always go last. Ties are broken by due date, then title.
 */
public class SortByPriority implements SortStrategy {

    static final double URGENCY_WEIGHT = 0.6;
    static final double IMPACT_WEIGHT = 0.4;
    private static final double DAYS_FOR_HALF_URGENCY = 7.0;

    private final Clock clock;

    public SortByPriority() {
        this(Clock.systemDefaultZone());
    }

    /** Tests pass a fixed clock so scores don't change with the date. */
    public SortByPriority(Clock clock) {
        this.clock = clock;
    }

    @Override
    public Comparator<SearchableTask> comparator() {
        // Read the clock once per sort, so every task is scored against the same moment.
        LocalDateTime now = LocalDateTime.now(clock);
        return Comparator
                .comparing((SearchableTask task) -> isFinished(task))
                .thenComparing((SearchableTask task) -> score(task, now), Comparator.reverseOrder())
                .thenComparing(SearchableTask::dueAt, Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(SearchableTask::title, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER));
    }

    /** The task's priority score between 0 and 1: higher means work on it sooner. */
    public double score(SearchableTask task, LocalDateTime now) {
        return URGENCY_WEIGHT * urgency(task, now) + IMPACT_WEIGHT * impact(task);
    }

    static double urgency(SearchableTask task, LocalDateTime now) {
        if (task.dueAt() == null) {
            return 0.0;
        }
        if (task.dueAt().isBefore(now)) {
            return 1.0;
        }
        double days = Duration.between(now, task.dueAt()).toMinutes() / (24.0 * 60.0);
        return 1.0 / (1.0 + days / DAYS_FOR_HALF_URGENCY);
    }

    static double impact(SearchableTask task) {
        return Math.max(0.0, Math.min(task.weightPercent(), 100.0)) / 100.0;
    }

    private static boolean isFinished(SearchableTask task) {
        return task.completed() || task.submitted() || task.graded();
    }
}