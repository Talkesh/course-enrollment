# AI Implementation Log - Course Enrollment

This file records AI-assisted file and code changes and their verification. Assessment analysis and design decisions are in [AI_USAGE_LOG.md](./AI_USAGE_LOG.md).

## Prompt 2: Documentation Setup

Create the following four empty Markdown files in the root directory of the current workspace:

1. **README.md**
2. **DESIGN.md**
3. **AI_USAGE_LOG.md**
4. **LIMITATIONS.md**

Instructions:
- Create these files only if they do not already exist.
- **DO NOT** add any text, headings, comments, templates or placeholder content.
- **DO NOT** modify or delete any existing files.
- **DO NOT** generate Java code.
- **DO NOT** modify pom.xml.
- **DO NOT** create any additional files or folders.
- **DO NOT** implement any application functionality.

After creating the files:
1. Confirm which files were created.
2. Confirm that all four files are empty.
3. Do not proceed with any further changes.

Wait for my next instruction.

---

### Activity: Implementing Domain Models

**Prompt Used:**

"Implement Learner and CourseOffering inside the folder `src/main/java/com/assignment/enrollment/model`."

**AI Response Summary:**

Implemented `Learner` and `CourseOffering` as Java records. Both model their planned fields and defensively copy prerequisite ID sets into immutable sets. Learner and course identifiers, and the course name, must not be blank. Capacity must not be negative; zero capacity is allowed.

**Implementation Decision:**

Implemented the models as immutable records with defensive copies of prerequisite sets. Zero capacity remains valid because it represents an offering with no available seats.

**Affected Components:**

- `src/main/java/com/assignment/enrollment/model/Learner.java`
- `src/main/java/com/assignment/enrollment/model/CourseOffering.java`
- `src/test/java/com/assignment/enrollment/model/LearnerTest.java`
- `src/test/java/com/assignment/enrollment/model/CourseOfferingTest.java`

**Verification Evidence:**

Ran `mvn test`: 8 tests passed with 0 failures and 0 errors. Focused model tests cover prerequisite-set immutability, blank identifiers/names, negative capacity, and zero capacity.

### Activity: Implementing the Enrollment Service and In-Memory Store

**Prompt Used:**

"Ok, create the remaining 2 classes."

This request followed the agreed design for an `EnrollmentService` and an in-memory implementation of `EnrollmentStore`.

**AI Response Summary:**

Created `EnrollmentService` to apply the enrollment, drop, eligibility, and skip-and-retain promotion rules. Created `InMemoryEnrollmentStore` to keep learner, enrollment, and ordered waitlist data in Java collections. Added focused tests for capacity, duplicate requests, eligibility changes, FIFO promotion, waitlist retention, and invalid or repeated drops.

**Implementation Review:**

Reviewed the implementation against the agreed service and storage responsibilities. The service applies business rules, while the in-memory store manages learner profiles, enrolled learner IDs, and waitlisted learner IDs.

**Affected Files:**

- `src/main/java/com/assignment/enrollment/service/EnrollmentService.java`
- `src/main/java/com/assignment/enrollment/store/InMemoryEnrollmentStore.java`
- `src/test/java/com/assignment/enrollment/service/EnrollmentServiceTest.java`

**Verification Evidence:**

The initial test suite passed with 15 tests, 0 failures, and 0 errors.

### Activity: Implementing the In-Memory Storage

**Objective:**

Implement the `EnrollmentStore` interface using in-memory collections, without introducing database or external persistence dependencies.

**AI Assistance:**

Implement `InMemoryEnrollmentStore` based on the approved storage interface.

The implementation includes:

- A `Map<String, Learner>` to maintain learner profiles.
- A `Set<String>` to maintain enrolled learner IDs.
- An ordered collection to maintain waitlisted learner IDs in FIFO order.
- Constructors to initialize the course offering and optionally load learner profiles.
- Defensive snapshots when returning enrolled and waitlisted learner IDs.
- Input validation to prevent null or blank learner IDs.

**Review and Decision:**

Reviewed the implementation against the storage interface and the agreed separation of responsibilities.

Accepted the use of a map for learner lookup and defensive collection snapshots to protect internal storage state.

The implementation uses `LinkedHashSet` for enrolled learner IDs and `ArrayList` for the waitlist.

Business rules such as prerequisite validation, enrollment decisions, and waitlist promotion remain within `EnrollmentService`.

**Affected File:**

- `src/main/java/com/assignment/enrollment/store/InMemoryEnrollmentStore.java`

**Verification:**

Reviewed the implementation against the `EnrollmentStore` contract. The service-level tests exercise the store through enrollment, drop, duplicate-prevention, and waitlist-promotion operations. The latest recorded full test run passed 19 tests with 0 failures and 0 errors.

### Activity: Implementing Enrollment and Drop Operations

**Objective:**

Implement the enrollment and drop operations while keeping business rules within `EnrollmentService` and storage operations within `EnrollmentStore`.

**AI Assistance:**

