package csc207.g2.usecase.search;

import java.util.Comparator;

/** Heaviest first, then by title. */
public class SortByWeight implements SortStrategy {
    @Override
    public Comparator<SearchableTask> comparator() {
        return Comparator.comparingDouble(SearchableTask::weightPercent).reversed()
                .thenComparing(new SortByName().comparator());
    }
}
