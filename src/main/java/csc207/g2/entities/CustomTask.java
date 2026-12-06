package csc207.g2.entities;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CustomTask {

    private String id;
    private String title;
    private String notes;
    private String dueDate;
    private Integer courseId;
    private boolean completed;
    private String parentTaskTitle;

    public CustomTask(String id, String title, String notes, String dueDate, Integer courseId, boolean completed) {
        this(id, title, notes, dueDate, courseId, completed, null);
    }
}
