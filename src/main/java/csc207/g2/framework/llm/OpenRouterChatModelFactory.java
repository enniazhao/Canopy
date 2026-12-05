package csc207.g2.framework.llm;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;

import java.time.Duration;
import java.util.Map;

/**
 * Builds LangChain4j {@link ChatModel} instances targeting OpenRouter's OpenAI-compatible API endpoint.
 */
public class OpenRouterChatModelFactory {

    public static final String OPENROUTER_BASE_URL = "https://openrouter.ai/api/v1";
    private static final Duration DEFAULT_TIMEOUT = Duration.ofSeconds(45);
    private static final double DEFAULT_TEMPERATURE = 0.3;
    private static final Map<String, String> OPENROUTER_HEADERS = Map.of(
            "HTTP-Referer", "https://github.com/enniazhao/Canopy",
            "X-Title", "Canopy"
    );

    private final String baseUrl;
    private final Duration timeout;

    public OpenRouterChatModelFactory() {
        this(OPENROUTER_BASE_URL, DEFAULT_TIMEOUT);
    }

    public OpenRouterChatModelFactory(String baseUrl, Duration timeout) {
        this.baseUrl = baseUrl;
        this.timeout = timeout;
    }

    /** Creates an OpenRouter-backed {@link ChatModel} for the given API key and model slug. */
    public ChatModel create(String apiKey, String modelName) {
        return OpenAiChatModel.builder()
                .baseUrl(baseUrl)
                .apiKey(apiKey)
                .modelName(modelName)
                .temperature(DEFAULT_TEMPERATURE)
                .timeout(timeout)
                .maxRetries(1)
                .customHeaders(OPENROUTER_HEADERS)
                .build();
    }
}
