# Known Limitations

This document records the limitations of the current course-enrollment assessment implementation. These are deliberate scope boundaries for the prototype, not necessarily defects against the stated assessment requirements.

## 1. In-memory storage

The application uses `InMemoryEnrollmentStore`.

- Learner, enrollment, and waitlist state exists only in application memory.
- All state is lost when the application stops.
- The implementation is not intended for durable or production use.

A persistent implementation could be introduced later by providing another `EnrollmentStore` implementation backed by a database. That is outside the current assessment scope.

## 2. Single course offering

The implementation is designed for one course offering.

- It does not manage a catalogue of courses or multiple concurrent offerings.
- It does not support terms, semesters, or registration periods.
- It does not model cross-course enrollment history.

Supporting multiple offerings would require extending the service and storage design to scope enrollment and waitlist state by offering.

## 3. No concurrency protection

The current implementation assumes operations are performed sequentially.

- Enrollment and drop operations are not protected by a shared lock or database transaction.
- Concurrent requests could race and cause inconsistent state, such as exceeding capacity or conflicting enrollment and waitlist membership.
- The in-memory implementation does not coordinate access across multiple application instances.

If concurrent access becomes a requirement, the complete enrollment/drop/promotion operation should be made atomic. A single-process implementation could use a shared lock; a persistent multi-instance implementation would need suitable database transactions and locking or equivalent coordination.

## 4. No persistence or distributed deployment

The project does not include:

- Database integration.
- REST APIs or a web application.
- Authentication or authorization.
- Deployment or infrastructure configuration.
- Communication between multiple application instances.

These capabilities are outside the assessment's stated scope.

## 5. Waitlist capacity

There is no business-defined maximum waitlist size. The waitlist can grow as eligible learners request enrollment while the course is full.

Because the waitlist is held in memory, its practical size is still limited by the memory available to the application.

## 6. Missing learner data during promotion

If a learner ID is present in the waitlist but the corresponding learner profile cannot be found, the current service treats that entry as ineligible for that promotion attempt and retains it in the waitlist.

This is a defensive behaviour for inconsistent in-memory state. The implementation does not include a separate reconciliation process to identify or remove such entries.

## 7. Prerequisite data management

Prerequisite completion is represented by prerequisite IDs held in the learner model, while the course offering contains its required prerequisite IDs.

The project does not integrate with an external course catalogue, transcript system, or student-information system to retrieve or verify prerequisite completion.

## 8. No waitlist cancellation operation

The service supports dropping an enrolled learner. It does not provide a separate operation for a learner to cancel or leave the waitlist.

A drop request for a learner who is not currently enrolled returns a clear result and does not implicitly remove that learner from the waitlist.

## Summary

The implementation is intentionally limited to the assessment's core workflow: enrolling eligible learners, dropping enrolled learners, and promoting the earliest eligible waitlisted learner according to the documented FIFO and skip-and-retain policy. The limitations above should be reconsidered only if the application is extended beyond this assessment scope.