package csc207.g2.adapters;

import lombok.Getter;
import lombok.Setter;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

/**
 * Base ViewModel using {@link PropertyChangeSupport} (Observer pattern) to notify views of state changes.
 *
 * @param <T> the state type managed by this ViewModel
 */
public class ViewModel<T> {

    @Getter private final String viewName;
    private final PropertyChangeSupport support = new PropertyChangeSupport(this);
    @Getter
    @Setter
    private T state;

    public ViewModel(String viewName) {
        this.viewName = viewName;
    }

    public void firePropertyChange() {
        firePropertyChange("state");
    }

    public void firePropertyChange(String propertyName) {
        support.firePropertyChange(propertyName, null, this.state);
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }

    public void removePropertyChangeListener(PropertyChangeListener listener) {
        support.removePropertyChangeListener(listener);
    }
}
