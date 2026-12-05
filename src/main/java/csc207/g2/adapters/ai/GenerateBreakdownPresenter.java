package csc207.g2.adapters.ai;

import csc207.g2.usecase.ai.GenerateBreakdownOutputBoundary;
import csc207.g2.usecase.ai.GenerateBreakdownOutputData;
import lombok.RequiredArgsConstructor;

import java.util.List;

/** Formats AI study breakdown results into {@link AiBreakdownViewModel} state. */
@RequiredArgsConstructor
public class GenerateBreakdownPresenter implements GenerateBreakdownOutputBoundary {

    private final AiBreakdownViewModel viewModel;

    @Override
    public void prepareSuccessView(GenerateBreakdownOutputData outputData) {
        List<SubtaskSuggestionView> subtasks = outputData.subtasks().stream()
                .map(SubtaskSuggestionView::from)
                .toList();
        viewModel.update(AiBreakdownState.loaded(
                outputData.assignmentTitle(),
                outputData.courseCode(),
                outputData.dueDate(),
                outputData.summary(),
                outputData.totalEstimatedMinutes(),
                subtasks));
    }

    @Override
    public void prepareFailView(String errorMessage) {
        viewModel.update(viewModel.getState().failed(errorMessage));
    }
}
