package csc207.g2.framework.llm;

import csc207.g2.entities.AiProvider;
import dev.langchain4j.model.chat.ChatModel;

/** OpenRouter strategy routing study breakdown requests to OpenAI's model family. */
public class OpenAiOpenRouterStrategy implements LlmProviderStrategy {

    private final OpenRouterChatModelFactory factory;
    private final String modelName;

    public OpenAiOpenRouterStrategy(OpenRouterChatModelFactory factory) {
        this(factory, AiProvider.OPENAI.defaultModelId());
    }

    public OpenAiOpenRouterStrategy(OpenRouterChatModelFactory factory, String modelName) {
        this.factory = factory;
        this.modelName = modelName;
    }

    @Override
    public AiProvider provider() {
        return AiProvider.OPENAI;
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
