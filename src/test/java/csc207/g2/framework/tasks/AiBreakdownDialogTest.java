package csc207.g2.framework.tasks;

import csc207.g2.adapters.ai.AddBreakdownTasksController;
import csc207.g2.adapters.ai.AiBreakdownState;
import csc207.g2.adapters.ai.AiBreakdownViewModel;
import csc207.g2.adapters.ai.GenerateBreakdownController;
import csc207.g2.adapters.ai.SubtaskSuggestionView;
import csc207.g2.adapters.dashboard.DashboardViewModel;
import csc207.g2.adapters.tasks.TaskDetailData;
import csc207.g2.usecase.ai.AddBreakdownTasksInputData;
import org.junit.jupiter.api.Test;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Container;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AiBreakdownDialogTest {

    @Test
    void dialogDisplaysSubtasksAndSubmitsCheckedOnesAsCustomTasks() throws Exception {
        AiBreakdownViewModel viewModel = new AiBreakdownViewModel();
        DashboardViewModel dashboard = new DashboardViewModel();
        AtomicReference<AddBreakdownTasksInputData> submitted = new AtomicReference<>();

        TaskDetailData task = new TaskDetailData(
                "1", true, "Project Milestone", "CSC207",
                LocalDateTime.of(2026, 12, 7, 23, 59), 100.0, 20.0,
                false, false, false, "Implement AI study assistant", "https://canvas.example/1");

        AtomicReference<AiBreakdownDialog> dialogRef = new AtomicReference<>();
        try {
            onUiThread(() -> dialogRef.set(new AiBreakdownDialog(
                    null,
                    task,
                    viewModel,
                    new GenerateBreakdownController(input -> { }),
                    new AddBreakdownTasksController(submitted::set, dashboard),
                    false)));

            AiBreakdownDialog dialog = dialogRef.get();

            onUiThread(() -> viewModel.update(AiBreakdownState.loaded(
                    "Project Milestone", "CSC207", "2026-12-07",
                    "Start with interfaces before UI.", 90,
                    List.of(
                            new SubtaskSuggestionView("Define interfaces", "Keep DIP clean.", 30),
                            new SubtaskSuggestionView("Build Swing dialog", "Use FlatLaf.", 60)))));

            List<JCheckBox> checkboxes = new ArrayList<>();
            onUiThread(() -> collectComponents(dialog.getContentPane(), JCheckBox.class, checkboxes));
            assertEquals(2, checkboxes.size());
            assertTrue(checkboxes.get(0).isSelected());
            assertTrue(checkboxes.get(1).isSelected());

            JButton addButton = findButton(dialog.getContentPane(), "Add as Custom Tasks");
            assertNotNull(addButton);
            assertTrue(addButton.isEnabled());
            assertEquals("Add as Custom Tasks (2)", addButton.getText());

            // Uncheck the second item and click "Add as Custom Tasks"
            onUiThread(() -> {
                checkboxes.get(1).doClick();
                assertEquals("Add as Custom Tasks (1)", addButton.getText());
                addButton.doClick();
            });

            assertNotNull(submitted.get());
            assertEquals(1, submitted.get().subtasks().size());
            assertEquals("Define interfaces", submitted.get().subtasks().getFirst().title());
            assertEquals("Project Milestone", submitted.get().parentTaskTitle());
        } finally {
            if (dialogRef.get() != null) {
                onUiThread(() -> dialogRef.get().dispose());
            }
        }
    }

    @Test
    void dialogDisablesAddButtonOnErrorState() throws Exception {
        AiBreakdownViewModel viewModel = new AiBreakdownViewModel();
        DashboardViewModel dashboard = new DashboardViewModel();
        AtomicReference<AiBreakdownDialog> dialogRef = new AtomicReference<>();

        try {
            onUiThread(() -> dialogRef.set(new AiBreakdownDialog(
                    null, null, viewModel,
                    new GenerateBreakdownController(input -> { }),
                    new AddBreakdownTasksController(input -> { }, dashboard),
                    false)));

            onUiThread(() -> viewModel.update(AiBreakdownState.idle().failed("No API key configured.")));

            JButton addButton = findButton(dialogRef.get().getContentPane(), "Add as Custom Tasks");
            assertNotNull(addButton);
            assertFalse(addButton.isEnabled());
        } finally {
            if (dialogRef.get() != null) {
                onUiThread(() -> dialogRef.get().dispose());
            }
        }
    }

    @Test
    void failedSaveKeepsResultsAndSelectionsAndShowsInlineError() throws Exception {
        AiBreakdownViewModel viewModel = new AiBreakdownViewModel();
        DashboardViewModel dashboard = new DashboardViewModel();
        AtomicReference<AiBreakdownDialog> dialogRef = new AtomicReference<>();

        try {
            onUiThread(() -> dialogRef.set(new AiBreakdownDialog(
                    null, null, viewModel,
                    new GenerateBreakdownController(input -> { }),
                    new AddBreakdownTasksController(input -> { }, dashboard),
                    false)));
            AiBreakdownDialog dialog = dialogRef.get();

            onUiThread(() -> viewModel.update(AiBreakdownState.loaded(
                    "Project Milestone", "CSC207", "2026-12-07", "Plan first.", 90,
                    List.of(
                            new SubtaskSuggestionView("Define interfaces", "", 30),
                            new SubtaskSuggestionView("Build Swing dialog", "", 60)))));

            List<JCheckBox> before = new ArrayList<>();
            onUiThread(() -> collectComponents(dialog.getContentPane(), JCheckBox.class, before));
            onUiThread(() -> before.get(1).doClick());

            onUiThread(() -> viewModel.update(viewModel.getState().withSaveError("Couldn't save subtasks: disk full")));

            List<JCheckBox> after = new ArrayList<>();
            onUiThread(() -> collectComponents(dialog.getContentPane(), JCheckBox.class, after));
            assertEquals(before, after, "the checklist should not be rebuilt after a failed save");
            assertTrue(after.get(0).isSelected());
            assertFalse(after.get(1).isSelected());

            JButton addButton = findButton(dialog.getContentPane(), "Add as Custom Tasks");
            assertNotNull(addButton);
            assertTrue(addButton.isEnabled());
            assertEquals("Add as Custom Tasks (1)", addButton.getText());

            List<JLabel> labels = new ArrayList<>();
            onUiThread(() -> collectComponents(dialog.getContentPane(), JLabel.class, labels));
            assertTrue(labels.stream().anyMatch(label -> label.isVisible()
                    && label.getText() != null && label.getText().contains("disk full")));
        } finally {
            if (dialogRef.get() != null) {
                onUiThread(() -> dialogRef.get().dispose());
            }
        }
    }

    @Test
    void taskDetailPanelShowsAiBreakDownButtonWhenHandlerIsSet() throws Exception {
        DashboardViewModel dashboard = new DashboardViewModel();
        AtomicReference<TaskDetailData> clickedTask = new AtomicReference<>();
        TaskDetailData sample = new TaskDetailData(
                "99", true, "Lab 4", "CSC207",
                LocalDateTime.of(2026, 12, 5, 23, 59), 20.0, 5.0,
                false, false, false, "Desc", "https://canvas.example/99");

        onUiThread(() -> {
            TaskDetailPanel panel = new TaskDetailPanel(dashboard, (t, done) -> { }, t -> { });
            panel.setAiBreakdownHandler(clickedTask::set);
            panel.setTask(sample);
            JButton aiButton = findButton(panel, "AI Break Down");
            assertNotNull(aiButton);
            aiButton.doClick();
        });

        assertEquals(sample, clickedTask.get());
    }

    private static void onUiThread(Runnable action) throws Exception {
        SwingUtilities.invokeAndWait(action);
        SwingUtilities.invokeAndWait(() -> { });
    }

    private static JButton findButton(Container root, String prefix) {
        List<JButton> buttons = new ArrayList<>();
        collectComponents(root, JButton.class, buttons);
        return buttons.stream()
                .filter(b -> b.getText() != null && b.getText().startsWith(prefix))
                .findFirst()
                .orElse(null);
    }

    private static <T extends Component> void collectComponents(Container root, Class<T> type, List<T> out) {
        for (Component child : root.getComponents()) {
            if (type.isInstance(child)) {
                out.add(type.cast(child));
            }
            if (child instanceof Container container) {
                collectComponents(container, type, out);
            }
        }
    }
}
