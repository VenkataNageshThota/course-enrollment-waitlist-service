# Course Enrollment & Waitlist Management Service

## Scope
This project implements one in-memory course offering with a fixed default capacity of 2. Learners can enroll, drop, join the waitlist, update waitlist eligibility, and inspect state through a REST API.

## Prerequisite and waitlist assumptions
- Enrollment requires `prerequisiteMet: true`.
- An ineligible initial enrollment request is rejected and is not added to the waitlist.
- When full, eligible waitlist requests join once in FIFO insertion order.
- Ineligible learners already in the waitlist remain in their original queue position and are skipped during promotion.
- The earliest currently eligible learner is promoted when a seat opens. This policy is applied consistently until the course is full or no eligible learner remains.

## Requirements
Java 25 (as configured in `pom.xml`) and Maven 3.6.3+. No database or frontend.

## Run
```bash
mvn test
mvn spring-boot:run
```

On this Windows environment, Maven may be available through IntelliJ instead of `PATH`:

```powershell
& 'C:\Program Files\JetBrains\IntelliJ IDEA 2026.2.2\plugins\maven-plugin\lib\maven3\bin\mvn.cmd' test
& 'C:\Program Files\JetBrains\IntelliJ IDEA 2026.2.2\plugins\maven-plugin\lib\maven3\bin\mvn.cmd' spring-boot:run
```

## Example requests
```bash
curl -X POST http://localhost:8080/api/course/enroll -H 'Content-Type: application/json' -d '{"learnerId":"A","prerequisiteMet":true}'
curl -X POST http://localhost:8080/api/course/enroll -H 'Content-Type: application/json' -d '{"learnerId":"B","prerequisiteMet":true}'
curl -X POST http://localhost:8080/api/course/enroll -H 'Content-Type: application/json' -d '{"learnerId":"C","prerequisiteMet":true}'
curl -X DELETE http://localhost:8080/api/course/learners/A
curl http://localhost:8080/api/course
```

Endpoints: POST `/api/course/enroll`, DELETE `/api/course/learners/{learnerId}`, PATCH `/api/course/waitlist/{learnerId}/eligibility` with `{ "eligible": false }`, GET `/api/course`.

API returns JSON `code` and `message` for mutation outcomes. The sample uses HTTP 200 for domain-level failures; malformed JSON is handled by Spring's default 400 response.

See `DESIGN.md` for the design specification and `AI_USE.md` for the AI prompt/use record.

## Automated test coverage
- `src/test/java/com/nagesh/coursewaitlist/serviceimpl/CourseServiceImplTest.java`: capacity, full-course waitlisting, duplicates, FIFO promotion, prerequisite failure, eligibility skipping/retention, invalid and repeated drops, state invariants, and concurrency.
- `src/test/java/com/nagesh/coursewaitlist/controller/CourseControllerTest.java`: enroll, missing prerequisite, drop, eligibility update, missing eligibility, and status endpoints using MockMvc.

Run `mvn test` and inspect the Surefire report in `target/surefire-reports/`.
