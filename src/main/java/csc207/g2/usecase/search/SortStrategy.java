package csc207.g2.usecase.search;

import java.util.Comparator;

/** One way of ordering tasks. */
public interface SortStrategy {
    Comparator<SearchableTask> comparator();
}
