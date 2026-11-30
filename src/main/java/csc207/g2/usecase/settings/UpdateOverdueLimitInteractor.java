package csc207.g2.usecase.settings;

import csc207.g2.entities.Configuration;
import lombok.RequiredArgsConstructor;

/** Saves the user's chosen overdue-hiding threshold while keeping their Canvas credentials intact. */
@RequiredArgsConstructor
public class UpdateOverdueLimitInteractor implements UpdateOverdueLimitInputBoundary {

    private final UpdateOverdueLimitOutputBoundary presenter;
    private final SettingsDataAccessInterface configDataAccess;

    @Override
    public void execute(UpdateOverdueLimitInputData inputData) {
        OverdueLimit chosen = inputData != null && inputData.overdueLimit() != null
                ? inputData.overdueLimit()
                : OverdueLimit.DEFAULT;

        Configuration existing = configDataAccess.loadConfig();
        Configuration updated = new Configuration();
        if (existing != null) {
            updated.setCanvasDomain(existing.getCanvasDomain());
            updated.setApiKey(existing.getApiKey());
        }
        updated.setOverdueCutoff(chosen.toEntity());

        if (!configDataAccess.saveConfig(updated)) {
            presenter.prepareFailView("Couldn't save overdue setting.");
            return;
        }
        presenter.prepareSuccessView(new UpdateOverdueLimitOutputData(chosen));
    }
}
