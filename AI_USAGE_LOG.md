# AI Usage Log - Course Enrollment

This file records assessment analysis and design decisions. Implementation activities and verification are in [AI_IMPLEMENTATION_LOG.md](./AI_IMPLEMENTATION_LOG.md).

## Prompt 1: Assessment Document Analysis

Refer to the assessment PDF located in the docs folder of this workspace.

I am implementing a focused course-enrollment feature.

I want you to act as my software engineering assistant, not as an automatic code generator.

First, understand the assignment requirements. When I ask a question:

- Explain the design options.
- Identify potential risks and edge cases.
- Recommend the simplest appropriate solution.
- Explain the reasoning behind your recommendation.
- Challenge my assumptions if you identify a better engineering approach.
- Do not modify or generate code unless I explicitly ask you to.

Keep all recommendations aligned with the assessment requirements.

Important:
- Do not introduce unnecessary complexity.
- Do not assume Spring Boot, REST controllers, databases, Kafka or cloud infrastructure are required.
- Prioritize correctness, maintainability, testability and clear engineering decisions.

For now, only analyse the assessment and explain your understanding. Do not create or modify any files.

## Activity: Domain Model Design

**Activity:** Identifying and designing domain models

**Prompt Used:**

"Based on the course enrollment assessment requirements, suggest the domain models needed to implement the enrollment, dropping, prerequisite validation, and FIFO waitlist promotion functionality.

For each model, recommend the relevant fields and explain their purpose. Consider the requirements around learner eligibility, course capacity, enrollment tracking, duplicate prevention, and waitlist management.

Keep the design simple and avoid introducing unnecessary complexity. Use in-memory data store."

**AI Response Summary:**

Copilot suggested introducing three domain models:

1. **Learner**
   - `learnerId` — Unique identifier of the learner.
   - `completedPrerequisiteIds` — Set of course IDs representing prerequisites the learner has already completed.

2. **CourseOffering**
   - `courseId` — Unique identifier of the course.
   - `courseName` — Name of the course.
   - `capacity` — Maximum number of learners who can enroll.
   - `prerequisiteIds` — Set of course IDs that a learner must complete before enrolling.

3. **Enrollment**
   - `enrollmentId` — Unique identifier for the enrollment record.
   - `learnerId` — Identifier of the learner associated with the enrollment.
   - `courseId` — Identifier of the course in which the learner is enrolled.
   - `enrolledAt` — Date and time when the learner enrolled.
   - `status` — Current enrollment status, such as `ACTIVE` or `DROPPED`.
   - `droppedAt` — Date and time when the learner dropped the course.
   - `createdAt` — Date and time when the enrollment record was created.
   - `updatedAt` — Date and time when the enrollment record was last modified.

Copilot suggested that the separate `Enrollment` model could represent the relationship between a learner and a course and support enrollment lifecycle tracking.

**My Review and Decision:**

Accepted the `Learner` and `CourseOffering` models, but rejected the suggestion to introduce a separate `Enrollment` model.

**Reasoning:**

- The assessment focuses on the core enrollment workflow, dropping, prerequisite validation, and FIFO waitlist promotion.
- Enrollment history, auditing, and reporting are outside the scope of this exercise.
- The application handles only one course offering.
- Introducing a separate `Enrollment` model would add unnecessary complexity for the current requirements.

**Final Decision:**

Use two domain models:

- `Learner`
- `CourseOffering`

Do not introduce a separate `Enrollment` model.

### Activity: Choosing the Waitlist Eligibility Policy

**Prompt Used:**

There are two possible policies for handling an ineligible learner during FIFO waitlist promotion:

1. **Skip and retain:** Skip the ineligible learner for the current promotion, but keep them in the waitlist in their original relative position.
2. **Skip and remove:** Skip the ineligible learner and permanently remove them from the waitlist.

Help me evaluate these two approaches for this course-enrollment assessment.

Consider:

- FIFO ordering and fairness.
- What happens if the learner becomes eligible later.
- Simplicity and consistency of the implementation.

Clearly distinguish what the assessment explicitly requires from the design decisions we need to make.

Do not write code or implement the algorithm. I want to understand the trade-offs and make the final design decision myself.

**AI Response Summary:**

The assessment says an ineligible learner must not be promoted and requires the waitlist policy for that learner to be documented and applied consistently. It leaves the choice to the design. With either policy, promotion can continue to the next eligible learner, so an ineligible learner does not block an available seat from going to someone who qualifies.

With skip-and-retain, the learner keeps their original queue position and can be reconsidered if they become eligible later. With skip-and-remove, they lose their place and must join the waitlist again if they later become eligible. If no eligible learner is available, the open seat remains vacant under either policy. Copilot recommended skip-and-remove as the simpler policy to implement and explain, while noting that skip-and-retain is also valid when preserving the learner's original place is preferred.

**My Decision:**

Use **skip-and-retain**. When an ineligible learner reaches the front during promotion, leave them on the waitlist and consider the next learner. Recheck their eligibility on a future promotion. They keep their relative place, but do not block eligible learners from being promoted. If nobody on the waitlist is eligible, leave the seat open.

This differs from the AI's earlier recommendation of skip-and-remove. The assessment allows either policy and asks that the choice be documented; preserving the learner's original place is the reason for this decision.

**Affected Decision:**

- Waitlist promotion policy. No implementation was changed as part of this decision.

### Activity: Finalizing Enrollment and Waitlist Business Rules

**Prompts Used:**

