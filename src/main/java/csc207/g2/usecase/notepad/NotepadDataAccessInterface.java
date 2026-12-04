package csc207.g2.usecase.notepad;

import csc207.g2.entities.Note;

import java.util.List;

/** Where the notepad pages are kept between runs. */
public interface NotepadDataAccessInterface {

    /** The saved pages, or an empty list if there are none or the file can't be read. */
    List<Note> loadNotes();

    /** Replaces all saved pages with these. Throws a RuntimeException if they can't be written. */
    void saveNotes(List<Note> notes);
}