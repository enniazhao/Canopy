package csc207.g2.adapters.settings;

import csc207.g2.usecase.settings.AiModelChoice;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** The AI models shown in Settings (all routed through OpenRouter). */
@RequiredArgsConstructor
public enum AiModelOption {
    GPT_6_SOL("GPT-6 Sol", AiModelChoice.GPT_6_SOL),
    GPT_6_ASTRA("GPT-6 Astra", AiModelChoice.GPT_6_ASTRA),
    GPT_6_1_TERRA("GPT-6.1 Terra", AiModelChoice.GPT_6_1_TERRA),
    GPT_6_1_SOL("GPT-6.1 Sol", AiModelChoice.GPT_6_1_SOL),
    GPT_6_2_SOL("GPT-6.2 Sol", AiModelChoice.GPT_6_2_SOL),
    GPT_6_2_ASTRA("GPT-6.2 Astra", AiModelChoice.GPT_6_2_ASTRA),
    GEMINI_4_CARBON("Gemini 4 Carbon", AiModelChoice.GEMINI_4_CARBON),
    GEMINI_4_NEON("Gemini 4 Neon", AiModelChoice.GEMINI_4_NEON),
    CLAUDE_SONNET_5("Claude Sonnet 5", AiModelChoice.CLAUDE_SONNET_5),
    CLAUDE_OPUS_5_5("Claude Opus 5.5", AiModelChoice.CLAUDE_OPUS_5_5);

    public static final AiModelOption DEFAULT = fromChoice(AiModelChoice.DEFAULT);

    private final String label;
    @Getter
    private final AiModelChoice choice;

    public static AiModelOption fromChoice(AiModelChoice choice) {
        AiModelChoice target = choice != null ? choice : AiModelChoice.DEFAULT;
        for (AiModelOption option : values()) {
            if (option.choice == target) {
                return option;
            }
        }
        throw new IllegalArgumentException("No AiModelOption for " + target);
    }

    @Override
    public String toString() {
        return label;
    }
}
