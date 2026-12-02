package csc207.g2.framework.dashboard;

import csc207.g2.adapters.dashboard.TaskFilter;
import csc207.g2.adapters.dashboard.TaskFilter.Kind;
import org.junit.jupiter.api.Test;

import javax.swing.AbstractButton;
import javax.swing.JMenuItem;
import javax.swing.JToggleButton;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SidebarPanelTest {

    private final List<TaskFilter> filters = new ArrayList<>();
    private final List<String> hideRequests = new ArrayList<>();

    @Test
    void aHiddenCourseIsListedLastAndCantBeOpened() throws Exception {
        SidebarPanel sidebar = newSidebar();
        onUiThread(() -> sidebar.setCourses(List.of("CSC207", "MAT223"), Set.of("CSC207")));
        filters.clear();

        AbstractButton hidden = button(sidebar, "CSC207");
        onUiThread(() -> {
            hidden.doClick();
            sidebar.selectCourse("CSC207");
        });

        assertEquals(List.of("MAT223", "CSC207", "Personal Tasks"), courseList(sidebar));
        assertTrue(filters.isEmpty(), "clicking a hidden course opens nothing");
        assertFalse(hidden.isSelected());
    }

    @Test
    void aHiddenCourseCanStillBeShownFromItsRightClickMenu() throws Exception {
        SidebarPanel sidebar = newSidebar();
        onUiThread(() -> sidebar.setCourses(List.of("CSC207"), Set.of("CSC207")));

        AbstractButton hidden = button(sidebar, "CSC207");
        JMenuItem show = (JMenuItem) hidden.getComponentPopupMenu().getComponent(0);
        onUiThread(show::doClick);

        // Swing shows no right-click menu on a disabled button.
        assertTrue(hidden.isEnabled());
        assertEquals("Show Course", show.getText());
        assertEquals(List.of("CSC207 shown"), hideRequests);
    }

    @Test
    void hidingTheOpenCourseGoesBackToToDo() throws Exception {
        SidebarPanel sidebar = newSidebar();
        onUiThread(() -> sidebar.setCourses(List.of("CSC207", "MAT223"), Set.of()));
        onUiThread(button(sidebar, "CSC207")::doClick);

        onUiThread(() -> sidebar.setCourses(List.of("CSC207", "MAT223"), Set.of("CSC207")));

        assertEquals(TaskFilter.of(Kind.TODO), filters.get(filters.size() - 1));
        assertTrue(button(sidebar, "To Do").isSelected());
    }

    @Test
    void showingAnotherCourseKeepsTheOpenCourseOpen() throws Exception {
        SidebarPanel sidebar = newSidebar();
        onUiThread(() -> sidebar.setCourses(List.of("CSC207", "MAT223"), Set.of("CSC207")));
        onUiThread(button(sidebar, "MAT223")::doClick);
        filters.clear();

        onUiThread(() -> sidebar.setCourses(List.of("CSC207", "MAT223"), Set.of()));

        assertTrue(filters.isEmpty());
        assertTrue(button(sidebar, "MAT223").isSelected());
    }

    private SidebarPanel newSidebar() throws Exception {
        AtomicReference<SidebarPanel> sidebar = new AtomicReference<>();
        onUiThread(() -> sidebar.set(new SidebarPanel(filters::add, () -> { }, () -> { }, () -> { }, () -> { },
                () -> { }, (code, hide) -> hideRequests.add(code + (hide ? " hidden" : " shown")))));
        return sidebar.get();
    }

    /** The texts of the buttons under COURSES, top to bottom. */
    private static List<String> courseList(SidebarPanel sidebar) {
        Container list = button(sidebar, "Personal Tasks").getParent();
        List<String> texts = new ArrayList<>();
        for (Component child : list.getComponents()) {
            texts.add(((AbstractButton) child).getText());
        }
        return texts;
    }

    private static JToggleButton button(Container root, String text) {
        for (Component child : root.getComponents()) {
            if (child instanceof JToggleButton b && text.equals(b.getText())) {
                return b;
            }
            if (child instanceof Container container) {
                JToggleButton found = button(container, text);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    /** Runs {@code action} on the UI thread, then lets any work it queued there finish. */
    private static void onUiThread(Runnable action) throws Exception {
        SwingUtilities.invokeAndWait(action);
        SwingUtilities.invokeAndWait(() -> { });
    }
}
