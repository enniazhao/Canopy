package csc207.g2.adapters.settings;

import csc207.g2.usecase.settings.OverdueLimit;
import csc207.g2.usecase.settings.UpdateOverdueLimitInputBoundary;
import csc207.g2.usecase.settings.UpdateOverdueLimitInputData;
import lombok.RequiredArgsConstructor;

/** Saves the user's chosen overdue-hiding cutoff from Settings. */
@RequiredArgsConstructor
public class UpdateOverdueLimitController {

    private final UpdateOverdueLimitInputBoundary interactor;

    public void execute(OverdueCutoffOption option) {
        OverdueLimit limit = option != null ? option.getLimit() : OverdueLimit.DEFAULT;
        interactor.execute(new UpdateOverdueLimitInputData(limit));
    }
}
