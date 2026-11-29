package csc207.g2.adapters.tasks;

import csc207.g2.adapters.ViewModel;

/** ViewModel for the add-task form. The state is the latest error message, or null. */
public class AddTaskViewModel extends ViewModel<String> {

    public AddTaskViewModel() {
        super("addTask");
    }
}
