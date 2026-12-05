package csc207.g2.entities;

// config file, aka setting file

import lombok.Data;

@Data public class Configuration {

    private String apiKey;
    private String canvasDomain;
    private OverdueCutoff overdueCutoff = OverdueCutoff.DEFAULT;
    private TextSize textSize = TextSize.DEFAULT;
    private String openRouterApiKey;
    private AiModel aiModel = AiModel.DEFAULT;

    /** Returns the saved overdue cutoff, defaulting to one month when unset. */
    public OverdueCutoff effectiveOverdueCutoff() {
        return overdueCutoff != null ? overdueCutoff : OverdueCutoff.DEFAULT;
    }

    /** Returns the saved text size, defaulting to medium when unset. */
    public TextSize effectiveTextSize() {
        return textSize != null ? textSize : TextSize.DEFAULT;
    }

    /** Returns the saved AI model, defaulting to {@link AiModel#DEFAULT} when unset or no longer supported. */
    public AiModel effectiveAiModel() {
        return aiModel != null ? aiModel : AiModel.DEFAULT;
    }

    /** Returns a separate configuration with the same credentials and preferences, for saving a change. */
    public Configuration copy() {
        Configuration copy = new Configuration();
        copy.setApiKey(apiKey);
        copy.setCanvasDomain(canvasDomain);
        copy.setOverdueCutoff(overdueCutoff);
        copy.setTextSize(textSize);
        copy.setOpenRouterApiKey(openRouterApiKey);
        copy.setAiModel(aiModel);
        return copy;
    }

}
