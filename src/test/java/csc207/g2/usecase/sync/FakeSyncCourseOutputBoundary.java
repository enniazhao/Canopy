package csc207.g2.usecase.sync;

import java.util.ArrayList;
import java.util.List;

public final class FakeSyncCourseOutputBoundary implements SyncCoursesOutputBoundary {
    /** Names of the boundary methods called, in order. */
    public final List<String> calls = new ArrayList<>();
    public SyncCoursesOutputData outputData;
    public String errorMessage;

    @Override
    public void prepareSyncStarted() {
        calls.add("syncStarted");
    }

    @Override
    public void prepareSuccessView(SyncCoursesOutputData outputData) {
        calls.add("success");
        this.outputData = outputData;
    }

    @Override
    public void prepareFailView(String errorMessage) {
        calls.add("fail");
        this.errorMessage = errorMessage;
    }
}
