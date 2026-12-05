package csc207.g2.framework.llm;

import csc207.g2.entities.AiModel;
import csc207.g2.entities.Assignment;
import csc207.g2.entities.Configuration;
import csc207.g2.entities.StudyBreakdown;
import csc207.g2.usecase.ai.LlmServiceException;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.request.ChatRequest;
import dev.langchain4j.model.chat.response.ChatResponse;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OpenRouterLlmAdapterTest {

    private static final String VALID_JSON = """
            {
              "summary": "Break down the lab into setup, coding, and verification.",
              "totalEstimatedMinutes": 90,
              "subtasks": [
                {"title": "Read specification", "notes": "List edge cases.", "estimatedMinutes": 20},
                {"title": "Implement solution", "notes": "Keep methods small.", "estimatedMinutes": 50},
                {"title": "Run test suite", "notes": "Verify all edge cases pass.", "estimatedMinutes": 20}
              ]
            }
            """;

    @Test
    void dispatchesToConfiguredModelStrategy() {
        Configuration config = new Configuration();
        config.setOpenRouterApiKey("  sk-or-v1-demo  ");
        config.setAiModel(AiModel.CLAUDE_OPUS_5_5);

        AtomicReference<AiModel> usedModel = new AtomicReference<>();
        AtomicReference<String> receivedKey = new AtomicReference<>();

        LlmProviderStrategy gpt = fakeStrategy(AiModel.GPT_6_1_TERRA, key -> request -> {
            usedModel.set(AiModel.GPT_6_1_TERRA);
            return responseOf(VALID_JSON);
        });
        LlmProviderStrategy claude = fakeStrategy(AiModel.CLAUDE_OPUS_5_5, key -> request -> {
            usedModel.set(AiModel.CLAUDE_OPUS_5_5);
            receivedKey.set(key);
            return responseOf(VALID_JSON);
        });
        LlmProviderStrategy gemini = fakeStrategy(AiModel.GEMINI_4_NEON, key -> request -> {
            usedModel.set(AiModel.GEMINI_4_NEON);
            return responseOf(VALID_JSON);
        });

        OpenRouterLlmAdapter adapter = new OpenRouterLlmAdapter(
                () -> config,
                List.of(gpt, claude, gemini),
                new StudyBreakdownPromptBuilder(),
                new StudyBreakdownJsonParser());

        StudyBreakdown breakdown = adapter.suggestSubtasks(sampleAssignment());

        assertEquals(AiModel.CLAUDE_OPUS_5_5, usedModel.get());
        assertEquals("sk-or-v1-demo", receivedKey.get());
        assertEquals(3, breakdown.subtasks().size());
        assertEquals(90, breakdown.totalEstimatedMinutes());

        // Swapping models requires zero changes to usecase/ or adapter logic.
        config.setAiModel(AiModel.GEMINI_4_NEON);
        adapter.suggestSubtasks(sampleAssignment());
        assertEquals(AiModel.GEMINI_4_NEON, usedModel.get());
    }

    @Test
    void fallsBackToPlainJsonPromptWhenProviderRejectsStructuredResponseFormat() {
        Configuration config = new Configuration();
        config.setOpenRouterApiKey("sk-or-v1-key");
        config.setAiModel(AiModel.GPT_6_1_TERRA);

        List<ChatRequest> receivedRequests = new ArrayList<>();
        LlmProviderStrategy strategy = fakeStrategy(AiModel.GPT_6_1_TERRA, key -> request -> {
            receivedRequests.add(request);
            if (request.responseFormat() != null) {
                throw new RuntimeException("400 Bad Request: response_format json_schema is not supported");
            }
            return responseOf("```json\n" + VALID_JSON + "\n```");
        });

        OpenRouterLlmAdapter adapter = new OpenRouterLlmAdapter(
                () -> config,
                List.of(strategy),
                new StudyBreakdownPromptBuilder(),
                new StudyBreakdownJsonParser());

        StudyBreakdown breakdown = adapter.suggestSubtasks(sampleAssignment());

        assertEquals(2, receivedRequests.size());
        assertNotNull(receivedRequests.get(0).responseFormat());
        assertNull(receivedRequests.get(1).responseFormat());
        assertEquals(3, breakdown.subtasks().size());
    }

    @Test
    void translatesUnauthorizedAndRateLimitErrorsToFriendlyMessages() {
        Configuration config = new Configuration();
        config.setOpenRouterApiKey("sk-or-v1-bad");
        config.setAiModel(AiModel.GPT_6_1_TERRA);

        OpenRouterLlmAdapter unauthorizedAdapter = new OpenRouterLlmAdapter(
                () -> config,
                List.of(fakeStrategy(AiModel.GPT_6_1_TERRA, key -> request -> {
                    throw new RuntimeException("HTTP 401 Unauthorized: User not found");
                })),
                new StudyBreakdownPromptBuilder(),
                new StudyBreakdownJsonParser());

        LlmServiceException authEx = assertThrows(
                LlmServiceException.class, () -> unauthorizedAdapter.suggestSubtasks(sampleAssignment()));
        assertTrue(authEx.getMessage().contains("OpenRouter rejected your API key"));

        OpenRouterLlmAdapter rateLimitAdapter = new OpenRouterLlmAdapter(
                () -> config,
                List.of(fakeStrategy(AiModel.GPT_6_1_TERRA, key -> request -> {
                    throw new RuntimeException("HTTP 429 Too Many Requests");
                })),
                new StudyBreakdownPromptBuilder(),
                new StudyBreakdownJsonParser());

        LlmServiceException rateEx = assertThrows(
                LlmServiceException.class, () -> rateLimitAdapter.suggestSubtasks(sampleAssignment()));
        assertTrue(rateEx.getMessage().contains("rate limit"));
    }

    @Test
    void parserHandlesFencedJsonAndRejectsEmptyOrMalformedPayloads() {
        StudyBreakdownJsonParser parser = new StudyBreakdownJsonParser();

        StudyBreakdown parsed = parser.parse("Here is your plan:\n```json\n" + VALID_JSON + "\n```");
        assertEquals(3, parsed.subtasks().size());

        assertThrows(LlmServiceException.class, () -> parser.parse(""));
        assertThrows(LlmServiceException.class, () -> parser.parse("{not json"));
        assertThrows(LlmServiceException.class, () -> parser.parse("{\"summary\":\"ok\",\"subtasks\":[]}"));
    }

    @Test
    void promptBuilderStripsHtmlFromCanvasDescriptions() {
        StudyBreakdownPromptBuilder builder = new StudyBreakdownPromptBuilder();
        Assignment assignment = sampleAssignment();
        assignment.setDescription("<div><p>Implement <b>AVL Tree</b></p><ul><li>Insert</li><li>Delete</li></ul></div>");

        String prompt = builder.buildUserPrompt(assignment);

        assertFalse(prompt.contains("<div>"));
        assertFalse(prompt.contains("<b>"));
        assertTrue(prompt.contains("Implement AVL Tree"));
        assertTrue(prompt.contains("- Insert"));
        assertTrue(prompt.contains("Course weight: 15.0%"));
    }

    @Test
    void defaultStrategiesCoverEveryModelWithExpectedOpenRouterIds() {
        OpenRouterChatModelFactory factory = new OpenRouterChatModelFactory();
        List<LlmProviderStrategy> strategies = OpenRouterModelStrategy.forAllModels(factory);

        assertEquals(AiModel.values().length, strategies.size());
        Map<AiModel, String> ids = new EnumMap<>(AiModel.class);
        for (LlmProviderStrategy strategy : strategies) {
            ids.put(strategy.model(), strategy.modelName());
        }
        assertEquals(Map.of(
                AiModel.GPT_6_SOL, "openai/gpt-6-sol",
                AiModel.GPT_6_ASTRA, "openai/gpt-6-astra",
                AiModel.GPT_6_1_TERRA, "openai/gpt-6.1-terra",
                AiModel.GPT_6_1_SOL, "openai/gpt-6.1-sol",
                AiModel.GPT_6_2_SOL, "openai/gpt-6.2-sol",
                AiModel.GPT_6_2_ASTRA, "openai/gpt-6.2-astra",
                AiModel.GEMINI_4_CARBON, "google/gemini-4-carbon",
                AiModel.GEMINI_4_NEON, "google/gemini-4-neon",
                AiModel.CLAUDE_SONNET_5, "anthropic/claude-sonnet-5",
                AiModel.CLAUDE_OPUS_5_5, "anthropic/claude-opus-5.5"), ids);
        assertEquals(AiModel.GPT_6_1_TERRA, AiModel.DEFAULT);
    }

    private static Assignment sampleAssignment() {
        Assignment assignment = new Assignment();
        assignment.setName("Assignment 2");
        assignment.setDescription("Build a balanced tree.");
        assignment.setDueDate("2026-12-07");
        assignment.setPoints(50f);
        assignment.setGroupWeight(15f);
        return assignment;
    }

    private static ChatResponse responseOf(String text) {
        return ChatResponse.builder().aiMessage(AiMessage.from(text)).build();
    }

    private static LlmProviderStrategy fakeStrategy(
            AiModel model,
            java.util.function.Function<String, java.util.function.Function<ChatRequest, ChatResponse>> handlerFactory) {
        return new LlmProviderStrategy() {
            @Override
            public AiModel model() {
                return model;
            }

            @Override
            public String modelName() {
                return OpenRouterModelStrategy.openRouterModelId(model);
            }

            @Override
            public ChatModel createChatModel(String apiKey) {
                java.util.function.Function<ChatRequest, ChatResponse> handler = handlerFactory.apply(apiKey);
                return new ChatModel() {
                    @Override
                    public ChatResponse chat(ChatRequest chatRequest) {
                        return handler.apply(chatRequest);
                    }
                };
            }
        };
    }
}
