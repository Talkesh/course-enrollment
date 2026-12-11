# Design Specification – Course Enrollment

## 1. Overview

This project implements a focused course-enrollment feature for a single course offering.

The objective is to demonstrate clear service design, appropriate domain modelling, correct business-rule handling, and meaningful automated tests while keeping the implementation simple and aligned with the assessment requirements.

The solution uses an in-memory store and avoids unnecessary infrastructure or complexity.

## 2. Scope

The implementation supports:

- Enrolling learners in a course.
- Dropping an existing enrollment.
- Validating learner prerequisites.
- Managing course capacity.
- Maintaining a FIFO waitlist.
- Promoting eligible learners when a seat becomes available.
- Handling invalid and duplicate requests.

The solution is limited to one course offering.

### Out of Scope

The following capabilities are not part of this assessment:

- Frontend or user interface.
- Course catalog management.
- Payments and identity integrations.
- Multiple course offerings or academic terms.
- Database integration.
- Deployment and cloud infrastructure.
- Configurable business-rule or policy engines.
- Enrollment history and audit tracking.

## 3. Technology and Implementation Approach

The assessment permits a small service or command-line prototype with in-memory storage when no suitable starter implementation is provided.

The project uses:

- Java
- Maven
- JUnit 5 for automated testing

A lightweight Java application is preferred over a full Spring Boot application because the assessment focuses on one enrollment feature rather than a complete registration platform.

No REST controller or external API layer is required.

## 4. Domain Models

The design uses two domain models: `Learner` and `CourseOffering`.

### 4.1 Learner

Represents a learner participating in the course enrollment process.

| Attribute | Type | Description |
|---|---|---|
| learnerId | String | Unique identifier of the learner |
| completedPrerequisiteIds | Set<String> | Prerequisites completed by the learner |

### 4.2 CourseOffering

Represents the course offering for which learners can enroll.

| Attribute | Type | Description |
|---|---|---|
| courseId | String | Identifier of the course in this simplified model |
| courseName | String | Name of the course |
| capacity | int | Maximum number of enrolled learners |
| prerequisiteIds | Set<String> | Prerequisites required for the course |

### 4.3 Separate Enrollment Model

A separate `Enrollment` model is not introduced.

The current scope does not require enrollment history, timestamps, audit information, or additional enrollment lifecycle details.

The application can manage the required state using learner IDs in an enrolled set and a waitlist collection. Introducing another model would add complexity without providing meaningful value for this assessment.

## 5. Prerequisite Data Representation

Prerequisite information is represented directly in the domain models.

- `CourseOffering` contains the prerequisites required for the course.
- `Learner` contains the prerequisites completed by that learner.

A learner is eligible when they have completed all prerequisites required by the course.

This approach avoids introducing additional components such as a course catalog, prerequisite repository, or external data source.

Eligibility is checked when a learner requests enrollment and checked again when considering a learner for promotion.

## 6. Business Rules

This section documents the agreed functional rules and assumptions.

### 6.1 Prerequisite Validation

- A learner must satisfy all prerequisites defined for the course before enrollment.
- Only eligible learners can join the waitlist.
- Eligibility is checked again during waitlist promotion.
- An ineligible learner must never be enrolled or promoted.

### 6.2 Enrollment Rules

- A learner can have only one active enrollment for the course.
- Duplicate enrollment requests must not create duplicate records.
- A learner who is already enrolled receives an `ALREADY_ENROLLED` result.
- A learner already on the waitlist receives an `ALREADY_WAITLISTED` result.
- Duplicate waitlist requests must not change the learner's existing FIFO position.
- Re-enrollment is allowed after dropping, provided the learner is eligible and is not currently enrolled or waitlisted.

### 6.3 Waitlist Rules

- Only eligible learners can initially join the waitlist.
- Waitlist ordering follows FIFO (First In, First Out).
- A learner can appear only once on the waitlist.
- A learner cannot be enrolled and waitlisted simultaneously.
- There is no fixed business-level maximum capacity for the waitlist.
- During promotion, ineligible learners are skipped for the current promotion but retained in their original relative positions.

### 6.4 New Enrollment Request When a Seat Is Available but a Waitlist Exists

When a seat is available and a waitlist already exists, a new eligible learner must first be added to the end of the existing waitlist.

The normal FIFO promotion process then runs:

- Existing waitlisted learners retain priority over the new request.
- Ineligible learners are skipped but remain in their original relative positions.
- The earliest eligible learner is promoted.
- If all existing waitlisted learners are ineligible, the newly added learner can be promoted.

This prevents new enrollment requests from bypassing existing waitlisted learners.

### 6.5 Drop Rules

- Only an actively enrolled learner can drop the course.
- A successful drop releases one seat.
- The application attempts to promote an eligible waitlisted learner when a seat becomes available.
- A learner attempting to drop without an active enrollment receives a `NOT_ENROLLED` result.
- Duplicate or invalid drop requests must not corrupt enrollment, capacity, or waitlist state.
- Waitlist cancellation is outside the scope of this assessment.

### 6.6 Waitlist Promotion Policy

The selected policy is **Skip and Retain**.

When a seat becomes available:

