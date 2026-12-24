# Design specification

## Scope and assumptions
Single course offering, fixed capacity 2, in-memory state, no persistent storage or authentication. Caller provides `prerequisiteMet` at enrollment. An ineligible initial request is rejected rather than queued. Eligibility can later change for a waitlisted learner using PATCH. Ineligible queued learners **remain in place** and are bypassed for promotion; when they become eligible, their original FIFO position is respected among eligible candidates.

## Boundary and state
`com.nagesh.coursewaitlist.controller.CourseController` exposes HTTP JSON. `com.nagesh.coursewaitlist.service.CourseService` defines the service boundary, and `com.nagesh.coursewaitlist.serviceimpl.CourseServiceImpl` owns enrollment, drop, queue and promotion. `LinkedHashSet` keeps enrolled learners unique; `LinkedHashMap` preserves insertion order for waitlisted IDs and their eligibility. IDs must be nonblank. The queue and enrolled set are disjoint.

## Invariants
`0 <= enrolled.size <= capacity`; learner appears at most once across both collections. Waitlist ordering follows first successful queue insertion. Promotion scans from queue head for earliest *currently eligible* learner, repeating until no free seats or no eligible candidates.

## Concurrency
All public service operations are `synchronized` on the singleton service. This makes each mutation and snapshot atomic inside one JVM. It is not a distributed transaction or durable store. Tests include concurrent enrollment pressure.

## Tradeoffs / limitations
Restart loses state. Prerequisite is caller asserted, not independently verified. No identities, audit history, or multi-instance safety. The optional eligibility PATCH is a focused way to test an eligibility change; it is not a policy engine. Capacity is hardcoded to 2 in the default bean. REST mutation failures use result codes rather than distinct HTTP status codes.
