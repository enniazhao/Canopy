package csc207.g2.entities;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CourseTest {

    @Test
    void preservesNonblankCodeWhenItDoesNotMatchTheFormattingPattern() {
        Course course = new Course(42, "  INTRO-TO-CS  ", "Introduction to Computer Science");

        assertEquals("  INTRO-TO-CS  ", course.getFormattedCode());
    }
}
