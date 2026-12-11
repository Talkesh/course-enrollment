# Course Enrollment and Waitlist

## Overview

A small Java application that implements enrollment, dropping, prerequisite validation, and FIFO waitlist promotion for a single course offering.

The project is intentionally scoped as a lightweight prototype using Maven and in-memory storage. It does not introduce a web framework, REST controller, database, or external service because these are not required for the assessment.

## Features

- Enroll a learner when the course has available capacity and the learner meets the prerequisites.
- Add eligible learners to the waitlist when the course is full.
- Prevent duplicate active enrollments and duplicate waitlist entries.
- Drop an enrolled learner and make the resulting seat available.
- Promote the earliest eligible learner from the waitlist when a seat becomes available.
- Apply the documented **skip-and-retain** policy to ineligible waitlisted learners.
- Return explicit operation results for invalid requests, missing learners or offerings, duplicate requests, and unsuccessful drops.

## Business rules and assumptions

1. The application handles one course offering.
2. A learner is eligible when their completed prerequisite IDs contain all prerequisite IDs required by the course offering.
3. Only eligible learners can enroll or join the waitlist.
4. Waitlist order is FIFO. A new eligible learner joins the end of an existing waitlist, even if a seat is currently available; the normal promotion process then runs.
5. During promotion, ineligible learners are skipped for that promotion but remain on the waitlist in their original relative order.
6. Eligibility is checked again when a learner is considered for promotion.
7. A learner can have at most one active enrollment or one waitlist entry for this offering. A learner may request enrollment again after dropping, provided they meet the eligibility rules.
8. Dropping a learner who is not currently enrolled returns a clear result and does not change the state.
9. There is no business-defined maximum waitlist size.
10. The implementation uses in-memory data. State is not persisted after the application exits.

See [DESIGN.md](DESIGN.md) for the design details and [LIMITATIONS.md](LIMITATIONS.md) for known limitations.

## Technology

- Java
- Maven
- JUnit 5

## Project structure

The application separates business operations from storage:

- `EnrollmentService` contains enrollment, drop, prerequisite-validation, and promotion rules.
- `EnrollmentStore` defines the storage operations used by the service.
- `InMemoryEnrollmentStore` provides the in-memory implementation.
- Domain models represent the learner and course offering.
- `EnrollmentOperationsEnum` represents the outcomes of enrollment and drop operations.

The service is tested directly; a REST controller or web layer is not part of this project.

## Prerequisites

- A JDK compatible with the Java version configured in `pom.xml`.
- Maven compatible with the project's Maven configuration.

Check the installed versions:

```bash
java -version
mvn -version
```

## Build and test

Run the complete test suite from the project root:

```bash
mvn clean test
```

Build the project and create its packaged artifact:

```bash
mvn clean package
```

Maven test reports are generated under:

```text
target/surefire-reports/
```

## Running the application

The assessment can be exercised through the service and its automated tests. If the project includes a command-line entry point (for example, an `App` class with a `main` method), run that class from your IDE using the configured project classpath.

No `mvn exec:java` command is specified here because it requires an execution plugin and main-class configuration in `pom.xml`.

## AI usage record

AI-assisted engineering activities are documented in two logs: [AI_USAGE_LOG.md](AI_USAGE_LOG.md) covers assessment analysis and design decisions, while [AI_IMPLEMENTATION_LOG.md](AI_IMPLEMENTATION_LOG.md) records implementation activities and verification.

The project requirements are based on the [assessment PDF](<docs/ALKESH TAMBE_AI_Assessment.pdf>).

## Assessment scope

This implementation focuses on one course offering and the enrollment/drop/waitlist-promotion workflow. Course catalog management, user interfaces, authentication, payments, database persistence, deployment, and multi-offering registration are outside the current scope.
