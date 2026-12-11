# Mutation testing summary (PIT 1.30.2, STRONGER mutators)

Generated from docs/results/runs/pit-before-mutations.xml (first run) and target/pit-reports/mutations.xml (latest run). Score = detected / generated; test strength = detected / (generated - no coverage). Detected = KILLED + TIMED_OUT. Score without equivalent mutants = detected / (generated - equivalent), where equivalent is the manual verdict in docs/results/pit-survivor-analysis.tsv.

| Run | Generated | Detected | Survived | No coverage | Mutation score | Test strength | Score without equivalent |
|---|---|---|---|---|---|---|---|
| First run (before the new tests) | 392 | 378 | 14 | 0 | 96.4% | 96.4% | 98.4% (8 equivalent) |
| Second run (after TC-STR-BR-15..18 and INC-12) | 392 | 384 | 8 | 0 | 98.0% | 98.0% | 100.0% (8 equivalent) |

## Per class (latest run)

| Class | Generated | Detected | Survived | No coverage | Score |
|---|---|---|---|---|---|
| domain.AcademicStanding | 1 | 1 | 0 | 0 | 100.0 |
| domain.CompletedCourse | 8 | 8 | 0 | 0 | 100.0 |
| domain.Course | 20 | 20 | 0 | 0 | 100.0 |
| domain.Enrollment | 10 | 10 | 0 | 0 | 100.0 |
| domain.EnrollmentStatus | 5 | 5 | 0 | 0 | 100.0 |
| domain.Hold | 2 | 2 | 0 | 0 | 100.0 |
| domain.LetterGrade | 9 | 9 | 0 | 0 | 100.0 |
| domain.RegistrationPeriod | 14 | 14 | 0 | 0 | 100.0 |
| domain.Section | 24 | 24 | 0 | 0 | 100.0 |
| domain.Student | 34 | 34 | 0 | 0 | 100.0 |
| domain.TimeSlot | 11 | 11 | 0 | 0 | 100.0 |
| service.CreditLimitPolicy | 17 | 17 | 0 | 0 | 100.0 |
| service.GpaCalculator | 11 | 10 | 1 | 0 | 90.9 |
| service.HoldPolicy | 9 | 9 | 0 | 0 | 100.0 |
| service.PrerequisiteChecker | 18 | 17 | 1 | 0 | 94.4 |
| service.RegistrationResult | 24 | 24 | 0 | 0 | 100.0 |
| service.RegistrationService | 139 | 137 | 2 | 0 | 98.6 |
| service.ScheduleConflictChecker | 4 | 4 | 0 | 0 | 100.0 |
| service.SectionRoster | 15 | 11 | 4 | 0 | 73.3 |
| service.TuitionCalculator | 17 | 17 | 0 | 0 | 100.0 |

## Surviving mutants of the first run

