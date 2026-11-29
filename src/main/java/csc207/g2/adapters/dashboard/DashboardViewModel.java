package csc207.g2.adapters.dashboard;

import csc207.g2.adapters.coursesummary.CourseCardData;
import csc207.g2.adapters.coursesummary.CourseCards;
import csc207.g2.adapters.coursesummary.CourseOutline;
import csc207.g2.adapters.tasks.TaskRowData;
import csc207.g2.entities.TaskFilter.Kind;
import lombok.Getter;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.time.LocalDateTime;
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
    private Map<String, Integer> courseIds = Map.of();
    private List<CourseOutline> courseOutlines = List.of();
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

    /** @param courseIds the same courses, from course code to id */
    public void setCourses(List<String> courses, Map<String, Integer> courseIds) {
        this.courses = courses;
        this.courseIds = courseIds;
        support.firePropertyChange(STATE_CHANGED, null, this);
    }

    /** Counts of the current tasks, as of now. */
    public Map<Kind, Integer> getCounts() {
        return TaskCounts.of(taskRows, LocalDateTime.now());
    }

    public void setCourseOutlines(List<CourseOutline> courseOutlines) {
        this.courseOutlines = courseOutlines;
        support.firePropertyChange(STATE_CHANGED, null, this);
    }

    /** Course summary cards, reflecting which tasks are currently checked off. */
    public List<CourseCardData> getCourseCards() {
        return CourseCards.of(courseOutlines, taskRows);
    }

    public void setTaskRows(List<TaskRowData> taskRows){
        this.taskRows = taskRows;
        support.firePropertyChange(STATE_CHANGED, null, this);
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }
}