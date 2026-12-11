# Test Plan – CRS (Course Registration System)

Structure loosely follows IEEE 829 / ISO/IEC/IEEE 29119-3.

## 1. Test items
`edu.sen4013.crs.domain`, `edu.sen4013.crs.service`, `edu.sen4013.crs.repository` (Java 17). The CLI (`Main`) and
the seed data (`demo`) are validated through acceptance tests but excluded from coverage and mutation metrics.

## 2. Features to be tested
FR-01..FR-07, BR-01..BR-20, DV-01..DV-08 and invariants INV-1..INV-7 (`docs/requirements.md`).

## 3. Features not tested
Persistence, concurrency, performance, UI (none exist – see incidents INC-06, INC-08).

## 4. Approach (technique → purpose → location)
| Technique | Why it fits CRS | Test classes |
|---|---|---|
| Equivalence partitioning | Many validated inputs with clear valid/invalid classes | `functional/EquivalencePartitioningTest` |
| Boundary value analysis | Inclusive time windows, capacities, credit limits, GPA bands, tuition steps | `functional/BoundaryValueTest` |
| Decision tables | Hold policy (4 conditions) and the precedence of 10 rejection rules | `functional/DecisionTableTest` |
| Acceptance scenarios (validation) | Stakeholder stories on realistic data | `functional/AcceptanceScenarioTest` |
| Statement/branch coverage + gap tests | Find untested code | JaCoCo, `structural/BranchGapTest` |
| MC/DC | Compound boolean decisions (hold policy, overlap) | `structural/McdcTest` |
| Data-flow (all-uses) | Accumulators and latest-attempt map in the GPA calculation | `structural/GpaDataFlowTest` |
| Model-based testing | Stateful enrollment life cycle and FIFO waitlist | `model/*` |
| Combinatorial (pairwise) | 7 interacting input factors (240 valid combinations + 6 invalid levels tested one at a time; INC-12) | `combinatorial/*` |
| Property-based | Invariants that must hold for all inputs | `property/*` (jqwik) |
| Mutation testing | Adequacy of the assertions | PIT |
| Regression + CI | Keep fixed defects fixed | `regression/*`, `.github/workflows/ci.yml` |
| Static analysis | Bug patterns without execution | SpotBugs |

## 5. Pass/fail criteria
All tests pass; JaCoCo line ≥ 90 %, branch ≥ 85 % (build fails otherwise); mutation score target ≥ 80 %. Status at hand-in: all criteria met – mutation score 98 % in the second PIT run (96 % in the first; INC-13, INC-14).

## 6. Suspension / resumption
A failing test is triaged against the specification (code wrong or test wrong) and logged in `docs/incidents.md`.

## 7. Deliverables
Test code, `docs/traceability-matrix.md`, `docs/incidents.md`, `docs/results/*`, the project report.

## 8. Environment
macOS (Darwin 27.2), Temurin JDK 21.0.11 compiling with `--release 17`, Maven 3.9.16, JUnit 5.14.5, AssertJ 3.27.7,
jqwik 1.10.2, JaCoCo 0.8.16, PIT 1.30.2 + pitest-junit5-plugin 1.2.3, SpotBugs maven plugin 4.9.8.2;
CI: GitHub Actions, ubuntu-latest, Temurin 17.

## 9. Schedule
Single day (11 December 2026), phases P0–P9 of the project specification.
