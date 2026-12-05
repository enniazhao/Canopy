package csc207.g2.usecase.notepad;

import java.util.List;

public record SearchNotesOutputData(String query, List<String> matchingNoteIds) {
}
