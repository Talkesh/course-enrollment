package com.assignment.enrollment.service;

import com.assignment.enrollment.enums.EnrollmentOperationsEnum;
import com.assignment.enrollment.model.CourseOffering;
import com.assignment.enrollment.model.Learner;
import com.assignment.enrollment.store.EnrollmentStore;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/** Applies enrollment, drop, eligibility, and waitlist-promotion rules. */
public class EnrollmentService {
    /** Storage used to read and update enrollment state. */
    private final EnrollmentStore store;

    /**
     * Creates the service using the given enrollment store.
     *
     * @param store storage for learner and course enrollment data
     * @throws NullPointerException if store is null
     */
    public EnrollmentService(EnrollmentStore store) {
        this.store = Objects.requireNonNull(store, "store must not be null");
    }

    /**
     * Enrolls an eligible learner or adds them to the waitlist.
     *
     * @param learnerId learner requesting enrollment
     * @return the outcome of the enrollment request
     */
    public EnrollmentOperationsEnum enroll(String learnerId) {

        if (Objects.isNull(learnerId) || learnerId.isBlank()) {
            return EnrollmentOperationsEnum.INVALID_REQUEST;
        }

        CourseOffering offering = store.findCourseOffering().orElse(null);
        if (Objects.isNull(offering)) {
            return EnrollmentOperationsEnum.OFFERING_NOT_FOUND;
        }

        Learner learner = store.findLearnerById(learnerId).orElse(null);
        if (Objects.isNull(learner)) {
            return EnrollmentOperationsEnum.LEARNER_NOT_FOUND;
        }

        Set<String> enrolledLearnerIds = store.getEnrolledLearnerIds();
        if (enrolledLearnerIds.contains(learnerId)) {
            return EnrollmentOperationsEnum.ALREADY_ENROLLED;
        }

        List<String> waitlistedLearnerIds = store.getWaitlistedLearnerIds();
        if (waitlistedLearnerIds.contains(learnerId)) {
            return EnrollmentOperationsEnum.ALREADY_WAITLISTED;
        }

        if (!isEligible(learner, offering)) {
            return EnrollmentOperationsEnum.INELIGIBLE;
        }

        if (enrolledLearnerIds.size() < offering.getCapacity() && waitlistedLearnerIds.isEmpty()) {
            store.addEnrolledLearner(learnerId);
            return EnrollmentOperationsEnum.ENROLLED;
        }

        store.addToWaitlist(learnerId);
        promoteAvailableSeats(offering);

        return store.getEnrolledLearnerIds().contains(learnerId)
                ? EnrollmentOperationsEnum.ENROLLED
                : EnrollmentOperationsEnum.WAITLISTED;
    }

    /**
     * Drops an enrolled learner and promotes eligible waitlisted learners if seats open.
     *
     * @param learnerId learner requesting to drop
     * @return the outcome of the drop request
     */
    public EnrollmentOperationsEnum drop(String learnerId) {
        if (Objects.isNull(learnerId) || learnerId.isBlank()) {
            return EnrollmentOperationsEnum.INVALID_REQUEST;
        }

        if (store.findLearnerById(learnerId).isEmpty()) {
            return EnrollmentOperationsEnum.LEARNER_NOT_FOUND;
        }

        CourseOffering offering = store.findCourseOffering().orElse(null);
        if (Objects.isNull(offering)) {
            return EnrollmentOperationsEnum.OFFERING_NOT_FOUND;
        }

        if (!store.getEnrolledLearnerIds().contains(learnerId)) {
            return EnrollmentOperationsEnum.NOT_ENROLLED;
        }

        store.removeEnrolledLearner(learnerId);
        promoteAvailableSeats(offering);
        return EnrollmentOperationsEnum.DROPPED;
    }

    /**
     * Fills open seats from the waitlist, retaining ineligible learners in queue order.
     *
     * @param offering course offering whose capacity determines available seats
     */
    private void promoteAvailableSeats(CourseOffering offering) {
        while (store.getEnrolledLearnerIds().size() < offering.getCapacity()) {
            boolean promoted = false;
            for (String learnerId : store.getWaitlistedLearnerIds()) {
                Learner learner = store.findLearnerById(learnerId).orElse(null);
                if (Objects.isNull(learner) || !isEligible(learner, offering)) {
                    continue;
                }

                store.removeFromWaitlist(learnerId);
                store.addEnrolledLearner(learnerId);
                promoted = true;
                break;
            }

            if (!promoted) {
                return;
            }
        }
    }

    /**
     * Checks whether a learner has completed every prerequisite for the offering.
     *
     * @param learner learner being checked
     * @param offering offering whose prerequisites are required
     * @return true if all required prerequisites are complete
     */
    private static boolean isEligible(Learner learner, CourseOffering offering) {
        return learner.getCompletedPrerequisiteIds().containsAll(offering.getPrerequisiteIds());
    }
}
