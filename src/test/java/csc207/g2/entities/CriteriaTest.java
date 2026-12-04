package csc207.g2.entities;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class CriteriaTest {

    @Test
    void defaultsToAllCoursesAndStatusesWithNoSearchOrderedByDueDate() {
        Criteria criteria = new Criteria();

        assertNull(criteria.getCourseId());
        assertEquals(Criteria.StatusFilter.ALL, criteria.getStatusFilter());
        assertEquals("", criteria.getSearchQuery());
        assertEquals(Criteria.SortOption.DUE_DATE, criteria.getSortOption());
    }

    @ParameterizedTest
    @EnumSource(Criteria.StatusFilter.class)
    void retainsEachSupportedStatusFilter(Criteria.StatusFilter status) {
        Criteria criteria = new Criteria(42, status, "essay", Criteria.SortOption.NAME);

        assertEquals(42, criteria.getCourseId());
        assertEquals(status, criteria.getStatusFilter());
        assertEquals("essay", criteria.getSearchQuery());
        assertEquals(Criteria.SortOption.NAME, criteria.getSortOption());

        Criteria defaults = new Criteria();
        defaults.setStatusFilter(status);
        assertEquals(status, defaults.getStatusFilter());
    }

    @ParameterizedTest
    @EnumSource(Criteria.SortOption.class)
    void retainsEachSupportedSortOption(Criteria.SortOption sort) {
        Criteria criteria = new Criteria(Criteria.PERSONAL_COURSE_ID,
                Criteria.StatusFilter.UPCOMING, "study", sort);

        assertEquals(Criteria.PERSONAL_COURSE_ID, criteria.getCourseId());
        assertEquals(Criteria.StatusFilter.UPCOMING, criteria.getStatusFilter());
        assertEquals("study", criteria.getSearchQuery());
        assertEquals(sort, criteria.getSortOption());

        Criteria defaults = new Criteria();
        defaults.setSortOption(sort);
        assertEquals(sort, defaults.getSortOption());
    }
}
