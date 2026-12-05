package csc207.g2.usecase.settings;

import csc207.g2.entities.TextSize;

/**
 * Use-case representation of the text size setting so adapters and views do not depend on entities.
 */
public enum TextSizeLevel {
    SMALL(TextSize.SMALL),
    MEDIUM(TextSize.MEDIUM),
    LARGE(TextSize.LARGE),
    EXTRA_LARGE(TextSize.EXTRA_LARGE);

    public static final TextSizeLevel DEFAULT = MEDIUM;

    private final TextSize size;

    TextSizeLevel(TextSize size) {
        this.size = size;
    }

    public TextSize toEntity() {
        return size;
    }

    public static TextSizeLevel fromEntity(TextSize size) {
        if (size == null) {
            return DEFAULT;
        }
        return switch (size) {
            case SMALL -> SMALL;
            case MEDIUM -> MEDIUM;
            case LARGE -> LARGE;
            case EXTRA_LARGE -> EXTRA_LARGE;
        };
    }
}
