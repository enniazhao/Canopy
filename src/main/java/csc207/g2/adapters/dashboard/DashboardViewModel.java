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
import java.util.Set;

public class DashboardViewModel {

    public static final String STATE_CHANGED = "state";
    public static final String ERROR_CHANGED = "error";
    public static final String SUMMARY_CHANGED = "summary";

    private final PropertyChangeSupport support = new PropertyChangeSupport(this);

    @Getter
    private List<String> courses = List.of();
    @Getter
    private List<TaskRowData> taskRows = List.of();
    @Getter
    private Map<String, Integer> courseIds = Map.of();
    /** Codes of the courses the user hid; the sidebar greys them out and lists them last. */
    @Getter
    private Set<String> hiddenCourses = Set.of();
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

    /**
     * @param courseIds     the same courses, from course code to id
     * @param hiddenCourses the codes of those courses the user hid
     */
    public void setCourses(List<String> courses, Map<String, Integer> courseIds, Set<String> hiddenCourses) {
        this.courses = courses;
        this.courseIds = courseIds;
        this.hiddenCourses = hiddenCourses;
        support.firePropertyChange(STATE_CHANGED, null, this);
    }

    public void setHiddenCourses(Set<String> hiddenCourses) {
        this.hiddenCourses = hiddenCourses;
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

    public void setTaskRows(List<TaskRowData> taskRows){
        this.taskRows = taskRows;
        support.firePropertyChange(STATE_CHANGED, null, this);
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }
}