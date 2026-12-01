package csc207.g2.adapters.courses;

import csc207.g2.adapters.dashboard.DashboardViewModel;
import csc207.g2.usecase.courses.SetCourseHiddenOutputBoundary;
import csc207.g2.usecase.courses.SetCourseHiddenOutputData;
import lombok.RequiredArgsConstructor;

import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/** Tells the sidebar which courses to grey out and move to the end of the list. */
@RequiredArgsConstructor
public class SetCourseHiddenPresenter implements SetCourseHiddenOutputBoundary {

    private final DashboardViewModel dashboardViewModel;

    @Override
    public void prepareSuccessView(SetCourseHiddenOutputData outputData) {
        Set<String> hiddenCodes = dashboardViewModel.getCourseIds().entrySet().stream()
                .filter(entry -> outputData.hiddenCourseIds().contains(entry.getValue()))
                .map(Map.Entry::getKey)
                .collect(Collectors.toUnmodifiableSet());
        dashboardViewModel.setHiddenCourses(hiddenCodes);
    }

    @Override
    public void prepareFailView(String errorMessage) {
        dashboardViewModel.setErrorMessage(errorMessage);
    }
}