Before designing the service, I’d like to clarify the expected behaviour in these cases:

- An enrolled learner or a waitlisted learner submits another enrollment request.
- A learner requests enrollment again after dropping the course.
- A seat becomes available while learners are on the waitlist.
- A learner who is not enrolled tries to drop the course.

**Please distinguish the assessment’s requirements from the decisions we still need to make. Do not provide code or technical architecture.**

We’ve agreed to skip ineligible learners during promotion while keeping them on the waitlist in their original order. Please review these cases:

- A new eligible learner requests enrollment while a seat is available and learners are already waiting.
- No waitlisted learner is currently eligible.

**AI Response Summary:**

The assessment requires:

- **Learners to meet prerequisites**; duplicate requests must not create duplicate entries.
- **FIFO promotion of the earliest eligible learner** and a documented policy for ineligible learners.
- **Clear results for invalid requests and repeated drops.**

**My Decisions:**

- **Check eligibility** when a learner requests enrollment and again before promotion.
- **Prevent duplicates:** enrolled learners stay enrolled; waitlisted learners keep their place.
- Allow a learner to request enrollment again after dropping, if eligible and not currently enrolled or waitlisted.
- **Promote the earliest eligible learner in FIFO order.** Skip ineligible learners but retain their positions. If no one is eligible, leave the seat open and keep the queue unchanged.
- If a seat is available and a waitlist exists, **add a new eligible learner to the end of the waitlist**, then apply the normal promotion rule.
- **Only enrolled learners can drop.** Otherwise return a clear result without changing state. A valid drop opens a seat and triggers promotion.

**Affected Decisions:**

- Enrollment request, duplicate request, re-enrollment, drop, and waitlist-promotion business rules.
- No application code was changed as part of this requirements discussion.

### Activity: Finalizing the Waitlist Promotion Algorithm

**Prompt Used:**

Asked Copilot to validate the waitlist promotion algorithm using the agreed FIFO and skip-and-retain policies, including eligibility revalidation, promotion, preservation of waitlist order, and handling new eligible requests when a seat is available. Requested concrete examples without generating code.

**AI Response Summary:**

Copilot validated the following scenarios (one available seat per example; E = Eligible, I = Ineligible):

| Scenario | Initial Waitlist | Promoted | Resulting Waitlist |
|---|---|---|---|
| First learner eligible | [A(E), B(E), C(E)] | A | [B, C] |
| First learner ineligible | [A(I), B(E), C(E)] | B | [A, C] |
| All learners ineligible | [A(I), B(I)] | None | [A, B] |
| New learner arrives; existing eligible learner present | [A(I), B(E), C(E), D(E)] | B | [A, C, D] |
| Only the new learner is eligible | [A(I), B(I), D(E)] | D | [A, B] |

In the last two scenarios, D is the newly added eligible learner at the end of the waitlist before promotion.

**My Decision:**

Accepted.

**Affected Decisions:**

- Waitlist promotion algorithm.
- FIFO ordering and preservation of waitlist positions.
- Handling new enrollment requests when a seat is available and a waitlist exists.

**Verification:**

Reviewed all five scenarios against the agreed business rules. No implementation changes were made as part of this activity.

### Activity: Designing the Enrollment Storage Abstraction

**Objective:**

Separate enrollment business logic from data storage so that the service does not depend directly on the in-memory implementation.

**AI Assistance:**

Create a minimal `EnrollmentStore` interface containing the storage operations required for learner lookup, course offering retrieval, enrolled learner management, and FIFO waitlist management.

Copilot created the interface with methods for:

- Retrieving the course offering and learner profiles.
- Saving learner information for prerequisite validation.
- Reading and updating enrolled learner IDs.
- Reading and updating waitlisted learner IDs.

**Review and Decision:**

Reviewed the proposed methods against the agreed enrollment, drop, duplicate-prevention, and waitlist-promotion requirements.

Accepted the interface-based approach because it keeps storage responsibilities separate from business rules. Retained `List<String>` for waitlist retrieval rather than exposing the internal `Deque`, allowing the implementation to hide its underlying data structure.

Collection retrieval methods were documented to return snapshots, preventing callers from directly modifying the store's internal collections.

Eligibility validation and waitlist promotion were kept within `EnrollmentService`, rather than introducing business logic into the storage interface.

**Affected File:**

- `src/main/java/com/assignment/enrollment/store/EnrollmentStore.java`

**Verification:**

Reviewed the interface methods against the agreed business rules and confirmed that the contract provides the operations required by the service. No database or additional persistence infrastructure was introduced.

### Activity: Reviewing Concurrency and Data Consistency

**Objective:**

Check whether the current enrollment and waitlist code could cause problems if multiple requests happen at the same time.

**AI Assistance:**

Asked Copilot to review `EnrollmentService`, `InMemoryEnrollmentStore`, and `EnrollmentStore`.

Copilot found possible issues with capacity checks, duplicate requests, and waitlist promotion when multiple requests run at the same time. It suggested using one shared lock around the complete enrollment and drop operations if concurrent access is needed.

**Review and Decision:**

Reviewed Copilot's suggestions and agreed that these risks exist.

Decided not to add synchronization now because this is a simple in-memory application, and the assessment does not require handling multiple requests at the same time.

The design document mentions this limitation and explains that a shared lock would be needed if concurrent access is introduced later.

**Affected Files:**

No code changes.

**Verification:**

This was only a code and design review. No Maven tests were run as part of this activity. Maven test results are recorded separately after test execution.