| # | Class | Method | Line | Mutator | Verdict | Why it survived | Action |
|---|---|---|---|---|---|---|---|
| 1 | service.RegistrationService | lambda$drop$0 | 149 | EmptyObjectReturnValsMutator | Test gap | No test read the text of a drop result, so the message with the promoted student's id could be replaced by "" unnoticed (oracle gap: the outcome and promotedStudentId were checked, the message was not). | TC-STR-BR-16 |
| 2 | service.RegistrationService | promoteFromWaitlist | 159 | ConditionalsBoundaryMutator | Equivalent | "enrolledCount() < capacity" vs "<=": promotion runs only after an ENROLLED student is removed, and by INV-4 the section was full, so the count is exactly capacity - 1 on entry and cannot reach capacity inside the loop (a successful promotion returns at once). Both versions take the same path in every state allowed by INV-1/INV-4. | none |
| 3 | service.RegistrationService | promoteFromWaitlist | 164 | ConditionalsBoundaryMutator | Test gap (BVA) | "enrolled + credits > limit" vs ">=": the BR-11 re-check in BR-17 was tested only inside the limit (0 + 3, TC-MBT-06) and one above it (19 + 3 = 22 > 21, TC-MBT-08). The on-point 18 + 3 = 21 = limit was tested for register() but never for promotion - BVA was not repeated on the second place where BR-11 is evaluated. | TC-STR-BR-15 |
| 4 | service.RegistrationService | promoteFromWaitlist | 159 | RemoveConditionalMutator_ORDER_IF | Equivalent | Replaces "enrolledCount() < capacity" by true. Same argument as the boundary mutant on this line: the condition is always true when it is evaluated, so removing it changes nothing. | none |
| 5 | domain.Student | <init> | 13 | RemoveConditionalMutator_EQUAL_IF | Test gap | "if (fullName == null)" replaced by true always sets fullName = id. TC-STR-BR-03 checked only the null branch; no test asserted that a given name is kept (line covered, value never checked). | TC-STR-BR-18 |
| 6 | service.RegistrationResult | <init> | 24 | RemoveConditionalMutator_EQUAL_IF | Test gap | "message == null ? "" : message" replaced by the null branch always gives "". TC-STR-BR-11 checked only the null case; no test compared a non-null message. | TC-STR-BR-17 |
| 7 | domain.Section | <init> | 25 | RemoveConditionalMutator_EQUAL_IF | Test gap | "instructor == null ? "TBA" : instructor" forced to "TBA". TC-STR-BR-05 checked only the null default. | TC-STR-BR-18 |
| 8 | domain.Course | <init> | 11 | RemoveConditionalMutator_EQUAL_IF | Test gap | "if (title == null)" replaced by true always sets title = code. TC-STR-BR-02 checked only the null default. | TC-STR-BR-18 |
| 9 | service.PrerequisiteChecker | latestAttempts | 19 | ConditionalsBoundaryMutator | Equivalent | "attempt > previous.attempt" vs ">=" differs only for two records of the same course with the same attempt number. Since INC-05 that input is rejected by requireUniqueAttempts (DV-08) on line 15, before the loop. The BVA off-points (attempt n then n+1, in both orders) are tested in TC-STR-BR-08/09 and TC-REG-INC-05c; the on-point is infeasible by design, not untested. | none |
| 10 | service.SectionRoster | removeEnrolled | 30 | BooleanFalseReturnValsMutator | Equivalent | The removal still happens; only the returned boolean changes, and no caller reads it (RegistrationService.drop ignores the result). Possible clean-up: make the method void. | none |
| 11 | service.SectionRoster | removeEnrolled | 30 | BooleanTrueReturnValsMutator | Equivalent | As above: return value never used. | none |
| 12 | service.SectionRoster | removeFromWaitlist | 34 | BooleanFalseReturnValsMutator | Equivalent | As above: return value never used. | none |
| 13 | service.SectionRoster | removeFromWaitlist | 34 | BooleanTrueReturnValsMutator | Equivalent | As above: return value never used. | none |
| 14 | service.GpaCalculator | calculate | 25 | ConditionalsBoundaryMutator | Equivalent | Same as PrerequisiteChecker:19: equal attempt numbers of one course are rejected by requireUniqueAttempts (line 21, DV-08) before the loop, so ">" and ">=" cannot be told apart. | none |

## Surviving mutants of the second run

| # | Class | Method | Line | Mutator | Verdict | First-run row |
|---|---|---|---|---|---|---|
| 1 | service.RegistrationService | promoteFromWaitlist | 159 | ConditionalsBoundaryMutator | Equivalent | #2 |
| 2 | service.RegistrationService | promoteFromWaitlist | 159 | RemoveConditionalMutator_ORDER_IF | Equivalent | #4 |
| 3 | service.PrerequisiteChecker | latestAttempts | 19 | ConditionalsBoundaryMutator | Equivalent | #9 |
| 4 | service.SectionRoster | removeEnrolled | 30 | BooleanFalseReturnValsMutator | Equivalent | #10 |
| 5 | service.SectionRoster | removeEnrolled | 30 | BooleanTrueReturnValsMutator | Equivalent | #11 |
| 6 | service.SectionRoster | removeFromWaitlist | 34 | BooleanFalseReturnValsMutator | Equivalent | #12 |
| 7 | service.SectionRoster | removeFromWaitlist | 34 | BooleanTrueReturnValsMutator | Equivalent | #13 |
| 8 | service.GpaCalculator | calculate | 25 | ConditionalsBoundaryMutator | Equivalent | #14 |
