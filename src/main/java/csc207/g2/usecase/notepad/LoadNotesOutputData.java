package csc207.g2.usecase.notepad;

import csc207.g2.entities.Note;

import java.util.List;

public record LoadNotesOutputData(List<Note> notes) { }