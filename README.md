# CRS – Course Registration System: Verification & Validation

SEN4013 Software Verification and Validation – project of **Ömer Akşit (2104201)**, Bahçeşehir University, Fall 2026-2027.
Instructor: Derya Bodur.

CRS is a small Java 17 library with a CLI demo. Students register for and drop course sections. The system checks
holds, prerequisites, class standing, time conflicts and a GPA-based credit limit. It manages capacity and a FIFO
waitlist with automatic promotion, and it calculates tuition. The project applies and documents many V&V techniques
on this system.

## Results of the final run (tag `v1.1-after-vv`)

| Metric | Value |
| --- | --- |
| Test executions (JUnit 5 + jqwik, every parameterized row counted) | 335 – all passed |
| Designed test-case IDs / test classes | 147 / 18 |
| Line / branch coverage (JaCoCo) | 100.0 % (424/424) / 99.6 % (265/266) |
| First full run (`v1.0-initial`) | 306 executions, 9 failures, 2 errors |
| Model-based: random walks / bounded exploration | 6,000 steps equal to the reference model / 55,986 sequences without an invariant violation |
| Pairwise | 26 rows instead of 2,700 combinations, all 221 pairs covered |
| Incidents | 5 resolved (1 real SUT defect, INC-05), 8 open (INC-06..13) |
| Mutation testing (PIT) | configured, **not executed** where the project was built (sandbox blocked PIT's local socket, INC-13) |

All numbers are generated from the real reports by `scripts/Summarize.java` into `docs/results/`.

## Requirements

- JDK 17 or newer (CI uses Temurin 17), Maven 3.9+
- Google Chrome (or Edge on Windows) only to rebuild the report PDF

## Commands

```bash
mvn clean verify                                   # all tests + JaCoCo report and gate (line >= 90 %, branch >= 85 %)
java -jar target/crs.jar demo                      # 20-step demo story with the fixed clock 2026-12-11 10:00
java -jar target/crs.jar help
mvn org.pitest:pitest-maven:mutationCoverage       # mutation testing -> target/pit-reports/index.html
mvn spotbugs:spotbugs                              # static analysis (optional) -> target/spotbugsXml.xml
java scripts/Summarize.java                        # docs/results/* + docs/report/Project_Report.html from the reports
scripts/build-pdfs.sh                              # report PDF (Windows: scripts\build-pdfs.ps1)
scripts/run-all.sh                                 # verify, demo, PIT, SpotBugs, Summarize (Windows: scripts\run-all.ps1)
```

Reports: `target/site/jacoco/index.html`, `target/surefire-reports/`, `target/pit-reports/index.html`.

### Completing mutation testing (INC-13)

1. `mvn clean verify` then `mvn org.pitest:pitest-maven:mutationCoverage`
2. Keep the first result: `cp target/pit-reports/mutations.xml docs/results/runs/pit-before-mutations.xml`
3. Look at the surviving mutants in `target/pit-reports/index.html`; for each one decide "equivalent" or "test gap",
   add tests for the gaps and record new incidents in `docs/incidents.md`.
4. Run PIT again, then `java scripts/Summarize.java` and `scripts/build-pdfs.sh`. Section 4.6 of the report is then
   filled with the measured before/after tables automatically.

## Repository layout

```text
src/main/java/edu/sen4013/crs/   domain, repository, service, demo, Main
src/test/java/edu/sen4013/crs/   functional, structural, model, combinatorial, property, regression, support
docs/requirements.md             FR-01..07, BR-01..20, DV-01..08, INV-1..7
docs/test-plan.md                strategy, techniques, entry/exit criteria
docs/incidents.md                incident log (IEEE 829 style)
docs/traceability-matrix.md      requirement -> test case -> result (generated)
docs/results/                    generated summaries, logs of the real runs (runs/)
docs/report/                     Project_Report.template.html -> Project_Report.html (generated)
docs/presentation/               slides.html, speech_script.md, recording_checklist.md
docs/ai-declaration/             AI_Declaration.html (supplied by the student, used unchanged)
deliverables/                    the PDFs to submit
.github/workflows/ci.yml         GitHub Actions: build + tests + coverage gate + demo; PIT job on main / on demand
```

## Git history and tags

- `v1.0-initial` – first full run of the complete suite (306 executions, 9 failures, 2 errors; see `docs/incidents.md`)
- `v1.1-after-vv` – after the incident fixes and the branch-gap tests (335 executions, all passed)

## Publishing to GitHub (for Ömer – not done automatically)

Because of the sandbox, the Git metadata was created next to the project, in `../crs-gitdir`, and not in
`course-registration-vv/.git`. Move it into place once, then push:

```bash
cd ~/Downloads/SEN4013ProjectOmerAksit
mv crs-gitdir course-registration-vv/.git
cd course-registration-vv
git config --unset core.worktree
git status                      # must say: "On branch main, nothing to commit, working tree clean"
# create an EMPTY repository on github.com (no README, no .gitignore), then:
git remote add origin https://github.com/<your-user>/course-registration-vv.git
git push -u origin main --tags
```

Then open the **Actions** tab and check that the "CI" workflow is green. Put the repository URL in place of
`<REPO_URL>` on the cover of `docs/report/Project_Report.template.html`, run `java scripts/Summarize.java` and
`scripts/build-pdfs.sh` again.

## Use of AI tools

Claude (Anthropic) was used for planning, the specification and the Part 1 tools review; Claude Code (Anthropic) was
used to generate code and tests, run the analyses and draft the report and presentation. See the Student AI
Declaration (Appendix D of the report, and `deliverables/SEN4013_AI_Declaration_Omer_Aksit_2104201.pdf`).
