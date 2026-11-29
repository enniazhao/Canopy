package csc207.g2.entities;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Getter
@AllArgsConstructor
public class Course {
    private static final Pattern COURSE_CODE_REGEX =
            Pattern.compile("\\b([A-Z]{3}[A-D0-9]\\d{2})(?=[HY]\\d|\\b)");
    private int id;
    @SerializedName("course_code")  private String code;
    @SerializedName("name") private String title;

    public String getFormattedCode() {
        if (code == null || code.isBlank()) {
            return title == null || title.isBlank() ? "Course " + id : title;
        }
        Matcher matcher = COURSE_CODE_REGEX.matcher(code);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return code;
    }
}
