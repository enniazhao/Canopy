package csc207.g2.adapters.sync;

import csc207.g2.usecase.sync.LoadCachedCoursesInputBoundary;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class LoadCachedCoursesController {

    private final LoadCachedCoursesInputBoundary interactor;

    public void execute() {
        interactor.execute();
    }
}
