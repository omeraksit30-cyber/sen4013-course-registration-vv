# CRS – Requirements and Business Rules

System under test: **CRS – Course Registration System** (Java 17 library + CLI demo).
Every test case in `docs/traceability-matrix.md` points to one or more IDs below.

## 1. Functional requirements

| ID | Requirement |
|---|---|
| FR-01 | A student can register for a section (`register(studentId, sectionId)`). |
| FR-02 | A student can drop a section they are enrolled in or waitlisted for (`drop(studentId, sectionId)`). |
| FR-03 | The system places a student on the section waitlist when the section is full and waitlist space exists. |
| FR-04 | When an enrolled student drops, the system automatically promotes the first eligible waitlisted student (FIFO). |
| FR-05 | The system reports a student's enrollments, enrolled credits, GPA, academic standing, credit limit and waitlist position. |
| FR-06 | The system calculates term tuition for a student. |
| FR-07 | A CLI demo (`java -jar target/crs.jar demo`) runs a realistic scenario and prints each outcome. |

## 2. Business rules for `register` (evaluated in this order; the first failing rule is returned)

| Order | Rule | Check | Rejection reason |
|---|---|---|---|
| 1 | BR-01 | Student id exists | `UNKNOWN_STUDENT` |
| 2 | BR-02 | Section id exists | `UNKNOWN_SECTION` |
| 3 | BR-03 | `openAt ≤ now ≤ closeAt` | `REGISTRATION_CLOSED` |
| 4 | BR-04 | Student is active | `STUDENT_INACTIVE` |
| 5 | BR-05 | Hold policy allows registration | `HOLD_ACTIVE` |
| 6 | BR-06 | Not already ENROLLED/WAITLISTED in any section of the same course | `ALREADY_REGISTERED` |
| 7 | BR-07 | Course not already passed with CC or better (latest attempt) | `ALREADY_PASSED` |
| 8 | BR-08 | `student.year ≥ course.minYear` | `CLASS_STANDING_NOT_MET` |
| 9 | BR-09 | Every prerequisite passed with DD or better (latest attempt) | `PREREQUISITE_NOT_MET` |
| 10 | BR-10 | No time overlap with any ENROLLED section (waitlisted sections ignored) | `TIME_CONFLICT` |
| 11 | BR-11 | `enrolledCredits + course.credits ≤ creditLimit` (ENROLLED only) | `CREDIT_LIMIT_EXCEEDED` |
| 12 | BR-12 | seat free → ENROLLED; else waitlist space → WAITLISTED (1-based position); else reject | `SECTION_FULL` |

## 3. Business rules for `drop` (in order)

| Order | Rule | Check | Reason |
|---|---|---|---|
| 1 | BR-13 | Student exists | `UNKNOWN_STUDENT` |
| 2 | BR-14 | Section exists | `UNKNOWN_SECTION` |
| 3 | BR-15 | `openAt ≤ now ≤ dropDeadline` | `DROP_PERIOD_CLOSED` |
| 4 | BR-16 | Student is ENROLLED or WAITLISTED in this section | `NOT_REGISTERED` |

* Holds never block dropping. Dropping a WAITLISTED entry removes it; the entries behind it move up by one.
* **BR-17 (promotion):** after an ENROLLED drop, walk the waitlist FIFO; re-check BR-10 and BR-11 for each candidate.
  The first candidate who passes becomes ENROLLED (`promotedStudentId`); a failing candidate becomes
  `REMOVED_FROM_WAITLIST` and the next one is tried. Promotion runs regardless of the date.

## 4. Other rules

* **BR-05 hold policy:** `blocked = F || R || (A && !advisorApproval)`; inactive holds are ignored.
* **BR-18 GPA:** Σ(credits × points) / Σ(credits) over the latest attempt of each course, `BigDecimal`,
  2 decimals HALF_UP; no completed courses → empty GPA → `NEW_STUDENT`.
  Oracle: SEN1001 (4, AA), MATH1001 (3, CB), PHYS1001 (3, FF) → 2.35; PHYS1001 retaken with CC → 2.95.
* **BR-19 credit limit:** NEW_STUDENT 21 · PROBATION (< 2.00) 15 · NORMAL (2.00–2.99) 21 · HIGH (3.00–3.49) 24 ·
  HONOR (≥ 3.50) 27. The GPA is rounded to 2 decimals HALF_UP before it is compared with the bands
  (design decision: 2.995 → 3.00 → HIGH).
* **BR-20 tuition:** 0 cr → 0.00; 1–11 cr → credits × 2,500.00; ≥ 12 cr → 28,000.00 flat;
  discounted = base × (100 − scholarship%) / 100; total = discounted + 500.00 service fee (not discounted).

## 5. Domain validation rules (constructor checks → `IllegalArgumentException`)

| ID | Rule |
|---|---|
| DV-01 | Student year in 1..4 |
| DV-02 | Scholarship percent in 0..100 |
| DV-03 | Course credits in 1..8; minYear in 1..4 |
| DV-04 | Section capacity ≥ 1, waitlistCapacity ≥ 0, at least one time slot |
| DV-05 | TimeSlot start strictly before end; touching slots do not overlap |
| DV-06 | RegistrationPeriod: openAt < closeAt, dropDeadline ≥ closeAt; all bounds inclusive |
| DV-07 | CompletedCourse attempt ≥ 1 |
| DV-08 | A transcript must not contain two records of the same course with the same attempt number (added after INC-05; checked by `Student`, `GpaCalculator` and `PrerequisiteChecker`) |

## 6. System invariants (must hold after every operation)

| ID | Invariant |
|---|---|
| INV-1 | enrolled(section) ≤ capacity |
| INV-2 | waitlist(section) ≤ waitlistCapacity |
| INV-3 | at most one active (ENROLLED/WAITLISTED) entry per (student, course) |
| INV-4 | waitlist non-empty ⇒ section is full |
| INV-5 | no two ENROLLED sections of one student overlap in time |
| INV-6 | enrolledCredits(student) ≤ creditLimit(student) |
| INV-7 | waitlist order is FIFO (relative order never changes, apart from removals) |
