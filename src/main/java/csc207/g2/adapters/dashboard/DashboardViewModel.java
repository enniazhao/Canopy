package csc207.g2.adapters.dashboard;

import csc207.g2.adapters.tasks.TaskRowData;
import csc207.g2.entities.Assignment;
import csc207.g2.entities.TaskFilter.Kind;
import lombok.Getter;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.List;
import java.util.Map;

public class DashboardViewModel {

    public static final String STATE_CHANGED = "state";
    public static final String ERROR_CHANGED = "error";

    private final PropertyChangeSupport support = new PropertyChangeSupport(this);

    @Getter
    private List<String> courses = List.of();
    @Getter
    private List<TaskRowData> taskRows = List.of();
    @Getter
    private Map<Kind, Integer> counts = Map.of();
    @Getter
    private boolean syncing = false;
    @Getter
    private String errorMessage;

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
        support.firePropertyChange(ERROR_CHANGED, null, errorMessage);
    }

    public void setSyncing(boolean syncing) {
        boolean old = this.syncing;
        this.syncing = syncing;
        support.firePropertyChange(STATE_CHANGED, old, syncing);
    }

    public void setCoursesAndCounts(List<String> courses, Map<Kind, Integer> counts) {
        this.courses = courses;
        this.counts = counts;
        support.firePropertyChange(STATE_CHANGED, null, this);
    }

    public void setTaskRows(List<TaskRowData> taskRows){
        this.taskRows = taskRows;
        support.firePropertyChange(STATE_CHANGED, null, this);
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }
}