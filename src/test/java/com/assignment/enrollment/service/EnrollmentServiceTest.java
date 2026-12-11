package com.assignment.enrollment.service;

import static com.assignment.enrollment.enums.EnrollmentOperationsEnum.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.assignment.enrollment.model.CourseOffering;
import com.assignment.enrollment.model.Learner;
import com.assignment.enrollment.store.InMemoryEnrollmentStore;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Tests enrollment, dropping, and FIFO waitlist-promotion rules. */
class EnrollmentServiceTest {
    /** Prerequisite required by the test course offering. */
    private static final String PREREQUISITE = "CS101";

    /** In-memory store shared by each test setup. */
    private InMemoryEnrollmentStore store;

    /** Service under test. */
    private EnrollmentService service;

    /** Creates a fresh course offering, store, and service for each test. */
    @BeforeEach
    void setUp() {
        CourseOffering offering = new CourseOffering("CS201", "Algorithms", 1, Set.of(PREREQUISITE));
        store = new InMemoryEnrollmentStore(offering);
        service = new EnrollmentService(store);
    }

    /** Verifies enrollment when a seat is available. */
    @Test
    void enrollsEligibleLearnerWhenCapacityIsAvailable() {
        store.saveLearner(eligibleLearner("A"));

        assertEquals(ENROLLED, service.enroll("A"));
        assertEquals(Set.of("A"), store.getEnrolledLearnerIds());
    }

    /** Verifies waitlisting at capacity and prevents duplicate requests. */
    @Test
    void waitlistsEligibleLearnerWhenFullAndDoesNotDuplicateRequests() {
        store.saveLearner(eligibleLearner("A"));
        store.saveLearner(eligibleLearner("B"));
        store.saveLearner(eligibleLearner("C"));
        service.enroll("A");

        assertEquals(WAITLISTED, service.enroll("B"));
        assertEquals(ALREADY_WAITLISTED, service.enroll("B"));
        assertEquals(ALREADY_ENROLLED, service.enroll("A"));
        assertEquals(List.of("B"), store.getWaitlistedLearnerIds());
    }

    /** Verifies that promotion skips but retains an ineligible learner. */
    @Test
    void skipsAndRetainsIneligibleLearnerWhilePromotingNextEligibleLearner() {
        store.saveLearner(eligibleLearner("A"));
        store.saveLearner(eligibleLearner("B"));
        store.saveLearner(eligibleLearner("C"));
        service.enroll("A");
        service.enroll("B");
        service.enroll("C");
        store.saveLearner(new Learner("B", Set.of()));

        assertEquals(DROPPED, service.drop("A"));

        assertEquals(Set.of("C"), store.getEnrolledLearnerIds());
        assertEquals(List.of("B"), store.getWaitlistedLearnerIds());
    }

    /** Verifies that an all-ineligible queue stays unchanged and the seat stays open. */
    @Test
    void keepsWaitlistOrderAndVacantSeatWhenNoWaitlistedLearnerIsEligible() {
        store.saveLearner(eligibleLearner("A"));
        store.saveLearner(eligibleLearner("B"));
        store.saveLearner(eligibleLearner("C"));
        service.enroll("A");
        service.enroll("B");
        service.enroll("C");
        store.saveLearner(new Learner("B", Set.of()));
        store.saveLearner(new Learner("C", Set.of()));

        assertEquals(DROPPED, service.drop("A"));

        assertEquals(Set.of(), store.getEnrolledLearnerIds());
        assertEquals(List.of("B", "C"), store.getWaitlistedLearnerIds());
    }

    /** Verifies that a new request joins at the tail before normal promotion runs. */
    @Test
    void appendsNewLearnerThenPromotesEarliestEligibleFromExistingWaitlist() {
        store.saveLearner(eligibleLearner("A"));
        store.saveLearner(eligibleLearner("B"));
        store.saveLearner(eligibleLearner("C"));
        service.enroll("A");
        service.enroll("B");
        store.saveLearner(new Learner("B", Set.of()));
        service.drop("A");

        assertEquals(Set.of(), store.getEnrolledLearnerIds());
        assertEquals(List.of("B"), store.getWaitlistedLearnerIds());
        assertEquals(ENROLLED, service.enroll("C"));

        assertEquals(Set.of("C"), store.getEnrolledLearnerIds());
        assertEquals(List.of("B"), store.getWaitlistedLearnerIds());
    }

