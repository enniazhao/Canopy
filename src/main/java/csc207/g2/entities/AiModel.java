package csc207.g2.entities;

/**
 * The AI models the study breakdown assistant can use. How each model is reached (for example, its
 * OpenRouter model id) is decided in the framework layer, not here.
 */
public enum AiModel {
    GPT_6_SOL("GPT-6 Sol"),
    GPT_6_ASTRA("GPT-6 Astra"),
    GPT_6_1_TERRA("GPT-6.1 Terra"),
    GPT_6_1_SOL("GPT-6.1 Sol"),
    GPT_6_2_SOL("GPT-6.2 Sol"),
    GPT_6_2_ASTRA("GPT-6.2 Astra"),
    GEMINI_4_CARBON("Gemini 4 Carbon"),
    GEMINI_4_NEON("Gemini 4 Neon"),
    CLAUDE_SONNET_5("Claude Sonnet 5"),
    CLAUDE_OPUS_5_5("Claude Opus 5.5");

    /** The cheapest of the supported models. */
    public static final AiModel DEFAULT = GPT_6_1_TERRA;

    private final String displayName;

    AiModel(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }
}
