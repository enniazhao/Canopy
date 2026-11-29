package csc207.g2.usecase.tasks;

import csc207.g2.entities.LocalTaskData;

public interface LocalTaskDataAccessInterface {

    /**
     * Loads local completion state and custom tasks, returning empty data if none is saved yet.
     */
    LocalTaskData loadLocalData();

    void saveLocalData(LocalTaskData data);
}
