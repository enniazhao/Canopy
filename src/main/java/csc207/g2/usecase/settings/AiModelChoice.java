package csc207.g2.usecase.settings;

import csc207.g2.entities.AiModel;

/**
 * Use-case representation of the AI model setting so adapters and views do not depend on entities.
 */
public enum AiModelChoice {
    GPT_6_SOL(AiModel.GPT_6_SOL),
    GPT_6_ASTRA(AiModel.GPT_6_ASTRA),
    GPT_6_1_TERRA(AiModel.GPT_6_1_TERRA),
    GPT_6_1_SOL(AiModel.GPT_6_1_SOL),
    GPT_6_2_SOL(AiModel.GPT_6_2_SOL),
    GPT_6_2_ASTRA(AiModel.GPT_6_2_ASTRA),
    GEMINI_4_CARBON(AiModel.GEMINI_4_CARBON),
    GEMINI_4_NEON(AiModel.GEMINI_4_NEON),
    CLAUDE_SONNET_5(AiModel.CLAUDE_SONNET_5),
    CLAUDE_OPUS_5_5(AiModel.CLAUDE_OPUS_5_5);

    public static final AiModelChoice DEFAULT = fromEntity(AiModel.DEFAULT);

    private final AiModel model;

    AiModelChoice(AiModel model) {
        this.model = model;
    }

    public AiModel toEntity() {
        return model;
    }

    public static AiModelChoice fromEntity(AiModel model) {
        AiModel target = model != null ? model : AiModel.DEFAULT;
        for (AiModelChoice choice : values()) {
            if (choice.model == target) {
                return choice;
            }
        }
        throw new IllegalArgumentException("No AiModelChoice for " + target);
    }
}
