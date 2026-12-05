package csc207.g2.entities;

/**
 * Supported AI model families routed through OpenRouter for the study breakdown assistant.
 */
public enum AiProvider {
    OPENAI("OpenAI", "openai/gpt-4o-mini"),
    CLAUDE("Claude", "anthropic/claude-sonnet-4.5"),
    GEMINI("Gemini", "google/gemini-2.5-flash");

    public static final AiProvider DEFAULT = OPENAI;

    private final String displayName;
    private final String defaultModelId;

    AiProvider(String displayName, String defaultModelId) {
        this.displayName = displayName;
        this.defaultModelId = defaultModelId;
    }

    public String displayName() {
        return displayName;
    }

    public String defaultModelId() {
        return defaultModelId;
    }
}