1. Consider waitlisted learners in FIFO order.
2. Check each learner's current eligibility.
3. Skip ineligible learners but retain them in the waitlist.
4. Promote the earliest eligible learner.
5. Remove the promoted learner from the waitlist.
6. Preserve the original relative order of all remaining waitlisted learners.

If no waitlisted learner is eligible, the seat remains vacant and the waitlist order remains unchanged.

The same promotion process is used when a new eligible learner joins an existing waitlist while a seat is available.

## 7. Design Boundaries and Responsibilities

The application separates business rules from storage operations.

### 7.1 EnrollmentService

`EnrollmentService` is responsible for applying the enrollment business rules.

Its responsibilities include:

- Validating enrollment and drop requests.
- Checking learner and course availability.
- Checking prerequisite eligibility.
- Preventing duplicate enrollment and waitlist requests.
- Managing enrollment and drop operations.
- Applying FIFO waitlist promotion.
- Returning clear operation results.

The service coordinates the storage operations required to complete each business operation.

### 7.2 EnrollmentStore

`EnrollmentStore` defines the storage operations required by the service.

It provides methods to:

- Retrieve the course offering.
- Find learner information.
- Save learner information.
- Retrieve enrolled learner IDs.
- Add or remove enrolled learners.
- Retrieve waitlisted learner IDs.
- Add or remove learners from the waitlist.

The interface keeps the service independent of the specific storage implementation.

### 7.3 InMemoryEnrollmentStore

`InMemoryEnrollmentStore` provides the current in-memory implementation of `EnrollmentStore`.

It maintains:

- A map of learner profiles, indexed by learner ID.
- A set of enrolled learner IDs.
- A list of waitlisted learner IDs in FIFO order.

The store returns snapshots of the enrolled and waitlisted collections rather than exposing its internal collections directly.

If database persistence becomes necessary in the future, a separate implementation of `EnrollmentStore` can be introduced without changing the business rules in the service.

## 8. Data Integrity and Concurrency

The application must maintain the following business invariants:

- The number of enrolled learners must never exceed course capacity.
- A learner must not be enrolled more than once.
- A learner must not appear in both the enrolled set and the waitlist.
- A learner must not appear more than once in the waitlist.
- Waitlist ordering must remain consistent with the FIFO policy.
- Ineligible learners must not be promoted.

### Concurrency Approach

The current implementation assumes sequential access to the enrollment service.

Synchronization has not been introduced because this assessment uses a small in-memory prototype and does not establish a concurrent request-handling requirement.

The current collections and business operations are not thread-safe.

If concurrent access is introduced later, the complete enrollment and drop operations, including capacity checks and waitlist promotion, must be protected by a shared lock. Changes to learner eligibility must follow the same coordination mechanism.

This approach would protect operations within a single Java process. It would not provide concurrency control across multiple application instances.

## 9. Automated Testing

JUnit 5 is used to verify the enrollment and waitlist business rules.

The test coverage includes:

- Enrollment when capacity is available.
- Waitlisting when the course is full.
- Duplicate enrollment and waitlist requests.
- Prerequisite validation.
- FIFO waitlist promotion.
- Skipping and retaining ineligible learners.
- Preserving waitlist order when no learner is eligible.
- Adding a new learner to the end of an existing waitlist before promotion.
- Dropping enrolled learners.
- Handling invalid and repeated drop requests.
- Re-enrollment after dropping.
- Promotion of multiple learners when multiple seats become available.
- Preserving the relative order of multiple ineligible learners during promotion.

Additional tests may be added if further review identifies gaps in the agreed business rules.

## 10. Design Decisions and Rationale

| Decision | Rationale |
|---|---|
| Use a lightweight Java application | Keeps the implementation aligned with the assessment scope. |
| Avoid Spring Boot and REST controllers | No external API or web application is required. |
| Use two domain models | They contain the information required for the current functionality. |
| Do not introduce a separate Enrollment model | Enrollment history and lifecycle metadata are not required. |
| Represent prerequisites in the domain models | Avoids unnecessary repositories and dependencies. |
| Use EnrollmentService for business rules | Keeps enrollment and promotion logic in one place. |
| Introduce EnrollmentStore | Separates business logic from storage implementation. |
| Use in-memory storage | Sufficient for the assessment's single-offering prototype. |
| Use FIFO with skip-and-retain promotion | Prevents ineligible learners from blocking eligible learners while preserving their queue positions. |
| Append new requests to an existing waitlist | Prevents new learners from bypassing existing waitlisted learners. |
| Avoid a fixed waitlist capacity | No business-level waitlist limit is required by the assessment. |
| Do not introduce synchronization | Concurrent request handling is not required by the current prototype's scope. |

## 11. Assumptions and Limitations

- The implementation handles one course offering.
- Learner and course prerequisite information is provided through the domain models.
- No external course catalog or learner management system is assumed.
- The waitlist has no fixed business-level maximum capacity.
- Re-enrollment is allowed after a successful drop.
- Ineligible waitlisted learners are skipped but retained in their original relative order.
- A missing learner profile encountered during promotion is currently treated as ineligible and skipped without removing its waitlist entry.
- The application assumes sequential access; concurrent access is not currently protected.
- In-memory data is lost when the application stops.
- The implementation does not provide distributed concurrency control or persistent storage.

Additional limitations and potential improvements can be documented separately in `LIMITATIONS.md`.