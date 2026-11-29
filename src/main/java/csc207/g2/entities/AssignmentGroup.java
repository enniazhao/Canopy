package csc207.g2.entities;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class AssignmentGroup {
    String name;
    String description;
    float weight;
    String duedate;
    List<Assignment> assignments;

}
