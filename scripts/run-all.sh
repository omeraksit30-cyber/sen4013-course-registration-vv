#!/usr/bin/env bash
# Full V&V run: tests + JaCoCo (+ coverage check) + PIT + SpotBugs + generated summaries.
set -euo pipefail
cd "$(dirname "$0")/.."
mvn -B clean verify
java -jar target/crs.jar demo > docs/results/demo-output.txt
mvn -B org.pitest:pitest-maven:mutationCoverage
mvn -B com.github.spotbugs:spotbugs-maven-plugin:4.9.8.2:spotbugs || echo "SpotBugs failed (optional step)"
java scripts/Summarize.java
echo "Done. Reports: target/site/jacoco/index.html, target/pit-reports/index.html, docs/results/"
