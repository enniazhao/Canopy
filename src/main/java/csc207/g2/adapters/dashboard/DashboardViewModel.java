package csc207.g2.adapters.dashboard;

import csc207.g2.entities.TaskFilter.Kind;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.List;
import java.util.Map;

public class DashboardViewModel {

    public static final String STATE_CHANGED = "state";
    public static final String ERROR_CHANGED = "error";

    private final PropertyChangeSupport support = new PropertyChangeSupport(this);

    private List<String> courses = List.of();
    private Map<Kind, Integer> counts = Map.of();
    private boolean syncing = false;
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

    public List<String> getCourses() {
        return courses;
    }

    public Map<Kind, Integer> getCounts() {
        return counts;
    }

    public boolean isSyncing() {
        return syncing;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }
}