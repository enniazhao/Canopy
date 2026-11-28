package csc207.g2.entities;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class Course {
    int id;
    @SerializedName("course_code")  String code;
    @SerializedName("name")  String title;
}
