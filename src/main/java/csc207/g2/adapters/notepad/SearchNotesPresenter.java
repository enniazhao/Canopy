package csc207.g2.adapters.notepad;

import csc207.g2.usecase.notepad.SearchNotesOutputBoundary;
import csc207.g2.usecase.notepad.SearchNotesOutputData;

public class SearchNotesPresenter implements SearchNotesOutputBoundary {

    private final NotepadViewModel viewModel;

    public SearchNotesPresenter(NotepadViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(SearchNotesOutputData outputData) {
        viewModel.setMatchingNoteIds(outputData.matchingNoteIds());
    }
}
