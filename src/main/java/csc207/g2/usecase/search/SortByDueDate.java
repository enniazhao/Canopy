package csc207.g2.usecase.search;

import java.util.Comparator;

/** Earliest deadline first; tasks without one go last. */
public class SortByDueDate implements SortStrategy {
    @Override
    public Comparator<SearchableTask> comparator() {
        return Comparator.comparing(SearchableTask::dueAt, Comparator.nullsLast(Comparator.naturalOrder()));
    }
}
