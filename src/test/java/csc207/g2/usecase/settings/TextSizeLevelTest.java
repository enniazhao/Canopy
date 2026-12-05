package csc207.g2.usecase.settings;

import csc207.g2.entities.TextSize;
import org.junit.jupiter.api.Test;

import java.util.EnumSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TextSizeLevelTest {

    @Test
    void nullEntityMapsToDefault() {
        assertEquals(TextSizeLevel.DEFAULT, TextSizeLevel.fromEntity(null));
    }

    @Test
    void roundTripsEveryEntityValue() {
        Set<TextSizeLevel> mapped = EnumSet.noneOf(TextSizeLevel.class);
        for (TextSize size : TextSize.values()) {
            TextSizeLevel level = TextSizeLevel.fromEntity(size);
            assertEquals(size, level.toEntity());
            mapped.add(level);
        }
        assertEquals(EnumSet.allOf(TextSizeLevel.class), mapped);
    }
}
