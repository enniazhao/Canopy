package csc207.g2.usecase.notepad;

import java.time.LocalDateTime;

public record SaveNotesOutputData(LocalDateTime savedAt, boolean autosave) { }