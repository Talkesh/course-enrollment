package com.assignment.enrollment.model;

import java.util.Objects;
import java.util.Set;

/** Stores a learner's identity and completed prerequisite courses. */
public final class Learner {
    /** Unique identifier of the learner. */
    private final String learnerId;

    /** Course IDs the learner has completed; stored as an immutable set. */
    private final Set<String> completedPrerequisiteIds;

    /**
     * Creates a learner with their identity and completed prerequisites.
     *
     * @param learnerId unique learner identifier
     * @param completedPrerequisiteIds completed course IDs
     * @throws IllegalArgumentException if learnerId is blank
     * @throws NullPointerException if completedPrerequisiteIds is null
     */
    public Learner(String learnerId, Set<String> completedPrerequisiteIds) {
        if (learnerId == null || learnerId.isBlank()) {
            throw new IllegalArgumentException("learnerId must not be blank");
        }
        this.learnerId = learnerId;
        this.completedPrerequisiteIds = Set.copyOf(
                Objects.requireNonNull(completedPrerequisiteIds, "completedPrerequisiteIds must not be null"));
    }

    /** Returns the learner's unique identifier. */
    public String getLearnerId() {
        return learnerId;
    }

    /** Returns the immutable set of completed course IDs. */
    public Set<String> getCompletedPrerequisiteIds() {
        return completedPrerequisiteIds;
    }

    /**
     * Compares this learner with another by ID and completed prerequisites.
     *
     * @param other object to compare with
     * @return true if the other object has the same learner data
     */
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Learner learner)) {
            return false;
        }
        return learnerId.equals(learner.learnerId)
                && completedPrerequisiteIds.equals(learner.completedPrerequisiteIds);
    }

    /**
     * Returns a hash code based on this learner's field values.
     *
     * @return this learner's hash code
     */
    @Override
    public int hashCode() {
        return Objects.hash(learnerId, completedPrerequisiteIds);
    }

    /**
     * Returns a readable representation of this learner and their data.
     *
     * @return this learner as a string
     */
    @Override
    public String toString() {
        return "Learner[learnerId=" + learnerId + ", completedPrerequisiteIds=" + completedPrerequisiteIds + "]";
    }
}
