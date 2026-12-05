package csc207.g2.usecase.ai;

import csc207.g2.entities.Assignment;
import csc207.g2.entities.StudyBreakdown;

/**
 * Strategy / Adapter boundary for breaking an assignment into actionable study subtasks using an LLM.
 *
 * <p>Swapping between OpenAI, Claude, Gemini, or any other model provider requires zero changes to
 * {@code usecase/}.
 */
public interface LlmServiceInterface {

    /**
     * Generates a study plan with estimated effort and concrete subtasks for {@code assignment}.
     *
     * @param assignment the assignment to break down
     * @return a structured breakdown containing a summary, total effort estimate, and subtasks
     * @throws LlmServiceException if the LLM provider cannot be reached or returns an unusable response
     */
    StudyBreakdown suggestSubtasks(Assignment assignment);
}
