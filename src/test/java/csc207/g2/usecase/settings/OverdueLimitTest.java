package csc207.g2.usecase.settings;

import csc207.g2.entities.OverdueCutoff;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OverdueLimitTest {

    @Test
    void nullEntityMapsToDefault() {
        assertEquals(OverdueLimit.DEFAULT, OverdueLimit.fromEntity(null));
    }

    @Test
    void roundTripsEveryEntityValue() {
        Set<OverdueLimit> mapped = EnumSet.noneOf(OverdueLimit.class);
        for (OverdueCutoff cutoff : OverdueCutoff.values()) {
            OverdueLimit limit = OverdueLimit.fromEntity(cutoff);
            assertEquals(cutoff, limit.toEntity());
            mapped.add(limit);
        }
        assertEquals(EnumSet.allOf(OverdueLimit.class), mapped);
    }

    @Test
    void delegatesVisibilityCheckToEntityCutoff() {
        LocalDateTime now = LocalDateTime.of(2026, 6, 15, 12, 0);

        assertTrue(OverdueLimit.TWO_WEEKS.isHidden(now.minusWeeks(2).minusSeconds(1), now));
        assertFalse(OverdueLimit.TWO_WEEKS.isHidden(now.minusWeeks(2), now));
        assertFalse(OverdueLimit.NEVER.isHidden(now.minusYears(5), now));
    }
}
