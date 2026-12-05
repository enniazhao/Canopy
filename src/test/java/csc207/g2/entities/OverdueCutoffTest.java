package csc207.g2.entities;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OverdueCutoffTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 6, 15, 12, 0);

    @Test
    void earliestIncludedMatchesEachCutoffWindow() {
        assertEquals(NOW.minusWeeks(1), OverdueCutoff.ONE_WEEK.earliestIncluded(NOW));
        assertEquals(NOW.minusWeeks(2), OverdueCutoff.TWO_WEEKS.earliestIncluded(NOW));
        assertEquals(NOW.minusMonths(1), OverdueCutoff.ONE_MONTH.earliestIncluded(NOW));
        assertEquals(NOW.minusMonths(3), OverdueCutoff.THREE_MONTHS.earliestIncluded(NOW));
        assertNull(OverdueCutoff.NEVER.earliestIncluded(NOW));
    }

    @ParameterizedTest
    @EnumSource(value = OverdueCutoff.class, names = {"ONE_WEEK", "TWO_WEEKS", "ONE_MONTH", "THREE_MONTHS"})
    void finiteCutoffsHideStrictlyBeforeBoundary(OverdueCutoff cutoff) {
        LocalDateTime boundary = cutoff.earliestIncluded(NOW);

        assertTrue(cutoff.isHidden(boundary.minusSeconds(1), NOW));
        assertFalse(cutoff.isHidden(boundary, NOW));
        assertFalse(cutoff.isHidden(boundary.plusSeconds(1), NOW));
        assertFalse(cutoff.isHidden(null, NOW));
    }

    @Test
    void neverDoesNotHideOverdueOrUndatedTasks() {
        assertFalse(OverdueCutoff.NEVER.isHidden(NOW.minusYears(10), NOW));
        assertFalse(OverdueCutoff.NEVER.isHidden(null, NOW));
    }
}
