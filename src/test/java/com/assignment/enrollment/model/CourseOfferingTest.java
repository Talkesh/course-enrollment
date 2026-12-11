package com.assignment.enrollment.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

/** Tests course offering validation, immutability, and capacity values. */
class CourseOfferingTest {
    /** Verifies that prerequisite IDs are copied and cannot be mutated through the getter. */
    @Test
    void copiesPrerequisiteIds() {
        Set<String> prerequisiteIds = new HashSet<>(Set.of("CS101"));

        CourseOffering offering = new CourseOffering("CS201", "Algorithms", 30, prerequisiteIds);
        prerequisiteIds.add("CS102");

        assertEquals(Set.of("CS101"), offering.getPrerequisiteIds());
        assertThrows(UnsupportedOperationException.class,
                () -> offering.getPrerequisiteIds().add("CS103"));
    }

    /** Verifies that an offering may have zero capacity. */
    @Test
    void allowsZeroCapacity() {
        CourseOffering offering = new CourseOffering("CS201", "Algorithms", 0, Set.of());

        assertEquals(0, offering.getCapacity());
    }

    /** Verifies that negative capacity is rejected. */
    @Test
    void rejectsNegativeCapacity() {
        assertThrows(IllegalArgumentException.class,
                () -> new CourseOffering("CS201", "Algorithms", -1, Set.of()));
    }

    /** Verifies that blank course IDs and names are rejected. */
    @Test
    void rejectsBlankCourseIdOrName() {
        assertThrows(IllegalArgumentException.class,
                () -> new CourseOffering(" ", "Algorithms", 30, Set.of()));
        assertThrows(IllegalArgumentException.class,
                () -> new CourseOffering("CS201", " ", 30, Set.of()));
    }
}
