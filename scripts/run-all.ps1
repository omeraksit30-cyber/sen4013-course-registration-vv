# Full V&V run on Windows PowerShell: tests + JaCoCo + PIT + SpotBugs + generated summaries.
$ErrorActionPreference = "Stop"
Set-Location (Join-Path $PSScriptRoot "..")
mvn -B clean verify; if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
java -jar target/crs.jar demo | Out-File -Encoding utf8 docs/results/demo-output.txt
mvn -B org.pitest:pitest-maven:mutationCoverage; if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
mvn -B com.github.spotbugs:spotbugs-maven-plugin:4.9.8.2:spotbugs
java scripts/Summarize.java
Write-Host "Done. Reports: target/site/jacoco/index.html, target/pit-reports/index.html, docs/results/"
