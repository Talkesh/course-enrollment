package com.assignment.enrollment.model;

import java.util.Objects;
import java.util.Set;

/**
 * Describes one course offering, its enrollment capacity, and its prerequisites.
 */
public final class CourseOffering {

    /** Unique identifier of the course. */
    private final String courseId;

    /** Display name of the course. */
    private final String courseName;

    /** Maximum number of learners who may enroll. */
    private final int capacity;

    /** Courses that a learner must complete before enrolling. */
    private final Set<String> prerequisiteIds;

    /**
     * Creates a course offering with its identity, capacity, and prerequisites.
     *
     * @param courseId unique course identifier
     * @param courseName display name of the course
     * @param capacity maximum enrollment capacity; must not be negative
     * @param prerequisiteIds required course IDs; copied into an immutable set
     * @throws IllegalArgumentException if the ID or name is blank, or capacity is negative
     * @throws NullPointerException if prerequisiteIds is null
     */
    public CourseOffering(String courseId, String courseName, int capacity, Set<String> prerequisiteIds) {
        if (courseId == null || courseId.isBlank()) {
            throw new IllegalArgumentException("courseId must not be blank");
        }
        if (courseName == null || courseName.isBlank()) {
            throw new IllegalArgumentException("courseName must not be blank");
        }
        if (capacity < 0) {
            throw new IllegalArgumentException("capacity must not be negative");
        }
        this.courseId = courseId;
        this.courseName = courseName;
        this.capacity = capacity;
        this.prerequisiteIds = Set.copyOf(
                Objects.requireNonNull(prerequisiteIds, "prerequisiteIds must not be null"));
    }

    /** Returns the unique identifier of this course. */
    public String getCourseId() {
        return courseId;
    }

    /** Returns the display name of this course. */
    public String getCourseName() {
        return courseName;
    }

    /** Returns the maximum number of learners who may enroll. */
    public int getCapacity() {
        return capacity;
    }

    /** Returns the immutable set of prerequisite course IDs. */
    public Set<String> getPrerequisiteIds() {
        return prerequisiteIds;
    }

    /**
     * Compares this offering with another by all of its field values.
     *
     * @param other object to compare with
     * @return true if the other object is an equal course offering
     */
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof CourseOffering offering)) {
            return false;
        }
        return capacity == offering.capacity
                && courseId.equals(offering.courseId)
                && courseName.equals(offering.courseName)
                && prerequisiteIds.equals(offering.prerequisiteIds);
    }

    /**
     * Returns a hash code based on all of this offering's field values.
     *
     * @return this offering's hash code
     */
    @Override
    public int hashCode() {
        return Objects.hash(courseId, courseName, capacity, prerequisiteIds);
    }

    /**
     * Returns a readable representation of this offering and its fields.
     *
     * @return this offering as a string
     */
    @Override
    public String toString() {
        return "CourseOffering[courseId=" + courseId
                + ", courseName=" + courseName
                + ", capacity=" + capacity
                + ", prerequisiteIds=" + prerequisiteIds + "]";
    }
}
