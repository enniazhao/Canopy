package csc207.g2.entities;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Assignment {

    private int id;
    private String name;
    private String description;
    @SerializedName("points_possible")
    private float points;
    @SerializedName("due_at")
    private String dueDate;
    @SerializedName("html_url")
    private String htmlUrl;
    @SerializedName("course_id")
    private int courseId;
    private boolean submitted;
    private float groupWeight;
}
