package csc207.g2.usecase.ai;

import csc207.g2.entities.Assignment;
import csc207.g2.entities.Configuration;
import csc207.g2.entities.StudyBreakdown;
import csc207.g2.usecase.ConfigLoader;
import lombok.RequiredArgsConstructor;

import java.util.List;

/**
 * Generates an AI study breakdown for a Canvas assignment or task using the configured LLM service.
 *
 * <p>Depends only on {@link LlmServiceInterface} and {@link ConfigLoader} (Dependency Inversion),
 * so swapping LLM providers requires zero changes here.
 */
@RequiredArgsConstructor
public class GenerateBreakdownInteractor implements GenerateBreakdownInputBoundary {

    static final String MISSING_API_KEY_MESSAGE =
            "No OpenRouter API key is configured. Add one in Settings → AI Study Assistant to use AI Break Down.";

    private final GenerateBreakdownOutputBoundary presenter;
    private final LlmServiceInterface llmService;
    private final ConfigLoader configLoader;

    @Override
    public void execute(GenerateBreakdownInputData inputData) {
        if (inputData == null || inputData.title() == null || inputData.title().isBlank()) {
            presenter.prepareFailView("Select an assignment with a title before requesting an AI breakdown.");
            return;
        }

        Configuration config = configLoader.loadConfig();
        if (config == null || config.getOpenRouterApiKey() == null || config.getOpenRouterApiKey().isBlank()) {
            presenter.prepareFailView(MISSING_API_KEY_MESSAGE);
            return;
        }

        Assignment assignment = toAssignment(inputData);
        StudyBreakdown breakdown;
        try {
            breakdown = llmService.suggestSubtasks(assignment);
        } catch (LlmServiceException e) {
            String message = e.getMessage() != null && !e.getMessage().isBlank()
                    ? e.getMessage()
                    : "The AI study assistant could not generate a breakdown right now.";
            presenter.prepareFailView(message);
            return;
        } catch (RuntimeException e) {
            presenter.prepareFailView("AI breakdown failed: " + e.getMessage());
            return;
        }

        if (breakdown == null) {
            presenter.prepareFailView("The AI study assistant returned an empty response. Please try again.");
            return;
        }

        List<SuggestedSubtaskData> subtasks = breakdown.subtasks().stream()
                .filter(step -> step != null && !step.title().isBlank())
                .map(SuggestedSubtaskData::of)
                .toList();
        if (subtasks.isEmpty()) {
            presenter.prepareFailView("The AI study assistant didn't suggest any study steps. Please try again.");
            return;
        }

        int totalMinutes = breakdown.totalEstimatedMinutes() > 0
                ? breakdown.totalEstimatedMinutes()
                : subtasks.stream().mapToInt(SuggestedSubtaskData::estimatedMinutes).sum();

        presenter.prepareSuccessView(new GenerateBreakdownOutputData(
                inputData.title().strip(),
                inputData.courseCode(),
                inputData.dueDate(),
                breakdown.summary(),
                totalMinutes,
                subtasks));
    }

    private static Assignment toAssignment(GenerateBreakdownInputData inputData) {
        Assignment assignment = new Assignment();
        assignment.setName(inputData.title().strip());
        assignment.setDescription(inputData.description());
        assignment.setDueDate(inputData.dueDate());
        assignment.setPoints(inputData.pointsPossible() != null ? inputData.pointsPossible().floatValue() : 0f);
        assignment.setGroupWeight((float) inputData.weightPercent());
        return assignment;
    }
}