    /** Verifies that invalid and repeated drops do not corrupt enrollment state. */
    @Test
    void repeatedOrNonEnrolledDropsDoNotChangeWaitlist() {
        store.saveLearner(eligibleLearner("A"));
        store.saveLearner(eligibleLearner("B"));
        service.enroll("A");
        service.enroll("B");

        assertEquals(NOT_ENROLLED, service.drop("B"));
        assertEquals(DROPPED, service.drop("A"));
        assertEquals(NOT_ENROLLED, service.drop("A"));
        assertEquals(Set.of("B"), store.getEnrolledLearnerIds());
        assertEquals(List.of(), store.getWaitlistedLearnerIds());
    }

    /** Verifies that an eligible learner can enroll again after dropping. */
    @Test
    void allowsReenrollmentAfterDropWhenCapacityIsAvailable() {
        store.saveLearner(eligibleLearner("A"));

        assertEquals(ENROLLED, service.enroll("A"));
        assertEquals(DROPPED, service.drop("A"));
        assertEquals(ENROLLED, service.enroll("A"));

        assertEquals(Set.of("A"), store.getEnrolledLearnerIds());
        assertEquals(List.of(), store.getWaitlistedLearnerIds());
    }

    /** Verifies that successive openings promote multiple waitlisted learners in FIFO order. */
    @Test
    void promotesWaitlistedLearnersInOrderAsMultipleSeatsOpen() {
        CourseOffering offering = new CourseOffering("CS201", "Algorithms", 3, Set.of(PREREQUISITE));
        store = new InMemoryEnrollmentStore(offering);
        service = new EnrollmentService(store);
        store.saveLearner(eligibleLearner("A"));
        store.saveLearner(eligibleLearner("B"));
        store.saveLearner(eligibleLearner("C"));
        store.saveLearner(eligibleLearner("D"));
        store.saveLearner(eligibleLearner("E"));

        assertEquals(ENROLLED, service.enroll("A"));
        assertEquals(ENROLLED, service.enroll("B"));
        assertEquals(ENROLLED, service.enroll("C"));
        assertEquals(WAITLISTED, service.enroll("D"));
        assertEquals(WAITLISTED, service.enroll("E"));

        assertEquals(DROPPED, service.drop("A"));
        assertEquals(Set.of("B", "C", "D"), store.getEnrolledLearnerIds());
        assertEquals(List.of("E"), store.getWaitlistedLearnerIds());

        assertEquals(DROPPED, service.drop("B"));
        assertEquals(Set.of("C", "D", "E"), store.getEnrolledLearnerIds());
        assertEquals(List.of(), store.getWaitlistedLearnerIds());
    }

    /** Verifies that multiple skipped learners retain their order when a later learner is promoted. */
    @Test
    void retainsOrderOfMultipleIneligibleLearnersDuringPromotion() {
        store.saveLearner(eligibleLearner("A"));
        store.saveLearner(eligibleLearner("B"));
        store.saveLearner(eligibleLearner("C"));
        store.saveLearner(eligibleLearner("D"));
        service.enroll("A");
        service.enroll("B");
        service.enroll("C");
        service.enroll("D");
        store.saveLearner(new Learner("B", Set.of()));
        store.saveLearner(new Learner("C", Set.of()));

        assertEquals(DROPPED, service.drop("A"));

        assertEquals(Set.of("D"), store.getEnrolledLearnerIds());
        assertEquals(List.of("B", "C"), store.getWaitlistedLearnerIds());
    }

    /** Verifies clear results for ineligible, missing, and malformed requests. */
    @Test
    void rejectsIneligibleAndInvalidRequests() {
        store.saveLearner(new Learner("A", Set.of()));

        assertEquals(INELIGIBLE, service.enroll("A"));
        assertEquals(INVALID_REQUEST, service.enroll(" "));
        assertEquals(LEARNER_NOT_FOUND, service.enroll("missing"));
        assertEquals(INVALID_REQUEST, service.drop(null));
        assertEquals(LEARNER_NOT_FOUND, service.drop("missing"));
    }

    /**
     * Creates a learner who has completed the test offering's prerequisite.
     *
     * @param learnerId learner identifier
     * @return an eligible learner
     */
    private static Learner eligibleLearner(String learnerId) {
        return new Learner(learnerId, Set.of(PREREQUISITE));
    }
}
