package csc207.g2.usecase.tasks;

import csc207.g2.entities.CustomTask;
import csc207.g2.entities.LocalTaskData;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.HashMap;

/** In-memory storage that, like a file, only keeps what is saved. */
public class InMemoryLocalTasks implements LocalTaskDataAccessInterface {

    private LocalTaskData saved = new LocalTaskData();
    public int saves;
    public RuntimeException loadError;
    public RuntimeException saveError;

    @Override
    public LocalTaskData loadLocalData() {
        if (loadError != null) {
            throw loadError;
        }
        return copy(saved);
    }

    @Override
    public void saveLocalData(LocalTaskData data) {
        if (saveError != null) {
            throw saveError;
        }
        saved = copy(data);
        saves++;
    }

    private static LocalTaskData copy(LocalTaskData data) {
        return new LocalTaskData(new HashSet<>(data.getCompletedAssignmentIds()),
                new ArrayList<>(data.getCustomTasks().stream()
                        .map(t -> new CustomTask(t.getId(), t.getTitle(), t.getNotes(), t.getDueDate(),
                                t.getCourseId(), t.isCompleted(), t.getParentTaskTitle()))
                        .toList()),
                new HashMap<>(data.getCustomDueDates()),
                new HashSet<>(data.getReopenedAssignmentIds()));
    }
}
