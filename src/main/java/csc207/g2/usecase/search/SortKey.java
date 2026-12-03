package csc207.g2.usecase.search;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** The orderings a user can choose. */
@Getter
@RequiredArgsConstructor
public enum SortKey {
    DUE_DATE(new SortByDueDate()),
    WEIGHT(new SortByWeight()),
    NAME(new SortByName()),
    PRIORITY(new SortByPriority());

    private final SortStrategy strategy;
}
