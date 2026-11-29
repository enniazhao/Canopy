package csc207.g2.adapters.search;

import csc207.g2.adapters.ViewModel;

import java.util.List;

/** ViewModel for the visible part of the task list. */
public class TaskListViewModel extends ViewModel<TaskListState> {

    public TaskListViewModel() {
        super("taskList");
        setState(new TaskListState("", List.of()));
    }
}
