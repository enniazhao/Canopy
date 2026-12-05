package csc207.g2.framework.llm;

import csc207.g2.entities.Assignment;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.request.ChatRequest;
import dev.langchain4j.model.chat.request.ResponseFormat;
import dev.langchain4j.model.chat.request.ResponseFormatType;
import dev.langchain4j.model.chat.request.json.JsonArraySchema;
import dev.langchain4j.model.chat.request.json.JsonObjectSchema;
import dev.langchain4j.model.chat.request.json.JsonSchema;

/**
 * Builds LangChain4j {@link ChatRequest} payloads and JSON output schemas for breaking down
 * Canvas assignments into actionable study subtasks.
 */
public class StudyBreakdownPromptBuilder {

    private static final int MAX_DESCRIPTION_CHARS = 4000;

    private static final String SYSTEM_PROMPT = """
            You are an academic study coach helping a university student break down an assignment
            into concrete, actionable study subtasks with realistic time estimates.
            Produce 3 to 7 focused steps in logical order from understanding requirements to final review.
            Respond strictly with a single JSON object matching this exact structure:
            {
              "summary": "One concise sentence summarizing the overall approach.",
              "totalEstimatedMinutes": 150,
              "subtasks": [
                {
                  "title": "Short action-oriented task title (under 80 chars)",
                  "notes": "One or two concrete tips or deliverables for this step.",
                  "estimatedMinutes": 30
                }
              ]
            }
            Do not include markdown code fences or any text outside the JSON object.
            """;

    private static final ResponseFormat STRUCTURED_RESPONSE_FORMAT = ResponseFormat.builder()
            .type(ResponseFormatType.JSON)
            .jsonSchema(JsonSchema.builder()
                    .name("StudyBreakdown")
                    .rootElement(JsonObjectSchema.builder()
                            .addStringProperty("summary", "Brief one-sentence study strategy summary")
                            .addIntegerProperty("totalEstimatedMinutes", "Total estimated effort in minutes")
                            .addProperty("subtasks", JsonArraySchema.builder()
                                    .description("Ordered list of 3 to 7 concrete study subtasks")
                                    .items(JsonObjectSchema.builder()
                                            .addStringProperty("title", "Short actionable subtask title")
                                            .addStringProperty("notes", "Concrete guidance for this step")
                                            .addIntegerProperty("estimatedMinutes", "Effort estimate in minutes")
                                            .required("title", "notes", "estimatedMinutes")
                                            .additionalProperties(false)
                                            .build())
                                    .build())
                            .required("summary", "totalEstimatedMinutes", "subtasks")
                            .additionalProperties(false)
                            .build())
                    .build())
            .build();

    /** Builds a {@link ChatRequest} using LangChain4j's structured JSON schema {@link ResponseFormat}. */
    public ChatRequest buildStructuredRequest(Assignment assignment) {
        return ChatRequest.builder()
                .messages(SystemMessage.from(SYSTEM_PROMPT), UserMessage.from(buildUserPrompt(assignment)))
                .responseFormat(STRUCTURED_RESPONSE_FORMAT)
                .build();
    }

    /** Builds a plain JSON-instructed {@link ChatRequest} without strict schema enforcement (fallback). */
    public ChatRequest buildJsonPromptRequest(Assignment assignment) {
        return ChatRequest.builder()
                .messages(SystemMessage.from(SYSTEM_PROMPT), UserMessage.from(buildUserPrompt(assignment)))
                .build();
    }

    String buildUserPrompt(Assignment assignment) {
        StringBuilder sb = new StringBuilder();
        sb.append("Break down the following assignment into study subtasks with effort estimates:\n");
        sb.append("Title: ").append(safeText(assignment.getName())).append('\n');
        if (assignment.getDueDate() != null && !assignment.getDueDate().isBlank()) {
            sb.append("Due date: ").append(assignment.getDueDate().strip()).append('\n');
        }
        if (assignment.getPoints() > 0) {
            sb.append("Points possible: ").append(assignment.getPoints()).append('\n');
        }
        if (assignment.getGroupWeight() > 0) {
            sb.append("Course weight: ").append(assignment.getGroupWeight()).append("%\n");
        }
        String cleanDescription = stripHtml(assignment.getDescription());
        if (!cleanDescription.isEmpty()) {
            if (cleanDescription.length() > MAX_DESCRIPTION_CHARS) {
                cleanDescription = cleanDescription.substring(0, MAX_DESCRIPTION_CHARS) + "...";
            }
            sb.append("Description:\n").append(cleanDescription).append('\n');
        } else {
            sb.append("Description: (none provided — infer typical steps from the assignment title)\n");
        }
        return sb.toString();
    }

    private static String safeText(String value) {
        return value == null ? "" : value.strip();
    }

    static String stripHtml(String html) {
        if (html == null || html.isBlank()) {
            return "";
        }
        String text = html
                .replaceAll("(?is)<(script|style)[^>]*>.*?</\\1>", "")
                .replaceAll("(?i)<br\\s*/?>", "\n")
                .replaceAll("(?i)</p>", "\n\n")
                .replaceAll("(?i)</div>", "\n")
                .replaceAll("(?i)</li>", "\n")
                .replaceAll("(?i)<li[^>]*>", "- ")
                .replaceAll("<[^>]+>", "")
                .replace("&nbsp;", " ")
                .replace("&amp;", "&")
                .replace("&lt;", "<")
                .replace("&gt;", ">")
                .replace("&quot;", "\"")
                .replace("&#39;", "'");
        return text.replaceAll("\n{3,}", "\n\n").strip();
    }
}
