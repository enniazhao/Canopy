package csc207.g2.adapters.dashboard;

import csc207.g2.adapters.coursesummary.CourseCardData;
import csc207.g2.adapters.coursesummary.CourseOutline;
import csc207.g2.adapters.settings.OverdueCutoffOption;
import csc207.g2.adapters.tasks.TaskRowData;
import csc207.g2.adapters.dashboard.TaskFilter.Kind;
import lombok.Getter;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.List;
import java.util.Map;
import java.time.LocalDateTime;

public class DashboardViewModel {

    public static final String STATE_CHANGED = "state";
    public static final String ERROR_CHANGED = "error";
    public static final String SUMMARY_CHANGED = "summary";
    public static final String SYNCED_CHANGED = "synced";

    private final PropertyChangeSupport support = new PropertyChangeSupport(this);

    @Getter
    private List<String> courses = List.of();
    @Getter
    private List<TaskRowData> taskRows = List.of();
    @Getter
    private Map<String, Integer> courseIds = Map.of();
    /** The section each course belongs in until the user moves it, worked out from its Canvas term. */
    @Getter
    private Map<String, CourseGroup> defaultGroups = Map.of();
    @Getter
    private List<CourseOutline> courseOutlines = List.of();
    @Getter
    private Map<Kind, Integer> counts = Map.of();
    @Getter
    private List<CourseCardData> courseCards = List.of();
    @Getter
    private boolean syncing = false;
    @Getter
    private String errorMessage;
    @Getter
    private OverdueCutoffOption overdueCutoff = OverdueCutoffOption.DEFAULT;
    @Getter
    private LocalDateTime lastSynced;

    public void setOverdueCutoff(OverdueCutoffOption overdueCutoff) {
        this.overdueCutoff = overdueCutoff != null ? overdueCutoff : OverdueCutoffOption.DEFAULT;
        support.firePropertyChange(STATE_CHANGED, null, this);
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
        support.firePropertyChange(ERROR_CHANGED, null, errorMessage);
    }

    public void setSyncing(boolean syncing) {
        boolean old = this.syncing;
        this.syncing = syncing;
        support.firePropertyChange(STATE_CHANGED, old, syncing);
    }

    public void setLastSynced(LocalDateTime lastSynced) {
        this.lastSynced = lastSynced;
        support.firePropertyChange(SYNCED_CHANGED, null, lastSynced);
    }

    /**
     * Updates the list of synced courses and their ID mapping.
     *
     * @param courseIds the same courses, from course code to id
     */
    public void setCourses(List<String> courses, Map<String, Integer> courseIds) {
        setCourses(courses, courseIds, Map.of());
    }

    /**
     * Updates the list of synced courses, their ID mapping and the section each one starts out in.
     *
     * @param courseIds     the same courses, from course code to id
     * @param defaultGroups the section each course is listed under unless the user has moved it
     */
    public void setCourses(List<String> courses, Map<String, Integer> courseIds,
                           Map<String, CourseGroup> defaultGroups) {
        this.courses = courses;
        this.courseIds = courseIds;
        this.defaultGroups = Map.copyOf(defaultGroups);
        support.firePropertyChange(STATE_CHANGED, null, this);
    }

    public void setCourseOutlines(List<CourseOutline> courseOutlines) {
        this.courseOutlines = courseOutlines;
        support.firePropertyChange(STATE_CHANGED, null, this);
    }

    /** Sets the sidebar counts and course cards worked out from the current tasks. */
    public void setSummary(Map<Kind, Integer> counts, List<CourseCardData> courseCards) {
        this.counts = counts;
        this.courseCards = courseCards;
        support.firePropertyChange(SUMMARY_CHANGED, null, this);
    }

    public void setTaskRows(List<TaskRowData> taskRows) {
        this.taskRows = taskRows;
        support.firePropertyChange(STATE_CHANGED, null, this);
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }
}