package csc207.g2.adapters.notepad;

import csc207.g2.usecase.notepad.LoadNotesInputBoundary;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class LoadNotesController {

    private final LoadNotesInputBoundary interactor;

    public void execute() {
        interactor.execute();
    }
}