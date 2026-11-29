package csc207.g2.usecase.search;

import java.util.Comparator;

/** Alphabetical by title, ignoring case. */
public class SortByName implements SortStrategy {
    @Override
    public Comparator<SearchableTask> comparator() {
        return Comparator.comparing(SearchableTask::title, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER));
    }
}
