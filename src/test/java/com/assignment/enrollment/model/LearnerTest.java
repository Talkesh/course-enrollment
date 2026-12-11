package com.assignment.enrollment.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

/** Tests learner validation, immutability, and value equality. */
class LearnerTest {
    /** Verifies that prerequisite data is copied and cannot be mutated through the getter. */
    @Test
    void copiesCompletedPrerequisites() {
        Set<String> completedPrerequisites = new HashSet<>(Set.of("CS101"));

        Learner learner = new Learner("learner-1", completedPrerequisites);
        completedPrerequisites.add("CS102");

        assertEquals(Set.of("CS101"), learner.getCompletedPrerequisiteIds());
        assertThrows(UnsupportedOperationException.class,
                () -> learner.getCompletedPrerequisiteIds().add("CS103"));
    }

    /** Verifies that a blank learner ID is rejected. */
    @Test
    void rejectsBlankLearnerId() {
        assertThrows(IllegalArgumentException.class, () -> new Learner(" ", Set.of()));
    }

    /** Verifies that a null prerequisite set is rejected. */
    @Test
    void rejectsNullPrerequisiteSet() {
        assertThrows(NullPointerException.class, () -> new Learner("learner-1", null));
    }

    /** Verifies that learners with equal values compare equally. */
    @Test
    void comparesLearnersByValue() {
        Learner first = new Learner("learner-1", Set.of("CS101"));
        Learner second = new Learner("learner-1", Set.of("CS101"));

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }
}
