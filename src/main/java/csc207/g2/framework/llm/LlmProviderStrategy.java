package csc207.g2.framework.llm;

import csc207.g2.entities.AiProvider;
import dev.langchain4j.model.chat.ChatModel;

/**
 * Strategy interface for building a LangChain4j {@link ChatModel} for a specific AI provider.
 *
 * <p>Adding a new model family or direct provider adapter requires only a new implementation of this
 * interface (Open/Closed Principle), with zero edits to {@code usecase/} or {@link OpenRouterLlmAdapter}.
 */
public interface LlmProviderStrategy {

    /** The provider key this strategy handles. */
    AiProvider provider();

    /** The OpenRouter (or provider) model identifier used for chat completions. */
    String modelName();

    /** Builds a configured LangChain4j {@link ChatModel} using the supplied API key. */
    ChatModel createChatModel(String apiKey);
}
