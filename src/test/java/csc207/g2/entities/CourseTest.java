package csc207.g2.entities;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CourseTest {

    @Test
    void preservesNonblankCodeWhenItDoesNotMatchTheFormattingPattern() {
        Course course = new Course(42, "  INTRO-TO-CS  ", "Introduction to Computer Science");

        assertEquals("  INTRO-TO-CS  ", course.getFormattedCode());
    }

    @Test
    void onlyAnUndatedTermCountsAsOutsideTerms() {
        assertTrue(new Course(1, "Resource Hub", null, false, new Course.Term("Default Term", null, null))
                .isOutsideTerms());
        assertFalse(new Course(2, "CSC207H1F", null, false,
                new Course.Term("2026 Fall", "2026-05-04T04:00:00Z", null)).isOutsideTerms());
        // Unknown terms (e.g. from an older cache) are treated as ordinary classes.
        assertFalse(new Course(3, "CSC207H1F", null).isOutsideTerms());
    }
}
