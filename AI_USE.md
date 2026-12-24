# AI assistance record

## Prompts used
1. `"build java spring boot project"` (initial project-generation request, based on the course waitlist assessment).
2. `"make all the files in indentation"` (request to format the Java files).
3. `"packages format is not good, make the format and create the package also like controller, service, serviceimpl and move the code"` (request to introduce the layered package structure).
4. `"Implement the complete bounded course-registration objective: focused service, tests, design, AI-use record, setup instructions, and limits"`
5. `"Add MockMvc controller tests for the REST endpoints"` (request to audit and complete this repository against the supplied acceptance criteria).

## AI response summary
The AI assistant proposed a Spring Boot REST slice, synchronized in-memory state, an interface/implementation split, JUnit coverage, and project documentation. It also proposed retaining ineligible queued learners and skipping them during seat promotion.

## Review and decision record
| Item / suggestion | Decision | Independent review |
|---|---|---|
| Single offering and capacity 2 | Accepted | `CourseServiceImpl` and controller tests show one fixed offering and a configurable constructor used only for tests. |
| Split controller, service interface, and implementation packages | Accepted | Files are physically under `controller`, `service`, and `serviceimpl`; imports and Maven compilation were checked. |
| Reject initial enrollment when prerequisites are false | Accepted | Service test verifies `INELIGIBLE` and an empty enrolled/waitlist state. |
| Retain ineligible queued learners and skip them for promotion | Edited/accepted | Preserves queue insertion order, but promotion scans by eligibility. The eligibility test verifies that B remains and C is promoted. |
| Synchronized service operations | Accepted | Public mutations and snapshot are synchronized, preventing capacity or queue corruption within one JVM instance. |
| Database, UI, authentication, deployment, and catalog | Rejected | These are outside the bounded scope. |

## Verification evidence
The implementation was independently compiled and tested using the Maven executable bundled with IntelliJ:

```text
mvn test
Implementation tests: 10 run, 0 failures, 0 errors, 0 skipped.
Controller tests: 6 run, 0 failures, 0 errors, 0 skipped.
Total: 16 tests passed.
BUILD SUCCESS
```

The test run is the relevant evidence after expanding explicit implementation and controller coverage. It covers available capacity, full capacity and waitlisting, duplicate enrollment and waitlist requests, FIFO promotion, prerequisite failure, null/blank input, invalid/repeated drops, capacity validation, eligibility skipping and retention, disjoint state invariants, concurrent enrollment, and REST request/response behavior. The AI-generated package structure and business logic were reviewed; no passing result is inferred solely from AI output.
