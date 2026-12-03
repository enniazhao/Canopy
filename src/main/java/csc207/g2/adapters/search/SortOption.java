package csc207.g2.adapters.search;

import csc207.g2.usecase.search.SortKey;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** The sort choices shown in the task list. */
@RequiredArgsConstructor
public enum SortOption {
    DUE_DATE("Due Date", SortKey.DUE_DATE),
    WEIGHT("Weight", SortKey.WEIGHT),
    NAME("Name", SortKey.NAME),
    PRIORITY("Priority (Recommended)", SortKey.PRIORITY);

    private final String label;
    @Getter
    private final SortKey sortKey;

    @Override
    public String toString() {
        return label;
    }

}