package csc207.g2.framework.llm;

import csc207.g2.entities.AiProvider;
import dev.langchain4j.model.chat.ChatModel;

/** OpenRouter strategy routing study breakdown requests to Google's Gemini model family. */
public class GeminiOpenRouterStrategy implements LlmProviderStrategy {

    private final OpenRouterChatModelFactory factory;
    private final String modelName;

    public GeminiOpenRouterStrategy(OpenRouterChatModelFactory factory) {
        this(factory, AiProvider.GEMINI.defaultModelId());
    }

    public GeminiOpenRouterStrategy(OpenRouterChatModelFactory factory, String modelName) {
        this.factory = factory;
        this.modelName = modelName;
    }

    @Override
    public AiProvider provider() {
        return AiProvider.GEMINI;
    }

    @Override
    public String modelName() {
        return modelName;
    }

    @Override
    public ChatModel createChatModel(String apiKey) {
        return factory.create(apiKey, modelName);
    }
}
