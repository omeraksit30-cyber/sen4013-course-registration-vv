# Static analysis summary (SpotBugs 4.9.8 via spotbugs-maven-plugin 4.9.8.2, effort Max, threshold Medium)

Command: `mvn com.github.spotbugs:spotbugs-maven-plugin:4.9.8.2:spotbugs` – raw report: `docs/results/runs/spotbugs.xml`.

| # | Bug pattern | Priority | Category | Location | Decision |
|---|---|---|---|---|---|
| 1 | EI_EXPOSE_REP2 | 2 (medium) | MALICIOUS_CODE | `RegistrationService` constructor (line 50), field `catalog` | Accepted – by design. The repositories are injected collaborators that must be shared (dependency injection), not internal state to copy. Not a defect. |

Total findings: 1 (0 high priority). No code change was needed.
