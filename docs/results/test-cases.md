# All executed test cases (from target/surefire-reports)

| # | ID | Test case (display name, parameters) | Class | Result |
|---|---|---|---|---|
| 1 | TC-CMB-01 | every feasible pair of levels of every two factors appears in the CSV | PairwiseCoverageTest | PASSED |
| 2 | TC-CMB-02 | no row contains the infeasible pair (prerequisite MET with a NEW student) | PairwiseCoverageTest | PASSED |
| 3 | TC-CMB-03 | covering array is much smaller than the 240 valid combinations and is reproducible | PairwiseCoverageTest | PASSED |
| 4 | TC-CMB-04 | pairwise row (valid levels only) gives the oracle outcome [10] OPEN,ADVISOR_APPROVED,NONE_REQUIRED,NEW,NEAR_LIMIT,YES,FULL_WL_FULL | RegisterPairwiseTest | PASSED |
| 5 | TC-CMB-04 | pairwise row (valid levels only) gives the oracle outcome [11] OPEN,NONE,MET,PROBATION,NEAR_LIMIT,YES,FULL_WL_FULL | RegisterPairwiseTest | PASSED |
| 6 | TC-CMB-04 | pairwise row (valid levels only) gives the oracle outcome [12] OPEN,NONE,MET,HONOR,LOW,NO,FULL_WL_OPEN | RegisterPairwiseTest | PASSED |
| 7 | TC-CMB-04 | pairwise row (valid levels only) gives the oracle outcome [13] OPEN,ADVISOR_APPROVED,NONE_REQUIRED,NORMAL,NEAR_LIMIT,NO,SEATS | RegisterPairwiseTest | PASSED |
| 8 | TC-CMB-04 | pairwise row (valid levels only) gives the oracle outcome [14] OPEN,ADVISOR_APPROVED,MET,HIGH,NEAR_LIMIT,YES,FULL_WL_OPEN | RegisterPairwiseTest | PASSED |
| 9 | TC-CMB-04 | pairwise row (valid levels only) gives the oracle outcome [15] OPEN,NONE,MET,PROBATION,NEAR_LIMIT,YES,SEATS | RegisterPairwiseTest | PASSED |
| 10 | TC-CMB-04 | pairwise row (valid levels only) gives the oracle outcome [16] OPEN,NONE,NONE_REQUIRED,NEW,LOW,NO,FULL_WL_OPEN | RegisterPairwiseTest | PASSED |
| 11 | TC-CMB-04 | pairwise row (valid levels only) gives the oracle outcome [1] OPEN,NONE,MET,PROBATION,LOW,YES,FULL_WL_OPEN | RegisterPairwiseTest | PASSED |
| 12 | TC-CMB-04 | pairwise row (valid levels only) gives the oracle outcome [2] OPEN,ADVISOR_APPROVED,NONE_REQUIRED,HONOR,NEAR_LIMIT,NO,FULL_WL_FULL | RegisterPairwiseTest | PASSED |
| 13 | TC-CMB-04 | pairwise row (valid levels only) gives the oracle outcome [3] OPEN,ADVISOR_APPROVED,MET,HIGH,NEAR_LIMIT,YES,SEATS | RegisterPairwiseTest | PASSED |
| 14 | TC-CMB-04 | pairwise row (valid levels only) gives the oracle outcome [4] OPEN,NONE,NONE_REQUIRED,NEW,LOW,NO,SEATS | RegisterPairwiseTest | PASSED |
| 15 | TC-CMB-04 | pairwise row (valid levels only) gives the oracle outcome [5] OPEN,ADVISOR_APPROVED,NONE_REQUIRED,NORMAL,LOW,YES,FULL_WL_FULL | RegisterPairwiseTest | PASSED |
| 16 | TC-CMB-04 | pairwise row (valid levels only) gives the oracle outcome [6] OPEN,NONE,MET,NORMAL,NEAR_LIMIT,NO,FULL_WL_OPEN | RegisterPairwiseTest | PASSED |
| 17 | TC-CMB-04 | pairwise row (valid levels only) gives the oracle outcome [7] OPEN,NONE,NONE_REQUIRED,HIGH,LOW,NO,FULL_WL_FULL | RegisterPairwiseTest | PASSED |
| 18 | TC-CMB-04 | pairwise row (valid levels only) gives the oracle outcome [8] OPEN,ADVISOR_APPROVED,NONE_REQUIRED,PROBATION,NEAR_LIMIT,NO,FULL_WL_OPEN | RegisterPairwiseTest | PASSED |
| 19 | TC-CMB-04 | pairwise row (valid levels only) gives the oracle outcome [9] OPEN,NONE,MET,HONOR,LOW,YES,SEATS | RegisterPairwiseTest | PASSED |
| 20 | TC-CMB-05 | single-fault test - one invalid value, all other factors valid [1] period=BEFORE_OPEN | RegisterPairwiseTest | PASSED |
| 21 | TC-CMB-05 | single-fault test - one invalid value, all other factors valid [2] period=AFTER_CLOSE | RegisterPairwiseTest | PASSED |
| 22 | TC-CMB-05 | single-fault test - one invalid value, all other factors valid [3] hold=FINANCIAL | RegisterPairwiseTest | PASSED |
| 23 | TC-CMB-05 | single-fault test - one invalid value, all other factors valid [4] hold=REGISTRAR | RegisterPairwiseTest | PASSED |
| 24 | TC-CMB-05 | single-fault test - one invalid value, all other factors valid [5] hold=ADVISOR_NO_APPROVAL | RegisterPairwiseTest | PASSED |
| 25 | TC-CMB-05 | single-fault test - one invalid value, all other factors valid [6] prerequisite=NOT_MET | RegisterPairwiseTest | PASSED |
| 26 | TC-FUN-UC-01 | honor student registers SEN4013 + SEN4999 without conflict and pays only the 500.00 fee | AcceptanceScenarioTest | PASSED |
| 27 | TC-FUN-UC-02 | a probation student cannot exceed 15 credits | AcceptanceScenarioTest | PASSED |
| 28 | TC-FUN-UC-03 | when the enrolled student drops SEN4013-01, the first waitlisted student is enrolled automatically | AcceptanceScenarioTest | PASSED |
| 29 | TC-FUN-UC-04 | a financial hold blocks registration, an approved advisor hold does not | AcceptanceScenarioTest | PASSED |
| 30 | TC-FUN-UC-05 | a student cannot take two overlapping sections but can choose another section | AcceptanceScenarioTest | PASSED |
| 31 | TC-FUN-UC-06 | a first-year new student gets first-year courses only and a discounted tuition | AcceptanceScenarioTest | PASSED |
| 32 | TC-FUN-UC-07 | failed or low-grade courses can be retaken, passed courses and missing prerequisites cannot | AcceptanceScenarioTest | PASSED |
| 33 | TC-FUN-UC-08 | the scripted CLI demo story produces the specified outcome for every step | AcceptanceScenarioTest | PASSED |
| 34 | TC-FUN-UC-09 | the CLI prints the demo table and the help text (FR-07) | AcceptanceScenarioTest | PASSED |
| 35 | TC-FUN-BVA-01 | registration window bounds are inclusive [1] openAt - 1 min -> REJECTED | BoundaryValueTest | PASSED |
| 36 | TC-FUN-BVA-01 | registration window bounds are inclusive [2] openAt -> ENROLLED | BoundaryValueTest | PASSED |
| 37 | TC-FUN-BVA-01 | registration window bounds are inclusive [3] closeAt -> ENROLLED | BoundaryValueTest | PASSED |
| 38 | TC-FUN-BVA-01 | registration window bounds are inclusive [4] closeAt + 1 min -> REJECTED | BoundaryValueTest | PASSED |
| 39 | TC-FUN-BVA-02 | drop window ends inclusively at dropDeadline [1] between closeAt and dropDeadline -> DROPPED | BoundaryValueTest | PASSED |
| 40 | TC-FUN-BVA-02 | drop window ends inclusively at dropDeadline [2] dropDeadline -> DROPPED | BoundaryValueTest | PASSED |
| 41 | TC-FUN-BVA-02 | drop window ends inclusively at dropDeadline [3] dropDeadline + 1 min -> REJECTED | BoundaryValueTest | PASSED |
| 42 | TC-FUN-BVA-03 | drop at openAt - 1 min gives DROP_PERIOD_CLOSED | BoundaryValueTest | PASSED |
| 43 | TC-FUN-BVA-04 | capacity - 1 enrolled -> next student is ENROLLED | BoundaryValueTest | PASSED |
| 44 | TC-FUN-BVA-05 | exactly capacity enrolled -> next student is WAITLISTED at position 1 | BoundaryValueTest | PASSED |
| 45 | TC-FUN-BVA-06 | waitlist at wl - 1 -> next student is WAITLISTED at position wl | BoundaryValueTest | PASSED |
| 46 | TC-FUN-BVA-07 | section and waitlist full -> SECTION_FULL | BoundaryValueTest | PASSED |
| 47 | TC-FUN-BVA-08 | waitlistCapacity = 0 and section full -> SECTION_FULL | BoundaryValueTest | PASSED |
| 48 | TC-FUN-BVA-09 | enrolled + new credits = limit -> ENROLLED (each standing) [1] standing=NEW_STUDENT | BoundaryValueTest | PASSED |
| 49 | TC-FUN-BVA-09 | enrolled + new credits = limit -> ENROLLED (each standing) [2] standing=PROBATION | BoundaryValueTest | PASSED |
| 50 | TC-FUN-BVA-09 | enrolled + new credits = limit -> ENROLLED (each standing) [3] standing=NORMAL | BoundaryValueTest | PASSED |
| 51 | TC-FUN-BVA-09 | enrolled + new credits = limit -> ENROLLED (each standing) [4] standing=HIGH | BoundaryValueTest | PASSED |
| 52 | TC-FUN-BVA-09 | enrolled + new credits = limit -> ENROLLED (each standing) [5] standing=HONOR | BoundaryValueTest | PASSED |
| 53 | TC-FUN-BVA-10 | enrolled + new credits = limit + 1 -> CREDIT_LIMIT_EXCEEDED (each standing) [1] standing=NEW_STUDENT | BoundaryValueTest | PASSED |
| 54 | TC-FUN-BVA-10 | enrolled + new credits = limit + 1 -> CREDIT_LIMIT_EXCEEDED (each standing) [2] standing=PROBATION | BoundaryValueTest | PASSED |
| 55 | TC-FUN-BVA-10 | enrolled + new credits = limit + 1 -> CREDIT_LIMIT_EXCEEDED (each standing) [3] standing=NORMAL | BoundaryValueTest | PASSED |
| 56 | TC-FUN-BVA-10 | enrolled + new credits = limit + 1 -> CREDIT_LIMIT_EXCEEDED (each standing) [4] standing=HIGH | BoundaryValueTest | PASSED |
| 57 | TC-FUN-BVA-10 | enrolled + new credits = limit + 1 -> CREDIT_LIMIT_EXCEEDED (each standing) [5] standing=HONOR | BoundaryValueTest | PASSED |
| 58 | TC-FUN-BVA-11 | CreditLimitPolicy band boundaries [1] GPA 1.99 -> 15 | BoundaryValueTest | PASSED |
| 59 | TC-FUN-BVA-11 | CreditLimitPolicy band boundaries [2] GPA 2.00 -> 21 | BoundaryValueTest | PASSED |
| 60 | TC-FUN-BVA-11 | CreditLimitPolicy band boundaries [3] GPA 2.99 -> 21 | BoundaryValueTest | PASSED |
| 61 | TC-FUN-BVA-11 | CreditLimitPolicy band boundaries [4] GPA 3.00 -> 24 | BoundaryValueTest | PASSED |
| 62 | TC-FUN-BVA-11 | CreditLimitPolicy band boundaries [5] GPA 3.49 -> 24 | BoundaryValueTest | PASSED |
| 63 | TC-FUN-BVA-11 | CreditLimitPolicy band boundaries [6] GPA 3.50 -> 27 | BoundaryValueTest | PASSED |
| 64 | TC-FUN-BVA-11 | CreditLimitPolicy band boundaries [7] GPA 0.00 -> 15 | BoundaryValueTest | PASSED |
| 65 | TC-FUN-BVA-11 | CreditLimitPolicy band boundaries [8] GPA 4.00 -> 27 | BoundaryValueTest | PASSED |
| 66 | TC-FUN-BVA-12 | no GPA (new student) -> limit 21 | BoundaryValueTest | PASSED |
| 67 | TC-FUN-BVA-13 | end-to-end GPA band boundaries through RegistrationService [1] GPA 1.99 -> 15 | BoundaryValueTest | PASSED |
| 68 | TC-FUN-BVA-13 | end-to-end GPA band boundaries through RegistrationService [2] GPA 2.00 -> 21 | BoundaryValueTest | PASSED |
| 69 | TC-FUN-BVA-13 | end-to-end GPA band boundaries through RegistrationService [3] GPA 2.99 -> 21 | BoundaryValueTest | PASSED |
| 70 | TC-FUN-BVA-13 | end-to-end GPA band boundaries through RegistrationService [4] GPA 3.00 -> 24 | BoundaryValueTest | PASSED |
| 71 | TC-FUN-BVA-13 | end-to-end GPA band boundaries through RegistrationService [5] GPA 3.49 -> 24 | BoundaryValueTest | PASSED |
| 72 | TC-FUN-BVA-13 | end-to-end GPA band boundaries through RegistrationService [6] GPA 3.50 -> 27 | BoundaryValueTest | PASSED |
| 73 | TC-FUN-BVA-14 | GPA is rounded HALF_UP to 2 decimals before the band check [1] 2.995 -> 24 | BoundaryValueTest | PASSED |
| 74 | TC-FUN-BVA-14 | GPA is rounded HALF_UP to 2 decimals before the band check [2] 2.994 -> 21 | BoundaryValueTest | PASSED |
| 75 | TC-FUN-BVA-14 | GPA is rounded HALF_UP to 2 decimals before the band check [3] 1.995 -> 21 | BoundaryValueTest | PASSED |
| 76 | TC-FUN-BVA-14 | GPA is rounded HALF_UP to 2 decimals before the band check [4] 1.994 -> 15 | BoundaryValueTest | PASSED |
| 77 | TC-FUN-BVA-14 | GPA is rounded HALF_UP to 2 decimals before the band check [5] 3.495 -> 27 | BoundaryValueTest | PASSED |
| 78 | TC-FUN-BVA-14 | GPA is rounded HALF_UP to 2 decimals before the band check [6] 3.494 -> 24 | BoundaryValueTest | PASSED |
| 79 | TC-FUN-BVA-15 | end-to-end GPA 2.995 rounds to 3.00 and gives HIGH (24) | BoundaryValueTest | PASSED |
| 80 | TC-FUN-BVA-16 | time slot overlap boundaries [1] touching (end == other.start) | BoundaryValueTest | PASSED |
| 81 | TC-FUN-BVA-16 | time slot overlap boundaries [2] 1 minute overlap | BoundaryValueTest | PASSED |
| 82 | TC-FUN-BVA-16 | time slot overlap boundaries [3] identical slots | BoundaryValueTest | PASSED |
| 83 | TC-FUN-BVA-16 | time slot overlap boundaries [4] same time on different days | BoundaryValueTest | PASSED |
| 84 | TC-FUN-BVA-16 | time slot overlap boundaries [5] one slot inside the other | BoundaryValueTest | PASSED |
| 85 | TC-FUN-BVA-16 | time slot overlap boundaries [6] touching the other way round | BoundaryValueTest | PASSED |
| 86 | TC-FUN-BVA-17 | touching sections can both be ENROLLED; 1 minute overlap gives TIME_CONFLICT | BoundaryValueTest | PASSED |
| 87 | TC-FUN-BVA-18 | year = minYear - 1 -> CLASS_STANDING_NOT_MET; year = minYear -> ENROLLED [1] minYear=2 | BoundaryValueTest | PASSED |
| 88 | TC-FUN-BVA-18 | year = minYear - 1 -> CLASS_STANDING_NOT_MET; year = minYear -> ENROLLED [2] minYear=3 | BoundaryValueTest | PASSED |
| 89 | TC-FUN-BVA-18 | year = minYear - 1 -> CLASS_STANDING_NOT_MET; year = minYear -> ENROLLED [3] minYear=4 | BoundaryValueTest | PASSED |
| 90 | TC-FUN-BVA-19 | tuition credit boundaries (0% scholarship) [1] 0 cr -> 0.00 | BoundaryValueTest | PASSED |
| 91 | TC-FUN-BVA-19 | tuition credit boundaries (0% scholarship) [2] 1 cr -> 3000.00 | BoundaryValueTest | PASSED |
| 92 | TC-FUN-BVA-19 | tuition credit boundaries (0% scholarship) [3] 11 cr -> 28000.00 | BoundaryValueTest | PASSED |
| 93 | TC-FUN-BVA-19 | tuition credit boundaries (0% scholarship) [4] 12 cr -> 28500.00 | BoundaryValueTest | PASSED |
| 94 | TC-FUN-BVA-19 | tuition credit boundaries (0% scholarship) [5] 13 cr -> 28500.00 | BoundaryValueTest | PASSED |
| 95 | TC-FUN-BVA-20 | tuition scholarship boundaries (12 credits) [1] 0% -> 28500.00 | BoundaryValueTest | PASSED |
| 96 | TC-FUN-BVA-20 | tuition scholarship boundaries (12 credits) [2] 1% -> 28220.00 | BoundaryValueTest | PASSED |
| 97 | TC-FUN-BVA-20 | tuition scholarship boundaries (12 credits) [3] 99% -> 780.00 | BoundaryValueTest | PASSED |
| 98 | TC-FUN-BVA-20 | tuition scholarship boundaries (12 credits) [4] 100% -> 500.00 | BoundaryValueTest | PASSED |
| 99 | TC-FUN-BVA-21 | scholarship -1 and 101 are rejected by the tuition calculator [1] scholarship=-1 | BoundaryValueTest | PASSED |
| 100 | TC-FUN-BVA-21 | scholarship -1 and 101 are rejected by the tuition calculator [2] scholarship=101 | BoundaryValueTest | PASSED |
| 101 | TC-FUN-BVA-22 | negative credits are rejected by the tuition calculator | BoundaryValueTest | PASSED |
| 102 | TC-FUN-BVA-23 | tuition oracle values from the specification [1] 0 cr, 0% -> 0.00 | BoundaryValueTest | PASSED |
| 103 | TC-FUN-BVA-23 | tuition oracle values from the specification [2] 3 cr, 0% -> 8000.00 | BoundaryValueTest | PASSED |
| 104 | TC-FUN-BVA-23 | tuition oracle values from the specification [3] 11 cr, 0% -> 28000.00 | BoundaryValueTest | PASSED |
| 105 | TC-FUN-BVA-23 | tuition oracle values from the specification [4] 12 cr, 0% -> 28500.00 | BoundaryValueTest | PASSED |
| 106 | TC-FUN-BVA-23 | tuition oracle values from the specification [5] 12 cr, 50% -> 14500.00 | BoundaryValueTest | PASSED |
| 107 | TC-FUN-BVA-23 | tuition oracle values from the specification [6] 12 cr, 100% -> 500.00 | BoundaryValueTest | PASSED |
| 108 | TC-FUN-BVA-23 | tuition oracle values from the specification [7] 18 cr, 25% -> 21500.00 | BoundaryValueTest | PASSED |
| 109 | TC-FUN-DT-01 | hold policy decision table, all 16 condition combinations (unit) [10] F=false R=true A=true P=false -> blocked=true (R2) | DecisionTableTest | PASSED |
| 110 | TC-FUN-DT-01 | hold policy decision table, all 16 condition combinations (unit) [11] F=false R=true A=false P=true -> blocked=true (R2) | DecisionTableTest | PASSED |
| 111 | TC-FUN-DT-01 | hold policy decision table, all 16 condition combinations (unit) [12] F=false R=true A=false P=false -> blocked=true (R2) | DecisionTableTest | PASSED |
| 112 | TC-FUN-DT-01 | hold policy decision table, all 16 condition combinations (unit) [13] F=false R=false A=true P=false -> blocked=true (R3) | DecisionTableTest | PASSED |
| 113 | TC-FUN-DT-01 | hold policy decision table, all 16 condition combinations (unit) [14] F=false R=false A=true P=true -> blocked=false (R4) | DecisionTableTest | PASSED |
| 114 | TC-FUN-DT-01 | hold policy decision table, all 16 condition combinations (unit) [15] F=false R=false A=false P=true -> blocked=false (R5) | DecisionTableTest | PASSED |
| 115 | TC-FUN-DT-01 | hold policy decision table, all 16 condition combinations (unit) [16] F=false R=false A=false P=false -> blocked=false (R5) | DecisionTableTest | PASSED |
| 116 | TC-FUN-DT-01 | hold policy decision table, all 16 condition combinations (unit) [1] F=true R=true A=true P=true -> blocked=true (R1) | DecisionTableTest | PASSED |
| 117 | TC-FUN-DT-01 | hold policy decision table, all 16 condition combinations (unit) [2] F=true R=true A=true P=false -> blocked=true (R1) | DecisionTableTest | PASSED |
| 118 | TC-FUN-DT-01 | hold policy decision table, all 16 condition combinations (unit) [3] F=true R=true A=false P=true -> blocked=true (R1) | DecisionTableTest | PASSED |
| 119 | TC-FUN-DT-01 | hold policy decision table, all 16 condition combinations (unit) [4] F=true R=true A=false P=false -> blocked=true (R1) | DecisionTableTest | PASSED |
| 120 | TC-FUN-DT-01 | hold policy decision table, all 16 condition combinations (unit) [5] F=true R=false A=true P=true -> blocked=true (R1) | DecisionTableTest | PASSED |
| 121 | TC-FUN-DT-01 | hold policy decision table, all 16 condition combinations (unit) [6] F=true R=false A=true P=false -> blocked=true (R1) | DecisionTableTest | PASSED |
| 122 | TC-FUN-DT-01 | hold policy decision table, all 16 condition combinations (unit) [7] F=true R=false A=false P=true -> blocked=true (R1) | DecisionTableTest | PASSED |
| 123 | TC-FUN-DT-01 | hold policy decision table, all 16 condition combinations (unit) [8] F=true R=false A=false P=false -> blocked=true (R1) | DecisionTableTest | PASSED |
| 124 | TC-FUN-DT-01 | hold policy decision table, all 16 condition combinations (unit) [9] F=false R=true A=true P=true -> blocked=true (R2) | DecisionTableTest | PASSED |
| 125 | TC-FUN-DT-02 | each collapsed hold rule R1..R5 through register() [1] F=true R=false A=false P=false -> HOLD_ACTIVE | DecisionTableTest | PASSED |
| 126 | TC-FUN-DT-02 | each collapsed hold rule R1..R5 through register() [2] F=false R=true A=false P=false -> HOLD_ACTIVE | DecisionTableTest | PASSED |
| 127 | TC-FUN-DT-02 | each collapsed hold rule R1..R5 through register() [3] F=false R=false A=true P=false -> HOLD_ACTIVE | DecisionTableTest | PASSED |
| 128 | TC-FUN-DT-02 | each collapsed hold rule R1..R5 through register() [4] F=false R=false A=true P=true -> ENROLLED | DecisionTableTest | PASSED |
| 129 | TC-FUN-DT-02 | each collapsed hold rule R1..R5 through register() [5] F=false R=false A=false P=false -> ENROLLED | DecisionTableTest | PASSED |
| 130 | TC-FUN-DT-03 | holds never block a drop | DecisionTableTest | PASSED |
| 131 | TC-FUN-DT-04 | named multi-fault precedence rows [1] [CLOSED, HOLD] -> REGISTRATION_CLOSED | DecisionTableTest | PASSED |
| 132 | TC-FUN-DT-04 | named multi-fault precedence rows [2] [HOLD, PREREQUISITE] -> HOLD_ACTIVE | DecisionTableTest | PASSED |
| 133 | TC-FUN-DT-04 | named multi-fault precedence rows [3] [TIME_CONFLICT, CREDIT_LIMIT] -> TIME_CONFLICT | DecisionTableTest | PASSED |
| 134 | TC-FUN-DT-04 | named multi-fault precedence rows [4] [CREDIT_LIMIT, SECTION_FULL] -> CREDIT_LIMIT_EXCEEDED | DecisionTableTest | PASSED |
| 135 | TC-FUN-DT-04 | named multi-fault precedence rows [5] [INACTIVE, HOLD, PREREQUISITE] -> STUDENT_INACTIVE | DecisionTableTest | PASSED |
| 136 | TC-FUN-DT-04 | named multi-fault precedence rows [6] [ALREADY_PASSED, CLASS_STANDING] -> ALREADY_PASSED | DecisionTableTest | PASSED |
| 137 | TC-FUN-DT-04 | named multi-fault precedence rows [7] [CLASS_STANDING, PREREQUISITE] -> CLASS_STANDING_NOT_MET | DecisionTableTest | PASSED |
| 138 | TC-FUN-DT-04 | named multi-fault precedence rows [8] [CLOSED, INACTIVE, HOLD, ALREADY_REGISTERED, ALREADY_PASSED, CLASS_STANDING, PREREQUISITE, TIME_CONFLICT, CREDIT_LIMIT, SECTION_FULL] -> REGISTRATION_CLOSED | DecisionTableTest | PASSED |
| 139 | TC-FUN-DT-04 | named multi-fault precedence rows [9] [INACTIVE, HOLD, ALREADY_REGISTERED, ALREADY_PASSED, CLASS_STANDING, PREREQUISITE, TIME_CONFLICT, CREDIT_LIMIT, SECTION_FULL] -> STUDENT_INACTIVE | DecisionTableTest | PASSED |
| 140 | TC-FUN-DT-05 | every pair of failing rules returns the earlier rule (45 pairs) [10] INACTIVE + HOLD -> INACTIVE | DecisionTableTest | PASSED |
| 141 | TC-FUN-DT-05 | every pair of failing rules returns the earlier rule (45 pairs) [11] INACTIVE + ALREADY_REGISTERED -> INACTIVE | DecisionTableTest | PASSED |
| 142 | TC-FUN-DT-05 | every pair of failing rules returns the earlier rule (45 pairs) [12] INACTIVE + ALREADY_PASSED -> INACTIVE | DecisionTableTest | PASSED |
| 143 | TC-FUN-DT-05 | every pair of failing rules returns the earlier rule (45 pairs) [13] INACTIVE + CLASS_STANDING -> INACTIVE | DecisionTableTest | PASSED |
| 144 | TC-FUN-DT-05 | every pair of failing rules returns the earlier rule (45 pairs) [14] INACTIVE + PREREQUISITE -> INACTIVE | DecisionTableTest | PASSED |
| 145 | TC-FUN-DT-05 | every pair of failing rules returns the earlier rule (45 pairs) [15] INACTIVE + TIME_CONFLICT -> INACTIVE | DecisionTableTest | PASSED |
| 146 | TC-FUN-DT-05 | every pair of failing rules returns the earlier rule (45 pairs) [16] INACTIVE + CREDIT_LIMIT -> INACTIVE | DecisionTableTest | PASSED |
| 147 | TC-FUN-DT-05 | every pair of failing rules returns the earlier rule (45 pairs) [17] INACTIVE + SECTION_FULL -> INACTIVE | DecisionTableTest | PASSED |
| 148 | TC-FUN-DT-05 | every pair of failing rules returns the earlier rule (45 pairs) [18] HOLD + ALREADY_REGISTERED -> HOLD | DecisionTableTest | PASSED |
| 149 | TC-FUN-DT-05 | every pair of failing rules returns the earlier rule (45 pairs) [19] HOLD + ALREADY_PASSED -> HOLD | DecisionTableTest | PASSED |
| 150 | TC-FUN-DT-05 | every pair of failing rules returns the earlier rule (45 pairs) [1] CLOSED + INACTIVE -> CLOSED | DecisionTableTest | PASSED |
| 151 | TC-FUN-DT-05 | every pair of failing rules returns the earlier rule (45 pairs) [20] HOLD + CLASS_STANDING -> HOLD | DecisionTableTest | PASSED |
| 152 | TC-FUN-DT-05 | every pair of failing rules returns the earlier rule (45 pairs) [21] HOLD + PREREQUISITE -> HOLD | DecisionTableTest | PASSED |
| 153 | TC-FUN-DT-05 | every pair of failing rules returns the earlier rule (45 pairs) [22] HOLD + TIME_CONFLICT -> HOLD | DecisionTableTest | PASSED |
| 154 | TC-FUN-DT-05 | every pair of failing rules returns the earlier rule (45 pairs) [23] HOLD + CREDIT_LIMIT -> HOLD | DecisionTableTest | PASSED |
| 155 | TC-FUN-DT-05 | every pair of failing rules returns the earlier rule (45 pairs) [24] HOLD + SECTION_FULL -> HOLD | DecisionTableTest | PASSED |
| 156 | TC-FUN-DT-05 | every pair of failing rules returns the earlier rule (45 pairs) [25] ALREADY_REGISTERED + ALREADY_PASSED -> ALREADY_REGISTERED | DecisionTableTest | PASSED |
| 157 | TC-FUN-DT-05 | every pair of failing rules returns the earlier rule (45 pairs) [26] ALREADY_REGISTERED + CLASS_STANDING -> ALREADY_REGISTERED | DecisionTableTest | PASSED |
| 158 | TC-FUN-DT-05 | every pair of failing rules returns the earlier rule (45 pairs) [27] ALREADY_REGISTERED + PREREQUISITE -> ALREADY_REGISTERED | DecisionTableTest | PASSED |
| 159 | TC-FUN-DT-05 | every pair of failing rules returns the earlier rule (45 pairs) [28] ALREADY_REGISTERED + TIME_CONFLICT -> ALREADY_REGISTERED | DecisionTableTest | PASSED |
| 160 | TC-FUN-DT-05 | every pair of failing rules returns the earlier rule (45 pairs) [29] ALREADY_REGISTERED + CREDIT_LIMIT -> ALREADY_REGISTERED | DecisionTableTest | PASSED |
| 161 | TC-FUN-DT-05 | every pair of failing rules returns the earlier rule (45 pairs) [2] CLOSED + HOLD -> CLOSED | DecisionTableTest | PASSED |
| 162 | TC-FUN-DT-05 | every pair of failing rules returns the earlier rule (45 pairs) [30] ALREADY_REGISTERED + SECTION_FULL -> ALREADY_REGISTERED | DecisionTableTest | PASSED |
| 163 | TC-FUN-DT-05 | every pair of failing rules returns the earlier rule (45 pairs) [31] ALREADY_PASSED + CLASS_STANDING -> ALREADY_PASSED | DecisionTableTest | PASSED |
| 164 | TC-FUN-DT-05 | every pair of failing rules returns the earlier rule (45 pairs) [32] ALREADY_PASSED + PREREQUISITE -> ALREADY_PASSED | DecisionTableTest | PASSED |
| 165 | TC-FUN-DT-05 | every pair of failing rules returns the earlier rule (45 pairs) [33] ALREADY_PASSED + TIME_CONFLICT -> ALREADY_PASSED | DecisionTableTest | PASSED |
| 166 | TC-FUN-DT-05 | every pair of failing rules returns the earlier rule (45 pairs) [34] ALREADY_PASSED + CREDIT_LIMIT -> ALREADY_PASSED | DecisionTableTest | PASSED |
| 167 | TC-FUN-DT-05 | every pair of failing rules returns the earlier rule (45 pairs) [35] ALREADY_PASSED + SECTION_FULL -> ALREADY_PASSED | DecisionTableTest | PASSED |
| 168 | TC-FUN-DT-05 | every pair of failing rules returns the earlier rule (45 pairs) [36] CLASS_STANDING + PREREQUISITE -> CLASS_STANDING | DecisionTableTest | PASSED |
| 169 | TC-FUN-DT-05 | every pair of failing rules returns the earlier rule (45 pairs) [37] CLASS_STANDING + TIME_CONFLICT -> CLASS_STANDING | DecisionTableTest | PASSED |
| 170 | TC-FUN-DT-05 | every pair of failing rules returns the earlier rule (45 pairs) [38] CLASS_STANDING + CREDIT_LIMIT -> CLASS_STANDING | DecisionTableTest | PASSED |
| 171 | TC-FUN-DT-05 | every pair of failing rules returns the earlier rule (45 pairs) [39] CLASS_STANDING + SECTION_FULL -> CLASS_STANDING | DecisionTableTest | PASSED |
| 172 | TC-FUN-DT-05 | every pair of failing rules returns the earlier rule (45 pairs) [3] CLOSED + ALREADY_REGISTERED -> CLOSED | DecisionTableTest | PASSED |
| 173 | TC-FUN-DT-05 | every pair of failing rules returns the earlier rule (45 pairs) [40] PREREQUISITE + TIME_CONFLICT -> PREREQUISITE | DecisionTableTest | PASSED |
| 174 | TC-FUN-DT-05 | every pair of failing rules returns the earlier rule (45 pairs) [41] PREREQUISITE + CREDIT_LIMIT -> PREREQUISITE | DecisionTableTest | PASSED |
| 175 | TC-FUN-DT-05 | every pair of failing rules returns the earlier rule (45 pairs) [42] PREREQUISITE + SECTION_FULL -> PREREQUISITE | DecisionTableTest | PASSED |
| 176 | TC-FUN-DT-05 | every pair of failing rules returns the earlier rule (45 pairs) [43] TIME_CONFLICT + CREDIT_LIMIT -> TIME_CONFLICT | DecisionTableTest | PASSED |
| 177 | TC-FUN-DT-05 | every pair of failing rules returns the earlier rule (45 pairs) [44] TIME_CONFLICT + SECTION_FULL -> TIME_CONFLICT | DecisionTableTest | PASSED |
| 178 | TC-FUN-DT-05 | every pair of failing rules returns the earlier rule (45 pairs) [45] CREDIT_LIMIT + SECTION_FULL -> CREDIT_LIMIT | DecisionTableTest | PASSED |
| 179 | TC-FUN-DT-05 | every pair of failing rules returns the earlier rule (45 pairs) [4] CLOSED + ALREADY_PASSED -> CLOSED | DecisionTableTest | PASSED |
| 180 | TC-FUN-DT-05 | every pair of failing rules returns the earlier rule (45 pairs) [5] CLOSED + CLASS_STANDING -> CLOSED | DecisionTableTest | PASSED |
| 181 | TC-FUN-DT-05 | every pair of failing rules returns the earlier rule (45 pairs) [6] CLOSED + PREREQUISITE -> CLOSED | DecisionTableTest | PASSED |
| 182 | TC-FUN-DT-05 | every pair of failing rules returns the earlier rule (45 pairs) [7] CLOSED + TIME_CONFLICT -> CLOSED | DecisionTableTest | PASSED |
| 183 | TC-FUN-DT-05 | every pair of failing rules returns the earlier rule (45 pairs) [8] CLOSED + CREDIT_LIMIT -> CLOSED | DecisionTableTest | PASSED |
| 184 | TC-FUN-DT-05 | every pair of failing rules returns the earlier rule (45 pairs) [9] CLOSED + SECTION_FULL -> CLOSED | DecisionTableTest | PASSED |
| 185 | TC-FUN-DT-06 | each fault alone gives its own reason (fixture sanity check) [10] SECTION_FULL | DecisionTableTest | PASSED |
| 186 | TC-FUN-DT-06 | each fault alone gives its own reason (fixture sanity check) [1] CLOSED | DecisionTableTest | PASSED |
| 187 | TC-FUN-DT-06 | each fault alone gives its own reason (fixture sanity check) [2] INACTIVE | DecisionTableTest | PASSED |
| 188 | TC-FUN-DT-06 | each fault alone gives its own reason (fixture sanity check) [3] HOLD | DecisionTableTest | PASSED |
| 189 | TC-FUN-DT-06 | each fault alone gives its own reason (fixture sanity check) [4] ALREADY_REGISTERED | DecisionTableTest | PASSED |
| 190 | TC-FUN-DT-06 | each fault alone gives its own reason (fixture sanity check) [5] ALREADY_PASSED | DecisionTableTest | PASSED |
| 191 | TC-FUN-DT-06 | each fault alone gives its own reason (fixture sanity check) [6] CLASS_STANDING | DecisionTableTest | PASSED |
| 192 | TC-FUN-DT-06 | each fault alone gives its own reason (fixture sanity check) [7] PREREQUISITE | DecisionTableTest | PASSED |
| 193 | TC-FUN-DT-06 | each fault alone gives its own reason (fixture sanity check) [8] TIME_CONFLICT | DecisionTableTest | PASSED |
| 194 | TC-FUN-DT-06 | each fault alone gives its own reason (fixture sanity check) [9] CREDIT_LIMIT | DecisionTableTest | PASSED |
| 195 | TC-FUN-DT-07 | no fault -> ENROLLED (fixture sanity check) | DecisionTableTest | PASSED |
| 196 | TC-FUN-DT-08 | unknown student wins over unknown section; unknown section wins over closed period | DecisionTableTest | PASSED |
| 197 | TC-FUN-DT-09 | drop precedence - closed drop period wins over NOT_REGISTERED | DecisionTableTest | PASSED |
| 198 | TC-FUN-DT-10 | tuition decision table credits x scholarship [1] 0 cr, 0% -> 0.00 | DecisionTableTest | PASSED |
| 199 | TC-FUN-DT-10 | tuition decision table credits x scholarship [2] 0 cr, 40% -> 0.00 | DecisionTableTest | PASSED |
| 200 | TC-FUN-DT-10 | tuition decision table credits x scholarship [3] 0 cr, 100% -> 0.00 | DecisionTableTest | PASSED |
| 201 | TC-FUN-DT-10 | tuition decision table credits x scholarship [4] 6 cr, 0% -> 15500.00 | DecisionTableTest | PASSED |
| 202 | TC-FUN-DT-10 | tuition decision table credits x scholarship [5] 6 cr, 40% -> 9500.00 | DecisionTableTest | PASSED |
| 203 | TC-FUN-DT-10 | tuition decision table credits x scholarship [6] 6 cr, 100% -> 500.00 | DecisionTableTest | PASSED |
| 204 | TC-FUN-DT-10 | tuition decision table credits x scholarship [7] 15 cr, 0% -> 28500.00 | DecisionTableTest | PASSED |
| 205 | TC-FUN-DT-10 | tuition decision table credits x scholarship [8] 15 cr, 40% -> 17300.00 | DecisionTableTest | PASSED |
| 206 | TC-FUN-DT-10 | tuition decision table credits x scholarship [9] 15 cr, 100% -> 500.00 | DecisionTableTest | PASSED |
| 207 | TC-FUN-DT-11 | tuitionOf uses ENROLLED credits only (waitlisted credits are not billed) | DecisionTableTest | PASSED |
| 208 | TC-FUN-EP-01 | student year in valid class 1..4 is accepted [1] year=1 | EquivalencePartitioningTest | PASSED |
| 209 | TC-FUN-EP-01 | student year in valid class 1..4 is accepted [2] year=2 | EquivalencePartitioningTest | PASSED |
| 210 | TC-FUN-EP-01 | student year in valid class 1..4 is accepted [3] year=3 | EquivalencePartitioningTest | PASSED |
| 211 | TC-FUN-EP-01 | student year in valid class 1..4 is accepted [4] year=4 | EquivalencePartitioningTest | PASSED |
| 212 | TC-FUN-EP-02 | student year in invalid class <= 0 is rejected [1] year=0 | EquivalencePartitioningTest | PASSED |
| 213 | TC-FUN-EP-02 | student year in invalid class <= 0 is rejected [2] year=-3 | EquivalencePartitioningTest | PASSED |
| 214 | TC-FUN-EP-03 | student year in invalid class >= 5 is rejected [1] year=5 | EquivalencePartitioningTest | PASSED |
| 215 | TC-FUN-EP-03 | student year in invalid class >= 5 is rejected [2] year=9 | EquivalencePartitioningTest | PASSED |
| 216 | TC-FUN-EP-04 | scholarship in valid class 0..100 is accepted | EquivalencePartitioningTest | PASSED |
| 217 | TC-FUN-EP-05 | scholarship in invalid class < 0 is rejected | EquivalencePartitioningTest | PASSED |
| 218 | TC-FUN-EP-06 | scholarship in invalid class > 100 is rejected | EquivalencePartitioningTest | PASSED |
| 219 | TC-FUN-EP-07 | course credits in valid class 1..8 are accepted | EquivalencePartitioningTest | PASSED |
| 220 | TC-FUN-EP-08 | course credits 0 are rejected | EquivalencePartitioningTest | PASSED |
| 221 | TC-FUN-EP-09 | course credits > 8 are rejected | EquivalencePartitioningTest | PASSED |
| 222 | TC-FUN-EP-10 | course minYear outside 1..4 is rejected [1] minYear=0 | EquivalencePartitioningTest | PASSED |
| 223 | TC-FUN-EP-10 | course minYear outside 1..4 is rejected [2] minYear=5 | EquivalencePartitioningTest | PASSED |
| 224 | TC-FUN-EP-11 | section capacity >= 1 is accepted | EquivalencePartitioningTest | PASSED |
| 225 | TC-FUN-EP-12 | section capacity 0 or negative is rejected [1] capacity=0 | EquivalencePartitioningTest | PASSED |
| 226 | TC-FUN-EP-12 | section capacity 0 or negative is rejected [2] capacity=-2 | EquivalencePartitioningTest | PASSED |
| 227 | TC-FUN-EP-13 | waitlist capacity 0 or > 0 is accepted [1] wl=0 | EquivalencePartitioningTest | PASSED |
| 228 | TC-FUN-EP-13 | waitlist capacity 0 or > 0 is accepted [2] wl=3 | EquivalencePartitioningTest | PASSED |
| 229 | TC-FUN-EP-14 | negative waitlist capacity is rejected | EquivalencePartitioningTest | PASSED |
| 230 | TC-FUN-EP-15 | a section without time slots is rejected | EquivalencePartitioningTest | PASSED |
| 231 | TC-FUN-EP-16 | time slot with start < end is accepted | EquivalencePartitioningTest | PASSED |
| 232 | TC-FUN-EP-17 | time slot with start == end is rejected | EquivalencePartitioningTest | PASSED |
| 233 | TC-FUN-EP-18 | time slot with start > end is rejected | EquivalencePartitioningTest | PASSED |
| 234 | TC-FUN-EP-19 | registration period with openAt >= closeAt is rejected | EquivalencePartitioningTest | PASSED |
| 235 | TC-FUN-EP-20 | registration period with dropDeadline < closeAt is rejected | EquivalencePartitioningTest | PASSED |
| 236 | TC-FUN-EP-21 | completed course with attempt < 1 is rejected | EquivalencePartitioningTest | PASSED |
| 237 | TC-FUN-EP-22 | prerequisite grade in passing class AA..DD allows registration [1] grade=AA | EquivalencePartitioningTest | PASSED |
| 238 | TC-FUN-EP-22 | prerequisite grade in passing class AA..DD allows registration [2] grade=BA | EquivalencePartitioningTest | PASSED |
| 239 | TC-FUN-EP-22 | prerequisite grade in passing class AA..DD allows registration [3] grade=BB | EquivalencePartitioningTest | PASSED |
| 240 | TC-FUN-EP-22 | prerequisite grade in passing class AA..DD allows registration [4] grade=CB | EquivalencePartitioningTest | PASSED |
| 241 | TC-FUN-EP-22 | prerequisite grade in passing class AA..DD allows registration [5] grade=CC | EquivalencePartitioningTest | PASSED |
| 242 | TC-FUN-EP-22 | prerequisite grade in passing class AA..DD allows registration [6] grade=DC | EquivalencePartitioningTest | PASSED |
| 243 | TC-FUN-EP-22 | prerequisite grade in passing class AA..DD allows registration [7] grade=DD | EquivalencePartitioningTest | PASSED |
| 244 | TC-FUN-EP-23 | prerequisite grade in failing class FD/FF gives PREREQUISITE_NOT_MET [1] grade=FD | EquivalencePartitioningTest | PASSED |
| 245 | TC-FUN-EP-23 | prerequisite grade in failing class FD/FF gives PREREQUISITE_NOT_MET [2] grade=FF | EquivalencePartitioningTest | PASSED |
| 246 | TC-FUN-EP-24 | earlier grade CC or better gives ALREADY_PASSED [1] grade=AA | EquivalencePartitioningTest | PASSED |
| 247 | TC-FUN-EP-24 | earlier grade CC or better gives ALREADY_PASSED [2] grade=BA | EquivalencePartitioningTest | PASSED |
| 248 | TC-FUN-EP-24 | earlier grade CC or better gives ALREADY_PASSED [3] grade=BB | EquivalencePartitioningTest | PASSED |
| 249 | TC-FUN-EP-24 | earlier grade CC or better gives ALREADY_PASSED [4] grade=CB | EquivalencePartitioningTest | PASSED |
| 250 | TC-FUN-EP-24 | earlier grade CC or better gives ALREADY_PASSED [5] grade=CC | EquivalencePartitioningTest | PASSED |
| 251 | TC-FUN-EP-25 | earlier grade DC..FF allows a retake [1] grade=DC | EquivalencePartitioningTest | PASSED |
| 252 | TC-FUN-EP-25 | earlier grade DC..FF allows a retake [2] grade=DD | EquivalencePartitioningTest | PASSED |
| 253 | TC-FUN-EP-25 | earlier grade DC..FF allows a retake [3] grade=FD | EquivalencePartitioningTest | PASSED |
| 254 | TC-FUN-EP-25 | earlier grade DC..FF allows a retake [4] grade=FF | EquivalencePartitioningTest | PASSED |
| 255 | TC-FUN-EP-26 | register with unknown student id gives UNKNOWN_STUDENT | EquivalencePartitioningTest | PASSED |
| 256 | TC-FUN-EP-27 | register with unknown section id gives UNKNOWN_SECTION | EquivalencePartitioningTest | PASSED |
| 257 | TC-FUN-EP-28 | drop with unknown student id gives UNKNOWN_STUDENT | EquivalencePartitioningTest | PASSED |
| 258 | TC-FUN-EP-29 | drop with unknown section id gives UNKNOWN_SECTION | EquivalencePartitioningTest | PASSED |
| 259 | TC-FUN-EP-30 | inactive student gives STUDENT_INACTIVE | EquivalencePartitioningTest | PASSED |
| 260 | TC-FUN-EP-31 | an inactive hold of any type is ignored [1] type=FINANCIAL | EquivalencePartitioningTest | PASSED |
| 261 | TC-FUN-EP-31 | an inactive hold of any type is ignored [2] type=REGISTRAR | EquivalencePartitioningTest | PASSED |
| 262 | TC-FUN-EP-31 | an inactive hold of any type is ignored [3] type=ADVISOR | EquivalencePartitioningTest | PASSED |
| 263 | TC-FUN-EP-32 | drop of a section the student never registered for gives NOT_REGISTERED | EquivalencePartitioningTest | PASSED |
| 264 | TC-MBT-23 | all action sequences up to depth 6 keep INV-1..7 (bounded exhaustive exploration) | BoundedStateExplorationTest | PASSED |
| 265 | TC-MBT-22 | 200 seeded random walks x 30 steps agree with the reference model and keep INV-1..7 | RandomWalkModelTest | PASSED |
| 266 | TC-MBT-01 | T1 NONE -register [seat free]-> ENROLLED | StateMachineTransitionTest | PASSED |
| 267 | TC-MBT-02 | T2 NONE -register [full, waitlist space]-> WAITLISTED(1) | StateMachineTransitionTest | PASSED |
| 268 | TC-MBT-03 | T3 NONE -register [full, waitlist full]-> NONE / SECTION_FULL | StateMachineTransitionTest | PASSED |
| 269 | TC-MBT-04 | T4 ENROLLED -drop-> DROPPED (and the waitlist head is promoted) | StateMachineTransitionTest | PASSED |
| 270 | TC-MBT-05 | T5 WAITLISTED -drop-> DROPPED (no promotion) | StateMachineTransitionTest | PASSED |
| 271 | TC-MBT-06 | T6 WAITLISTED -seat freed [eligible]-> ENROLLED (promoted) | StateMachineTransitionTest | PASSED |
| 272 | TC-MBT-07 | T7 WAITLISTED -seat freed [time conflict]-> REMOVED_FROM_WAITLIST | StateMachineTransitionTest | PASSED |
| 273 | TC-MBT-08 | T7 WAITLISTED -seat freed [over credit limit]-> REMOVED_FROM_WAITLIST | StateMachineTransitionTest | PASSED |
| 274 | TC-MBT-09 | T8 DROPPED -register [seat free]-> ENROLLED | StateMachineTransitionTest | PASSED |
| 275 | TC-MBT-10 | T9 ENROLLED -register-> ENROLLED / ALREADY_REGISTERED | StateMachineTransitionTest | PASSED |
| 276 | TC-MBT-11 | T10 WAITLISTED -register-> WAITLISTED / ALREADY_REGISTERED | StateMachineTransitionTest | PASSED |
| 277 | TC-MBT-12 | T11 NONE -drop-> NONE / NOT_REGISTERED | StateMachineTransitionTest | PASSED |
| 278 | TC-MBT-13 | T12 DROPPED -drop-> DROPPED / NOT_REGISTERED | StateMachineTransitionTest | PASSED |
| 279 | TC-MBT-14 | T13 REMOVED_FROM_WAITLIST -register [seat free]-> ENROLLED | StateMachineTransitionTest | PASSED |
| 280 | TC-MBT-15 | all-states - one path visits NONE, WAITLISTED, REMOVED_FROM_WAITLIST, ENROLLED, DROPPED | StateMachineTransitionTest | PASSED |
| 281 | TC-MBT-16 | transition pair T2 -> T6 (waitlisted, then promoted) | StateMachineTransitionTest | PASSED |
| 282 | TC-MBT-17 | transition pair T2 -> T7 (waitlisted, then skipped) | StateMachineTransitionTest | PASSED |
| 283 | TC-MBT-18 | transition pair T4 -> T8 (drop, then register again) | StateMachineTransitionTest | PASSED |
| 284 | TC-MBT-19 | transition pair T6 -> T4 (promoted, then drop promotes the next one) | StateMachineTransitionTest | PASSED |
| 285 | TC-MBT-20 | sneak path - drop in REMOVED_FROM_WAITLIST gives NOT_REGISTERED | StateMachineTransitionTest | PASSED |
| 286 | TC-MBT-21 | promotion skips an ineligible head and promotes the next eligible candidate (FIFO) | StateMachineTransitionTest | PASSED |
| 287 | TC-PBT-07 | GPA is empty only for an empty transcript and otherwise within [0.00, 4.00] | GpaProperties | PASSED |
| 288 | TC-PBT-08 | permuting the transcript does not change the GPA | GpaProperties | PASSED |
| 289 | TC-PBT-01 | random register/drop sequences on generated worlds always keep INV-1..INV-7 | InvariantProperties | PASSED |
| 290 | TC-PBT-02 | register then drop (inside the window) does not change other students' state | RegisterDropProperties | PASSED |
| 291 | TC-PBT-03 | overlap is symmetric - a.overlaps(b) == b.overlaps(a) | TimeSlotProperties | PASSED |
| 292 | TC-PBT-04 | every slot overlaps itself; a slot never overlaps a slot on another day | TimeSlotProperties | PASSED |
| 293 | TC-PBT-05 | tuition is monotonic in credits for a fixed scholarship | TuitionProperties | PASSED |
| 294 | TC-PBT-06 | tuition is >= 500.00 when credits > 0, never negative, never above 28,500.00 | TuitionProperties | PASSED |
| 295 | TC-REG-INC-01 | invariant checker accepts a world with empty rosters and waitlists | IncidentRegressionTest | PASSED |
| 296 | TC-REG-INC-02 | a section occupant needs the prerequisite to be a valid fixture | IncidentRegressionTest | PASSED |
| 297 | TC-REG-INC-03 | with 4 students and 2 + 2 places SECTION_FULL cannot occur | IncidentRegressionTest | PASSED |
| 298 | TC-REG-INC-04 | surefire includes *Properties so the jqwik property classes are executed | IncidentRegressionTest | PASSED |
| 299 | TC-REG-INC-05a | a student with two records of the same course and attempt is rejected | IncidentRegressionTest | PASSED |
| 300 | TC-REG-INC-05b | GPA and prerequisite checks reject duplicate attempts instead of depending on order | IncidentRegressionTest | PASSED |
| 301 | TC-REG-INC-05c | distinct attempts are still accepted and the highest attempt counts in any order | IncidentRegressionTest | PASSED |
| 302 | TC-REG-INC-12 | no input masking - the covering array uses only valid levels, every invalid level has its own single-fault test, and no row is stopped by BR-03/BR-05/BR-09 | IncidentRegressionTest | PASSED |
| 303 | TC-STR-BR-01 | repositories - findById(null) branch returns empty; catalog findAll | BranchGapTest | PASSED |
| 304 | TC-STR-BR-02 | Course constructor - null/blank code, null title and null prerequisites branches | BranchGapTest | PASSED |
| 305 | TC-STR-BR-03 | Student constructor - null/blank id and null name/holds/transcript branches | BranchGapTest | PASSED |
| 306 | TC-STR-BR-04 | Student copy methods withHolds / withAdvisorApproval / withActive | BranchGapTest | PASSED |
| 307 | TC-STR-BR-05 | Section constructor - null/blank id and course, null slots, null instructor branches | BranchGapTest | PASSED |
| 308 | TC-STR-BR-06 | Section.overlaps - nested loop, overlap found only on the second slot | BranchGapTest | PASSED |
| 309 | TC-STR-BR-07 | CompletedCourse null/blank code; TimeSlot and Enrollment toString branches | BranchGapTest | PASSED |
| 310 | TC-STR-BR-08 | PrerequisiteChecker.latestAttempts - retake passes a prerequisite that was failed before | BranchGapTest | PASSED |
| 311 | TC-STR-BR-09 | PrerequisiteChecker.latestAttempts - a later failed attempt cancels an earlier pass | BranchGapTest | PASSED |
| 312 | TC-STR-BR-10 | ALREADY_PASSED uses the latest attempt (CC then DC -> retake allowed; DC then CC -> passed) | BranchGapTest | PASSED |
| 313 | TC-STR-BR-11 | RegistrationResult invariants - inconsistent outcome/reason/position combinations are rejected | BranchGapTest | PASSED |
| 314 | TC-STR-BR-12 | RegistrationService queries - unknown ids, no history, not on the waitlist | BranchGapTest | PASSED |
| 315 | TC-STR-BR-13 | RegistrationService.courseOf - a section whose course is missing is a data error | BranchGapTest | PASSED |
| 316 | TC-STR-BR-14 | Enrollment.waitlistPosition - renumbered after a drop ahead; empty when ENROLLED | BranchGapTest | PASSED |
| 317 | TC-STR-DF-01 | empty transcript - def(latest) reaches use in isEmpty() -> GPA empty | GpaDataFlowTest | PASSED |
| 318 | TC-STR-DF-02 | single course - previous == null, totals defined once and used in result | GpaDataFlowTest | PASSED |
| 319 | TC-STR-DF-03 | several courses - loop-carried defs of totalPoints/totalCredits (oracle 2.35) | GpaDataFlowTest | PASSED |
| 320 | TC-STR-DF-04 | retake after original - previous != null and newer attempt replaces it (oracle 2.95) | GpaDataFlowTest | PASSED |
| 321 | TC-STR-DF-05 | retake listed before the original - older attempt must not overwrite (oracle 2.95) | GpaDataFlowTest | PASSED |
| 322 | TC-STR-DF-06 | course missing from the catalog - exception before totals are used | GpaDataFlowTest | PASSED |
| 323 | TC-STR-DF-07 | use(result) - division is rounded HALF_UP to 2 decimals (2.025 -> 2.03) | GpaDataFlowTest | PASSED |
| 324 | TC-STR-MCDC-01 | hold T1 baseline F=0 R=0 A=0 P=0 -> not blocked | McdcTest | PASSED |
| 325 | TC-STR-MCDC-02 | hold T2 F=1 R=0 A=0 P=0 -> blocked (F flips the outcome vs T1) | McdcTest | PASSED |
| 326 | TC-STR-MCDC-03 | hold T3 F=0 R=1 A=0 P=0 -> blocked (R flips the outcome vs T1) | McdcTest | PASSED |
| 327 | TC-STR-MCDC-04 | hold T4 F=0 R=0 A=1 P=0 -> blocked (A flips the outcome vs T1) | McdcTest | PASSED |
| 328 | TC-STR-MCDC-05 | hold T5 F=0 R=0 A=1 P=1 -> not blocked (P flips the outcome vs T4) | McdcTest | PASSED |
| 329 | TC-STR-MCDC-06 | overlap O1 sameDay=T s1<e2=T s2<e1=T -> overlap | McdcTest | PASSED |
| 330 | TC-STR-MCDC-07 | overlap O2 sameDay=F s1<e2=T s2<e1=T -> no overlap (sameDay independent) | McdcTest | PASSED |
| 331 | TC-STR-MCDC-08 | overlap O3 sameDay=T s1<e2=F s2<e1=T -> no overlap (s1<e2 independent) | McdcTest | PASSED |
| 332 | TC-STR-MCDC-09 | overlap O4 sameDay=T s1<e2=T s2<e1=F -> no overlap (s2<e1 independent) | McdcTest | PASSED |
| 333 | TC-STR-BR-15 | BR-17 promotion at exactly the credit limit (18 + 3 = 21 = limit) is allowed [kills RegistrationService:164 ConditionalsBoundary] | MutationGapTest | PASSED |
| 334 | TC-STR-BR-16 | drop message names the promoted student, plain 'Dropped' without promotion [kills RegistrationService:149 EmptyObjectReturnVals] | MutationGapTest | PASSED |
| 335 | TC-STR-BR-17 | RegistrationResult keeps a non-null message [kills RegistrationResult:24 RemoveConditional] | MutationGapTest | PASSED |
| 336 | TC-STR-BR-18 | constructors keep a given fullName / title / instructor (spec §3.2, §3.4, §3.5) [kills Student:13, Course:11, Section:25 RemoveConditional] | MutationGapTest | PASSED |
