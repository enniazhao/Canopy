package csc207.g2.usecase.ai;

/**
 * Raised when an LLM provider adapter fails to produce a study breakdown (e.g., invalid key,
 * network timeout, rate limit, or unparseable model response).
 */
public class LlmServiceException extends RuntimeException {

    public LlmServiceException(String message) {
        super(message);
    }

    public LlmServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}
