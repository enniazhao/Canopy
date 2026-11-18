package csc207.g2.entities;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class Assignment  {

    int id;
    String name;
    String description;
    @SerializedName("points_possible")
    float points;
    @SerializedName("due_at")
    String dueDate;


}
