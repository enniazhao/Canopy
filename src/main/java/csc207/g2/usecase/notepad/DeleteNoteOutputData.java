package csc207.g2.usecase.notepad;

import csc207.g2.entities.Note;

import java.util.List;

/**
 * Output data after deleting a note page.
 *
 * @param notes the pages that remain, in order
 */
public record DeleteNoteOutputData(String noteId, List<Note> notes) {}