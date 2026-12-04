package csc207.g2.usecase.notepad;

import csc207.g2.entities.Note;

import java.util.List;

/** @param notes every page as it is now, including the one to delete */
public record DeleteNoteInputData(List<Note> notes, String noteId) { }