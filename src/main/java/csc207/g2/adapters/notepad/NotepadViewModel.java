package csc207.g2.adapters.notepad;

import csc207.g2.entities.Note;
import lombok.Getter;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.List;

/** What the notepad screen shows: the pages, and what happened last. */
public class NotepadViewModel {

    public static final String NOTES_LOADED = "notes";
    public static final String SAVED = "saved";
    public static final String DELETED = "deleted";
    public static final String MESSAGE = "message";

    public static final String SEARCH_RESULT = "searchResult";

    private List<String> matchingNoteIds = List.of();

    public List<String> getMatchingNoteIds() {
        return matchingNoteIds;
    }

    public void setMatchingNoteIds(List<Stringmvn test
                                   > ids) {
        this.matchingNoteIds = List.copyOf(ids);
        support.firePropertyChange(SEARCH_RESULT, null, this.matchingNoteIds);
    }

    private final PropertyChangeSupport support = new PropertyChangeSupport(this);

    @Getter
    private List<Note> notes = List.of();
    /** Text for the status line under the toolbar, e.g. "Saved 8:45:12 PM". */
    @Getter
    private String status = " ";
    /** A message to show the user (a toast), or null. {@code messageIsError} says which kind. */
    @Getter
    private String message;
    @Getter
    private boolean messageIsError;
    @Getter
    private String deletedNoteId;

    public void setNotes(List<Note> notes) {
        this.notes = notes;
        support.firePropertyChange(NOTES_LOADED, null, notes);
    }

    public void setStatus(String status) {
        this.status = status;
        support.firePropertyChange(SAVED, null, status);
    }

    public void setMessage(String message, boolean isError) {
        this.message = message;
        this.messageIsError = isError;
        support.firePropertyChange(MESSAGE, null, message);
    }

    public void setDeleted(String noteId, List<Note> remaining) {
        this.deletedNoteId = noteId;
        this.notes = remaining;
        support.firePropertyChange(DELETED, null, noteId);
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }
}