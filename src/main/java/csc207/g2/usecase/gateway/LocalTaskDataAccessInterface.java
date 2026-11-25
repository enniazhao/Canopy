package csc207.g2.usecase.gateway;

/**
 * Data access boundary for local/personal tasks in the Application Business Rules layer.
 * Concrete storage implementations (e.g., JSON/file/in-memory gateways) belong in outer layers.
 */
public interface LocalTaskDataAccessInterface {
    // Define task persistence methods here as your task use cases need them,
    // e.g.:
    // List<Assignment> getLocalTasks();
    // void saveLocalTask(Assignment task);
    // void deleteLocalTask(String taskId);
}