package csc207.g2.usecase.notepad;

import csc207.g2.entities.Note;

import java.util.List;

/**
 * Input data for saving the user's notepad pages.
 *
 * @param autosave true when the save was triggered by a typing pause, so the screen needn't announce it
 */
public record SaveNotesInputData(List<Note> notes, boolean autosave) {}