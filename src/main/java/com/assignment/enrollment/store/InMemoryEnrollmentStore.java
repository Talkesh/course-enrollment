package com.assignment.enrollment.store;

import com.assignment.enrollment.model.CourseOffering;
import com.assignment.enrollment.model.Learner;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/** Keeps course enrollment data in memory for one course offering. */
public class InMemoryEnrollmentStore implements EnrollmentStore {
    /** The course offering managed by this store. */
    private final CourseOffering courseOffering;

    /** Learner profiles indexed by learner ID. */
    private final Map<String, Learner> learners = new HashMap<>();

    /** IDs of enrolled learners. */
    private final Set<String> enrolledLearnerIds = new LinkedHashSet<>();

    /** Waitlisted learner IDs in FIFO order. */
    private final List<String> waitlistedLearnerIds = new ArrayList<>();

    /**
     * Creates an in-memory store with no learner profiles initially loaded.
     *
     * @param courseOffering offering managed by this store
     */
    public InMemoryEnrollmentStore(CourseOffering courseOffering) {
        this(courseOffering, List.of());
    }

    /**
     * Creates an in-memory store with initial learner profiles.
     *
     * @param courseOffering offering managed by this store
     * @param learners learner profiles to load
     */
    public InMemoryEnrollmentStore(CourseOffering courseOffering, Collection<Learner> learners) {
        this.courseOffering = Objects.requireNonNull(courseOffering, "courseOffering must not be null");
        Objects.requireNonNull(learners, "learners must not be null").forEach(this::saveLearner);
    }

    /** {@inheritDoc} */
    @Override
    public Optional<CourseOffering> findCourseOffering() {
        return Optional.of(courseOffering);
    }

    /** {@inheritDoc} */
    @Override
    public Optional<Learner> findLearnerById(String learnerId) {
        return Optional.ofNullable(learners.get(requireId(learnerId)));
    }

    /** {@inheritDoc} */
    @Override
    public void saveLearner(Learner learner) {
        Objects.requireNonNull(learner, "learner must not be null");
        learners.put(learner.getLearnerId(), learner);
    }

    /** {@inheritDoc} */
    @Override
    public Set<String> getEnrolledLearnerIds() {
        return Set.copyOf(enrolledLearnerIds);
    }

    /** {@inheritDoc} */
    @Override
    public void addEnrolledLearner(String learnerId) {
        enrolledLearnerIds.add(requireId(learnerId));
    }

    /** {@inheritDoc} */
    @Override
    public void removeEnrolledLearner(String learnerId) {
        enrolledLearnerIds.remove(requireId(learnerId));
    }

    /** {@inheritDoc} */
    @Override
    public List<String> getWaitlistedLearnerIds() {
        return List.copyOf(waitlistedLearnerIds);
    }

    /** {@inheritDoc} */
    @Override
    public void addToWaitlist(String learnerId) {
        String id = requireId(learnerId);
        if (!waitlistedLearnerIds.contains(id)) {
            waitlistedLearnerIds.add(id);
        }
    }

    /** {@inheritDoc} */
    @Override
    public void removeFromWaitlist(String learnerId) {
        waitlistedLearnerIds.remove(requireId(learnerId));
    }

    /**
     * Checks that an ID is present and not blank.
     *
     * @param learnerId learner identifier to validate
     * @return the validated learner identifier
     * @throws IllegalArgumentException if learnerId is null or blank
     */
    private static String requireId(String learnerId) {
        if (learnerId == null || learnerId.isBlank()) {
            throw new IllegalArgumentException("learnerId must not be blank");
        }
        return learnerId;
    }
}
