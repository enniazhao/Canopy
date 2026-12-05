package csc207.g2.usecase.notepad;

import csc207.g2.entities.Note;
import java.util.List;

/** courseId == null means "all courses". */
public record SearchNotesInputData(List<Note> notes, String query, String courseId) {
}
