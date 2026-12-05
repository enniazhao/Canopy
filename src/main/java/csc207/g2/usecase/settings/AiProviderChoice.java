package csc207.g2.usecase.settings;

import csc207.g2.entities.AiProvider;

/**
 * Use-case representation of the AI model provider setting so adapters and views do not depend on entities.
 */
public enum AiProviderChoice {
    OPENAI(AiProvider.OPENAI),
    CLAUDE(AiProvider.CLAUDE),
    GEMINI(AiProvider.GEMINI);

    public static final AiProviderChoice DEFAULT = OPENAI;

    private final AiProvider provider;

    AiProviderChoice(AiProvider provider) {
        this.provider = provider;
    }

    public AiProvider toEntity() {
        return provider;
    }

    public static AiProviderChoice fromEntity(AiProvider provider) {
        if (provider == null) {
            return DEFAULT;
        }
        return switch (provider) {
            case OPENAI -> OPENAI;
            case CLAUDE -> CLAUDE;
            case GEMINI -> GEMINI;
        };
    }
}
