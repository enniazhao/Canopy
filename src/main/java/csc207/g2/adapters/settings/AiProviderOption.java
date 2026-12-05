package csc207.g2.adapters.settings;

import csc207.g2.usecase.settings.AiProviderChoice;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** The AI model provider choices shown in Settings (routed through OpenRouter). */
@RequiredArgsConstructor
public enum AiProviderOption {
    OPENAI("OpenAI (GPT-4o mini)", AiProviderChoice.OPENAI),
    CLAUDE("Claude (Sonnet 4.5)", AiProviderChoice.CLAUDE),
    GEMINI("Gemini (2.5 Flash)", AiProviderChoice.GEMINI);

    public static final AiProviderOption DEFAULT = OPENAI;

    private final String label;
    @Getter
    private final AiProviderChoice choice;

    public static AiProviderOption fromChoice(AiProviderChoice choice) {
        if (choice == null) {
            return DEFAULT;
        }
        for (AiProviderOption option : values()) {
            if (option.choice == choice) {
                return option;
            }
        }
        return DEFAULT;
    }

    @Override
    public String toString() {
        return label;
    }
}
