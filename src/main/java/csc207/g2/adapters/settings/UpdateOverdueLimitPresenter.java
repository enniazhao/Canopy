package csc207.g2.adapters.settings;

import csc207.g2.adapters.dashboard.DashboardViewModel;
import csc207.g2.usecase.settings.UpdateOverdueLimitOutputBoundary;
import csc207.g2.usecase.settings.UpdateOverdueLimitOutputData;
import lombok.RequiredArgsConstructor;

/** Applies an updated overdue cutoff to both Settings and the live dashboard views. */
@RequiredArgsConstructor
public class UpdateOverdueLimitPresenter implements UpdateOverdueLimitOutputBoundary {

    private final SettingsViewModel settingsViewModel;
    private final DashboardViewModel dashboardViewModel;

    @Override
    public void prepareSuccessView(UpdateOverdueLimitOutputData outputData) {
        OverdueCutoffOption option = OverdueCutoffOption.fromLimit(outputData.overdueLimit());
        dashboardViewModel.setOverdueCutoff(option);
        settingsViewModel.update(settingsViewModel.getState()
                .withOverdueCutoff(option, "Saved overdue setting."));
    }

    @Override
    public void prepareFailView(String errorMessage) {
        settingsViewModel.update(settingsViewModel.getState().failed(errorMessage));
    }
}
