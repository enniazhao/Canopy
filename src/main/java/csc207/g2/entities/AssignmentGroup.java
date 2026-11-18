package csc207.g2.entities;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class AssignmentGroup {
    String name;
    String description;
    @SerializedName("group_weight")
    float weight;
    String duedate;
    List<Assignment> assignments;

}
