package csc207.g2.entities;

import java.util.List;
import java.util.UUID;

/** One notepad page. */
public class Note {
    public String id = UUID.randomUUID().toString();
    public String title = "Untitled";
    public String body = "";
    public List<NotepadRun> runs;
    public float lineSpacing;
    public String courseId;   // null = not linked to a course

    @Override
    public String toString() {
        return title == null || title.isBlank() ? "Untitled" : title;
    }
}
