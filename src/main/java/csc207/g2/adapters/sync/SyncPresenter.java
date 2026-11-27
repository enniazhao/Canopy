package csc207.g2.adapters.sync;

import csc207.g2.adapters.dashboard.DashboardViewModel;
import csc207.g2.entities.Course;
import csc207.g2.usecase.sync.SyncCoursesOutputBoundary;
import csc207.g2.usecase.sync.SyncCoursesOutputData;

import java.util.ArrayList;
import java.util.List;

public class SyncPresenter implements SyncCoursesOutputBoundary {

    private final DashboardViewModel dashboardViewModel;

    public SyncPresenter(DashboardViewModel dashboardViewModel) {
        this.dashboardViewModel = dashboardViewModel;
    }

    @Override
    public void prepareSyncStarted() {
        dashboardViewModel.setSyncing(true);
    }

    @Override
    public void prepareSuccessView(SyncCoursesOutputData outputData) {
        dashboardViewModel.setSyncing(false);

        dashboardViewModel.setCoursesAndCounts(outputData.courses(), outputData.counts());
    }

    @Override
    public void prepareFailView(String errorMessage) {
        dashboardViewModel.setSyncing(false);
        dashboardViewModel.setErrorMessage(errorMessage);
    }
}