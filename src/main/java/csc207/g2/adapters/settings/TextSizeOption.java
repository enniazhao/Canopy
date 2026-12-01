package csc207.g2.adapters.settings;

import csc207.g2.usecase.settings.TextSizeLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** The text size choices shown in Settings. */
@RequiredArgsConstructor
public enum TextSizeOption {
    SMALL("Small", -1, TextSizeLevel.SMALL),
    MEDIUM("Default", 0, TextSizeLevel.MEDIUM),
    LARGE("Large", 2, TextSizeLevel.LARGE),
    EXTRA_LARGE("Extra large", 4, TextSizeLevel.EXTRA_LARGE);

    public static final TextSizeOption DEFAULT = MEDIUM;

    private final String label;
    /** Points added to (or taken from) the standard text size; headings grow along with it. */
    @Getter
    private final int pointOffset;
    @Getter
    private final TextSizeLevel level;

    public static TextSizeOption fromLevel(TextSizeLevel level) {
        if (level == null) {
            return DEFAULT;
        }
        for (TextSizeOption option : values()) {
            if (option.level == level) {
                return option;
            }
        }
        return DEFAULT;
    }

    @Override
    public String toString() {
        return label;
    }
}
