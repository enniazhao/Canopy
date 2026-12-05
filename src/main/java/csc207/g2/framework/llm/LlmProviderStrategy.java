package csc207.g2.framework.llm;

import csc207.g2.entities.AiModel;
import dev.langchain4j.model.chat.ChatModel;

/**
 * Strategy interface for building a LangChain4j {@link ChatModel} for a specific AI model.
 *
 * <p>Reaching a model a different way (for example, a provider's own API instead of OpenRouter) requires only
 * a new implementation of this interface (Open/Closed Principle), with zero edits to {@code usecase/} or
 * {@link OpenRouterLlmAdapter}.
 */
public interface LlmProviderStrategy {

    /** The model this strategy handles. */
    AiModel model();

    /** The provider's model identifier used for chat completions. */
    String modelName();

    /** Builds a configured LangChain4j {@link ChatModel} using the supplied API key. */
    ChatModel createChatModel(String apiKey);
}
