package com.assignment.enrollment.store;

import com.assignment.enrollment.model.CourseOffering;
import com.assignment.enrollment.model.Learner;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/** Defines storage operations used by course enrollment and waitlist services. */
public interface EnrollmentStore {
    /**
     * Finds the course offering managed by this store.
     *
     * @return the offering, or empty if none is configured
     */
    Optional<CourseOffering> findCourseOffering();

    /**
     * Finds a learner by ID.
     *
     * @param learnerId learner identifier to look up
     * @return the learner, or empty if no learner has that ID
     */
    Optional<Learner> findLearnerById(String learnerId);

    /**
     * Adds or replaces a learner's stored data.
     *
     * @param learner learner data to store
     */
    void saveLearner(Learner learner);

    /**
     * Returns the IDs of all currently enrolled learners.
     *
     * @return a snapshot of enrolled learner IDs
     */
    Set<String> getEnrolledLearnerIds();

    /**
     * Records a learner as enrolled.
     *
     * @param learnerId learner identifier to add
     */
    void addEnrolledLearner(String learnerId);

    /**
     * Removes a learner from the enrolled learners.
     *
     * @param learnerId learner identifier to remove
     */
    void removeEnrolledLearner(String learnerId);

    /**
     * Returns waitlisted learner IDs in FIFO order.
     *
     * @return a snapshot of the waitlist
     */
    List<String> getWaitlistedLearnerIds();

    /**
     * Adds a learner to the end of the waitlist.
     *
     * @param learnerId learner identifier to add
     */
    void addToWaitlist(String learnerId);

    /**
     * Removes a learner from the waitlist.
     *
     * @param learnerId learner identifier to remove
     */
    void removeFromWaitlist(String learnerId);
}
