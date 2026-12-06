package csc207.g2.framework.tasks;

import csc207.g2.adapters.dashboard.DashboardViewModel;
import csc207.g2.adapters.dashboard.TaskFilter;
import csc207.g2.adapters.search.SearchTasksController;
import csc207.g2.adapters.search.SearchTasksPresenter;
import csc207.g2.adapters.search.TaskListViewModel;
import csc207.g2.adapters.tasks.TaskDetailData;
import csc207.g2.adapters.tasks.TaskRowData;
import csc207.g2.usecase.search.SearchTasksInteractor;
import org.junit.jupiter.api.Test;

import javax.swing.JLabel;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Container;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TaskListPanelTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 5, 12, 0);

    @Test
    void todoAndPersonalViewsDistinguishSubtasksPersonalTasksAndCanvasAssignments() throws Exception {
        DashboardViewModel dashboard = new DashboardViewModel();
        TaskListViewModel listViewModel = new TaskListViewModel();
        Clock clock = Clock.fixed(NOW.toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
        SearchTasksController controller = new SearchTasksController(
                new SearchTasksInteractor(new SearchTasksPresenter(listViewModel, dashboard), clock),
                dashboard);

        TaskRowData canvasTask = new TaskRowData(
                "100", "PD1 Make-up Assignment", "PDC220", NOW.plusDays(1), 10,
                false, false, false, true, "Assignment desc", 10.0, "https://canvas.example/100");
        TaskRowData subtask = new TaskRowData(
                "sub-1", "Confirm your requirements", "PDC220", NOW.plusDays(1), 0,
                false, false, false, false, "Estimated effort: 15 min", null, null,
                false, null, false, "PD1 Make-up Assignment");
        TaskRowData personalCourseTask = new TaskRowData(
                "custom-1", "Review lecture slides", "PDC220", NOW.plusDays(2), 0,
                false, false, false, false, "", null, null);

        dashboard.setTaskRows(List.of(canvasTask, subtask, personalCourseTask));

        List<String> todoLabels = new ArrayList<>();
        List<String> personalLabels = new ArrayList<>();
        List<String> detailLabels = new ArrayList<>();

        SwingUtilities.invokeAndWait(() -> {
            TaskListPanel panel = new TaskListPanel(
                    dashboard, listViewModel, controller, task -> {}, (task, done) -> {}, () -> {});
            collectLabelText(panel, todoLabels);

            panel.setViewFilter(TaskFilter.of(TaskFilter.Kind.PERSONAL));
            collectLabelText(panel, personalLabels);

            TaskDetailPanel detail = new TaskDetailPanel(dashboard, (t, done) -> {}, t -> {});
            detail.setTask(TaskDetailData.from(subtask));
            collectLabelText(detail, detailLabels);
        });

        assertTrue(todoLabels.contains("Subtask"));
        assertTrue(todoLabels.contains("Personal"));
        assertTrue(todoLabels.contains("↳ Subtask of PD1 Make-up Assignment"));

        assertTrue(personalLabels.contains("Confirm your requirements"));
        assertTrue(personalLabels.contains("Review lecture slides"));
        assertFalse(personalLabels.contains("PD1 Make-up Assignment"));

        assertTrue(detailLabels.contains("Personal Subtask"));
        assertTrue(detailLabels.contains("Subtask of"));
        assertTrue(detailLabels.contains("PD1 Make-up Assignment"));
    }

    private static void collectLabelText(Container root, List<String> out) {
        for (Component child : root.getComponents()) {
            if (child instanceof JLabel label && label.getText() != null) {
                out.add(label.getText());
            }
            if (child instanceof Container container) {
                collectLabelText(container, out);
            }
        }
    }
}
