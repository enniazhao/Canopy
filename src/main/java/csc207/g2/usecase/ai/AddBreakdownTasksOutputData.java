package csc207.g2.usecase.ai;

import csc207.g2.usecase.tasks.CustomTaskData;

import java.util.List;

/** Output payload containing the newly saved custom tasks created from an AI breakdown. */
public record AddBreakdownTasksOutputData(List<CustomTaskData> addedTasks) {

    public AddBreakdownTasksOutputData {
        addedTasks = addedTasks == null ? List.of() : List.copyOf(addedTasks);
    }
}
