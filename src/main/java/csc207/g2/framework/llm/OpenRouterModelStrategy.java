package csc207.g2.framework.llm;

import csc207.g2.entities.AiModel;
import dev.langchain4j.model.chat.ChatModel;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * Strategy that reaches one {@link AiModel} through OpenRouter's OpenAI-compatible endpoint.
 *
 * @param model     the model this strategy handles
 * @param modelName the OpenRouter model id, such as {@code openai/gpt-6.1-terra}
 * @param factory   builds the LangChain4j chat model
 */
public record OpenRouterModelStrategy(AiModel model, String modelName, OpenRouterChatModelFactory factory)
        implements LlmProviderStrategy {

    public OpenRouterModelStrategy {
        Objects.requireNonNull(model, "model");
        Objects.requireNonNull(modelName, "modelName");
        Objects.requireNonNull(factory, "factory");
    }

    /** Creates a strategy for {@code model} using its OpenRouter model id. */
    public static OpenRouterModelStrategy forModel(AiModel model, OpenRouterChatModelFactory factory) {
        return new OpenRouterModelStrategy(model, openRouterModelId(model), factory);
    }

    /** Creates one strategy for every supported model. */
    public static List<LlmProviderStrategy> forAllModels(OpenRouterChatModelFactory factory) {
        return Arrays.stream(AiModel.values())
                .<LlmProviderStrategy>map(model -> forModel(model, factory))
                .toList();
    }

    /** The OpenRouter model id for each supported model (see https://openrouter.ai/models). */
    static String openRouterModelId(AiModel model) {
        return switch (model) {
            case GPT_6_SOL -> "openai/gpt-6-sol";
            case GPT_6_ASTRA -> "openai/gpt-6-astra";
            case GPT_6_1_TERRA -> "openai/gpt-6.1-terra";
            case GPT_6_1_SOL -> "openai/gpt-6.1-sol";
            case GPT_6_2_SOL -> "openai/gpt-6.2-sol";
            case GPT_6_2_ASTRA -> "openai/gpt-6.2-astra";
            case GEMINI_4_CARBON -> "google/gemini-4-carbon";
            case GEMINI_4_NEON -> "google/gemini-4-neon";
            case CLAUDE_SONNET_5 -> "anthropic/claude-sonnet-5";
            case CLAUDE_OPUS_5_5 -> "anthropic/claude-opus-5.5";
        };
    }

    @Override
    public ChatModel createChatModel(String apiKey) {
        return factory.create(apiKey, modelName);
    }
}
