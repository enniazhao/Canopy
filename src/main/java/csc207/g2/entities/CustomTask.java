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
}
