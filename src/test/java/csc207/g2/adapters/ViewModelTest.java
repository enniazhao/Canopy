package csc207.g2.adapters;

import org.junit.jupiter.api.Test;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ViewModelTest {

    @Test
    void firesPropertyChangeEventsToRegisteredListeners() {
        ViewModel<String> viewModel = new ViewModel<>("login");
        List<PropertyChangeEvent> events = new ArrayList<>();
        PropertyChangeListener listener = events::add;

        viewModel.addPropertyChangeListener(listener);
        viewModel.setState("invalid token");
        viewModel.firePropertyChange();
        viewModel.firePropertyChange("error");

        viewModel.removePropertyChangeListener(listener);
        viewModel.setState("ignored");
        viewModel.firePropertyChange();

        assertEquals("login", viewModel.getViewName());
        assertEquals(2, events.size());
        assertEquals("state", events.get(0).getPropertyName());
        assertEquals("invalid token", events.get(0).getNewValue());
        assertEquals("error", events.get(1).getPropertyName());
        assertEquals("invalid token", events.get(1).getNewValue());
    }

    @Test
    void viewManagerModelNotifiesListenersOnActiveViewSwitch() {
        ViewManagerModel manager = new ViewManagerModel();
        List<String> activeViews = new ArrayList<>();

        manager.addPropertyChangeListener(evt -> activeViews.add((String) evt.getNewValue()));
        manager.setState("dashboard");
        manager.firePropertyChange();

        assertEquals("view", manager.getViewName());
        assertEquals("dashboard", manager.getState());
        assertEquals(List.of("dashboard"), activeViews);
    }
}
