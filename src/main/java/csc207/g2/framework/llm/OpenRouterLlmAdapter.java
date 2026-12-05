package csc207.g2.framework.llm;

import csc207.g2.entities.AiProvider;
import csc207.g2.entities.Assignment;
import csc207.g2.entities.Configuration;
import csc207.g2.entities.StudyBreakdown;
import csc207.g2.usecase.ConfigLoader;
import csc207.g2.usecase.ai.LlmServiceException;
import csc207.g2.usecase.ai.LlmServiceInterface;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.response.ChatResponse;

import java.util.Collection;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

/**
 * Adapter implementing {@link LlmServiceInterface} using LangChain4j and OpenRouter.
 *
 * <p>Delegates model creation to a pluggable {@link LlmProviderStrategy} selected from the saved
 * {@link Configuration}, demonstrating both the Adapter and Strategy patterns while keeping
 * {@code usecase/} completely decoupled from LangChain4j and OpenRouter.
 */
public class OpenRouterLlmAdapter implements LlmServiceInterface {

    private final ConfigLoader configLoader;
    private final Map<AiProvider, LlmProviderStrategy> strategies;
    private final StudyBreakdownPromptBuilder promptBuilder;
    private final StudyBreakdownJsonParser parser;

    public OpenRouterLlmAdapter(ConfigLoader configLoader,
                                Collection<LlmProviderStrategy> strategies,
                                StudyBreakdownPromptBuilder promptBuilder,
                                StudyBreakdownJsonParser parser) {
        this.configLoader = Objects.requireNonNull(configLoader, "configLoader");
        this.promptBuilder = Objects.requireNonNull(promptBuilder, "promptBuilder");
        this.parser = Objects.requireNonNull(parser, "parser");
        this.strategies = new EnumMap<>(AiProvider.class);
        for (LlmProviderStrategy strategy : Objects.requireNonNull(strategies, "strategies")) {
            this.strategies.put(strategy.provider(), strategy);
        }
    }

    /** Creates an adapter pre-wired with the default OpenAI, Claude, and Gemini OpenRouter strategies. */
    public static OpenRouterLlmAdapter withDefaultStrategies(ConfigLoader configLoader) {
        OpenRouterChatModelFactory factory = new OpenRouterChatModelFactory();
        return new OpenRouterLlmAdapter(
                configLoader,
                List.of(
                        new OpenAiOpenRouterStrategy(factory),
                        new ClaudeOpenRouterStrategy(factory),
                        new GeminiOpenRouterStrategy(factory)
                ),
                new StudyBreakdownPromptBuilder(),
                new StudyBreakdownJsonParser()
        );
    }

    @Override
    public StudyBreakdown suggestSubtasks(Assignment assignment) {
        Objects.requireNonNull(assignment, "assignment");

        Configuration config = configLoader.loadConfig();
        String apiKey = config != null ? config.getOpenRouterApiKey() : null;
        if (apiKey == null || apiKey.isBlank()) {
            throw new LlmServiceException(
                    "No OpenRouter API key is configured. Add one in Settings → AI Study Assistant.");
        }

        AiProvider selectedProvider = config.effectiveAiProvider();
        LlmProviderStrategy strategy = strategies.get(selectedProvider);
        if (strategy == null) {
            throw new LlmServiceException("No LLM strategy is registered for " + selectedProvider.displayName() + ".");
        }

        ChatModel model = strategy.createChatModel(apiKey.strip());
        ChatResponse response = executeWithFallback(model, assignment, selectedProvider);
        String text = response != null && response.aiMessage() != null ? response.aiMessage().text() : null;
        return parser.parse(text);
    }

    private ChatResponse executeWithFallback(ChatModel model, Assignment assignment, AiProvider provider) {
        try {
            return model.chat(promptBuilder.buildStructuredRequest(assignment));
        } catch (RuntimeException primaryFailure) {
            if (isStructuredFormatRejection(primaryFailure)) {
                try {
                    return model.chat(promptBuilder.buildJsonPromptRequest(assignment));
                } catch (RuntimeException fallbackFailure) {
                    throw translateError(fallbackFailure, provider);
                }
            }
            throw translateError(primaryFailure, provider);
        }
    }

    private static boolean isStructuredFormatRejection(Throwable failure) {
        String msg = fullMessage(failure).toLowerCase(Locale.ROOT);
        return msg.contains("response_format") || msg.contains("json_schema") || msg.contains("structured output");
    }

    private static LlmServiceException translateError(RuntimeException failure, AiProvider provider) {
        if (failure instanceof LlmServiceException alreadyTranslated) {
            return alreadyTranslated;
        }
        String msg = fullMessage(failure);
        String lower = msg.toLowerCase(Locale.ROOT);
        if (lower.contains("401") || lower.contains("unauthorized") || lower.contains("invalid api key")
                || lower.contains("user not found")) {
            return new LlmServiceException(
                    "OpenRouter rejected your API key. Check your key in Settings → AI Study Assistant.", failure);
        }
        if (lower.contains("402") || lower.contains("insufficient credits") || lower.contains("payment required")) {
            return new LlmServiceException(
                    "Your OpenRouter account has insufficient credits for " + provider.displayName() + ".", failure);
        }
        if (lower.contains("429") || lower.contains("rate limit") || lower.contains("too many requests")) {
            return new LlmServiceException(
                    "OpenRouter rate limit reached for " + provider.displayName() + ". Please wait a moment and retry.",
                    failure);
        }
        if (lower.contains("timeout") || lower.contains("timed out")) {
            return new LlmServiceException(
                    "Timed out waiting for " + provider.displayName() + " via OpenRouter. Please try again.", failure);
        }
        return new LlmServiceException(
                "Couldn't reach " + provider.displayName() + " via OpenRouter: " + conciseMessage(failure), failure);
    }

    private static String fullMessage(Throwable throwable) {
        StringBuilder sb = new StringBuilder();
        Throwable current = throwable;
        while (current != null) {
            if (current.getMessage() != null && !current.getMessage().isBlank()) {
                if (!sb.isEmpty()) {
                    sb.append(" | ");
                }
                sb.append(current.getMessage());
            }
            current = current.getCause();
        }
        return sb.toString();
    }

    private static String conciseMessage(Throwable throwable) {
        String message = throwable.getMessage();
        if (message == null || message.isBlank()) {
            return throwable.getClass().getSimpleName();
        }
        String singleLine = message.replaceAll("\\s+", " ").strip();
        return singleLine.length() > 160 ? singleLine.substring(0, 157) + "..." : singleLine;
    }
}
