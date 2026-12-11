package com.assignment.enrollment.enums;

/** Possible outcomes of enrollment and drop requests. */
public enum EnrollmentOperationsEnum {
    /** Learner is enrolled in the course. */
    ENROLLED,
    /** Learner has been added to the waitlist. */
    WAITLISTED,
    /** Learner is already enrolled. */
    ALREADY_ENROLLED,
    /** Learner is already on the waitlist. */
    ALREADY_WAITLISTED,
    /** Learner has not completed all required prerequisites. */
    INELIGIBLE,
    /** Learner was dropped from the course. */
    DROPPED,
    /** Learner is not currently enrolled. */
    NOT_ENROLLED,
    /** No learner profile exists for the requested ID. */
    LEARNER_NOT_FOUND,
    /** No course offering is available. */
    OFFERING_NOT_FOUND,
    /** The request contains a missing or blank learner ID. */
    INVALID_REQUEST
}