Implement the enrollment and drop operations using the existing domain models, storage interface, and agreed business rules.

The implementation includes:

- Validating learner IDs and checking course offering and learner availability.
- Checking prerequisite eligibility before enrollment or waitlisting.
- Preventing duplicate enrollment and duplicate waitlist requests.
- Enrolling eligible learners directly when capacity is available and no existing waitlist needs to be served.
- Adding new eligible learners to the end of an existing waitlist before attempting promotion, even when a seat is available.
- Allowing re-enrollment after a previous drop, provided the learner is eligible and not currently enrolled or waitlisted.
- Dropping only currently enrolled learners and returning clear operation outcomes.

**Review and Decision:**

Accepted.

Confirmed that existing waitlisted learners retain priority over new requests and that duplicate requests do not create additional entries.

**Affected File:**

- `src/main/java/com/assignment/enrollment/service/EnrollmentService.java`

**Verification:**

The service behaviour is covered by the enrollment service test suite. The latest recorded full test run passed 19 tests with 0 failures and 0 errors.

### Activity: Implementing the FIFO Waitlist Promotion Algorithm

**Objective:**

Implement waitlist promotion when a seat becomes available, ensuring FIFO ordering and consistent application of the agreed skip-and-retain eligibility policy.

**AI Assistance:**

Implement the waitlist promotion logic within `EnrollmentService`, following the previously reviewed algorithm and business rules.

The implementation:

- Checks for available seats.
- Examines waitlisted learners in FIFO order.
- Revalidates prerequisite eligibility before promotion.
- Skips ineligible learners while retaining them in the waitlist.
- Promotes the earliest eligible learner and removes them from the waitlist.
- Continues promotion while seats are available and eligible learners remain.
- Leaves available seats vacant when no eligible waitlisted learner exists.

**Review and Decision:**

Reviewed the generated implementation against the agreed FIFO and skip-and-retain policies.

Confirmed that iterating over a snapshot of the waitlist allows the service to skip ineligible learners without changing their original relative order. Only the promoted learner is removed from the waitlist.

Also verified that a newly added eligible learner is considered after existing waitlisted learners, preserving their priority.

**Affected File:**

- `src/main/java/com/assignment/enrollment/service/EnrollmentService.java`

**Verification:**

The test suite covers FIFO promotion, skipping and retaining ineligible learners, preserving waitlist order when nobody is eligible, and promotion of multiple learners when multiple seats become available. The latest recorded full test run passed 19 tests with 0 failures and 0 errors.

### Activity: Implementing Enrollment Service Unit Tests

**Objective:**

Create focused unit tests to verify enrollment, dropping, prerequisite validation, duplicate prevention, and FIFO waitlist promotion.

**AI Assistance:**

Create the `EnrollmentServiceTest` class using JUnit 5.

The initial tests cover:

- Enrollment when capacity is available.
- Waitlisting when the course is full.
- Duplicate enrollment and waitlist requests.
- Prerequisite validation.
- Skip-and-retain promotion behaviour.
- Preservation of waitlist order when no eligible learner is available.
- Priority of existing waitlisted learners over new requests.
- Invalid and repeated drop requests.

**Review and Decision:**

Reviewed the test scenarios against the assessment acceptance criteria and the agreed business rules. Retained focused tests that verify both operation results and the resulting enrollment and waitlist state.

**Affected File:**

- `src/test/java/com/assignment/enrollment/service/EnrollmentServiceTest.java`

**Verification:**

The initial test suite passed with 15 tests, 0 failures, and 0 errors. Additional edge-case coverage was added and verified in later runs.

### Activity: Testing Re-enrollment After Dropping

**Prompt Used:**

"Implement re-enrollment after dropping: A enrolls, A drops, then A requests enrollment again. Expected result: ENROLLED, assuming a seat is available."

**AI Response Summary:**

Added a focused test that verifies an eligible learner can enroll, drop, and enroll again when a seat is available. The test also checks that the learner is enrolled once and the waitlist remains empty.

**Affected File:**

- `src/test/java/com/assignment/enrollment/service/EnrollmentServiceTest.java`

**Verification Evidence:**

Ran `mvn clean test`: 17 tests passed with 0 failures and 0 errors.

### Activity: Testing Additional Promotion Scenarios

**Prompt Used:**

"Add tests for these two cases:

- The course has three seats. A, B, and C enroll, while D and E wait. A and B drop; D and then E should be promoted.
- A is enrolled, and B, C, and D are waiting. B and C become ineligible. When A drops, promote D and keep B and C on the waitlist in their original order."

**AI Response Summary:**

Added two tests to `EnrollmentServiceTest`. One verifies that sequential drops open seats for D and E in FIFO order. The other verifies that when B and C become ineligible, D is promoted and B and C remain waitlisted in their original order.

**Affected File:**

- `src/test/java/com/assignment/enrollment/service/EnrollmentServiceTest.java`

**Verification Evidence:**

Ran `mvn clean test`: 19 tests passed with 0 failures and 0 errors.
