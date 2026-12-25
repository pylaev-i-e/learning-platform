package ru.learningplatform.entity;

import java.time.Instant;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AssignmentTest {
    private static final Instant DEADLINE = Instant.parse("2026-01-01T00:00:00Z");
    private final Assignment assignment = new Assignment(new Lesson(), "Книга", "Надо описать поля", DEADLINE, 10);

    @Test
    void acceptsSubmissionsThroughDeadline() {
        assertFalse(assignment.isOverdue(DEADLINE));
        assertTrue(assignment.isOverdue(DEADLINE.plusSeconds(1)));
    }

    @Test
    void scoreMustBeBetweenZeroAndMaxScore() {
        assertFalse(assignment.acceptsScore(-1));
        assertTrue(assignment.acceptsScore(0));
        assertTrue(assignment.acceptsScore(10));
        assertFalse(assignment.acceptsScore(11));
    }
}
