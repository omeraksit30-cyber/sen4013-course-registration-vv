import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

/**
 * Machine-derived results (spec §10). Run from the project root AFTER `mvn clean verify` (and PIT):
 *
 * <pre>  java scripts/Summarize.java</pre>
 *
 * Reads target/surefire-reports/TEST-*.xml, target/site/jacoco/jacoco.csv, target/pit-reports/mutations.xml,
 * docs/results/runs/pit-before-mutations.xml, docs/results/runs/v1.0-surefire/*.xml and target/mbt/*.properties.
 * Writes markdown + HTML tables to docs/results/ and, if docs/report/Project_Report.template.html exists,
 * fills its {{KEY}} placeholders to produce docs/report/Project_Report.html.
 */
public class Summarize {
    static final Path RESULTS = Path.of("docs", "results");
    static final Map<String, String> VALUES = new LinkedHashMap<>();
    static final Map<String, String> FRAGMENTS = new LinkedHashMap<>();
    static final Pattern TC = Pattern.compile("^(TC-([A-Z]+(?:-(?!INC-)[A-Z]+)?)-(?:INC-)?[0-9]+[a-z]?)");

    record Case(String id, String group, String name, String clazz, String status, double time) { }

    public static void main(String[] args) throws Exception {
        Files.createDirectories(RESULTS);
        List<Case> cases = readSurefire(Path.of("target", "surefire-reports"));
        if (cases.isEmpty()) {
            throw new IllegalStateException("no surefire reports - run `mvn clean verify` first");
        }
        tests(cases);
        traceability(cases);
        regressionComparison(cases);
        coverage();
        mutation();
        mbt();
        pairwise();
        demoOutput();
        Files.writeString(RESULTS.resolve("values.properties"), valuesAsProperties(), StandardCharsets.UTF_8);
        fillTemplate();
        System.out.println("Summaries written to " + RESULTS.toAbsolutePath());
    }

    // ---------------------------------------------------------------- surefire

    static List<Case> readSurefire(Path dir) throws Exception {
        List<Case> cases = new ArrayList<>();
        if (!Files.isDirectory(dir)) {
            return cases;
        }
        try (DirectoryStream<Path> files = Files.newDirectoryStream(dir, "TEST-*.xml")) {
            for (Path file : files) {
                Document doc = parse(file);
                NodeList list = doc.getElementsByTagName("testcase");
                for (int i = 0; i < list.getLength(); i++) {
                    Element tc = (Element) list.item(i);
                    String name = tc.getAttribute("name");
                    String status = "PASSED";
                    if (tc.getElementsByTagName("failure").getLength() > 0) {
                        status = "FAILED";
                    } else if (tc.getElementsByTagName("error").getLength() > 0) {
                        status = "ERROR";
                    } else if (tc.getElementsByTagName("skipped").getLength() > 0) {
                        status = "SKIPPED";
                    }
                    Matcher m = TC.matcher(name);
                    String id = m.find() ? m.group(1) : name;
                    String group = m.find(0) ? m.group(2) : "OTHER";
                    String clazz = file.getFileName().toString().replace("TEST-", "").replace(".xml", "");
                    double time = tc.getAttribute("time").isEmpty() ? 0 : Double.parseDouble(tc.getAttribute("time"));
                    cases.add(new Case(id, group, name, clazz, status, time));
                }
            }
        }
        cases.sort((a, b) -> a.clazz().equals(b.clazz()) ? a.name().compareTo(b.name()) : a.clazz().compareTo(b.clazz()));
        return cases;
    }

    static final Map<String, String> TECHNIQUE = new LinkedHashMap<>();
    static {
        TECHNIQUE.put("FUN-EP", "Functional - equivalence partitioning");
        TECHNIQUE.put("FUN-BVA", "Functional - boundary value analysis");
        TECHNIQUE.put("FUN-DT", "Functional - decision tables");
        TECHNIQUE.put("FUN-UC", "Validation - acceptance / use-case scenarios");
        TECHNIQUE.put("STR-MCDC", "Structural - MC/DC");
        TECHNIQUE.put("STR-DF", "Structural - data-flow (all-uses)");
        TECHNIQUE.put("STR-BR", "Structural - branch-gap tests (after JaCoCo)");
        TECHNIQUE.put("MBT", "Model-based testing (state machine, random walk, bounded exploration)");
        TECHNIQUE.put("CMB", "Combinatorial (pairwise)");
        TECHNIQUE.put("PBT", "Property-based testing (jqwik)");
        TECHNIQUE.put("REG", "Regression (one per resolved incident)");
    }

    static void tests(List<Case> cases) throws IOException {
        int passed = 0;
        int failed = 0;
        int errors = 0;
        int skipped = 0;
        Map<String, int[]> byGroup = new LinkedHashMap<>();
        Map<String, java.util.Set<String>> idsByGroup = new LinkedHashMap<>();
        TECHNIQUE.keySet().forEach(g -> {
            byGroup.put(g, new int[3]);
            idsByGroup.put(g, new java.util.TreeSet<>());
        });
        Map<String, int[]> byClass = new TreeMap<>();
        for (Case c : cases) {
            switch (c.status()) {
                case "PASSED" -> passed++;
                case "FAILED" -> failed++;
                case "ERROR" -> errors++;
                default -> skipped++;
            }
            int[] g = byGroup.computeIfAbsent(c.group(), k -> new int[3]);
            idsByGroup.computeIfAbsent(c.group(), k -> new java.util.TreeSet<>()).add(c.id());
            g[0]++;
            if ("PASSED".equals(c.status())) {
                g[1]++;
            } else {
                g[2]++;
            }
            int[] k = byClass.computeIfAbsent(c.clazz(), x -> new int[2]);
            k[0]++;
            if ("PASSED".equals(c.status())) {
                k[1]++;
            }
        }
        int distinctIds = idsByGroup.values().stream().mapToInt(java.util.Set::size).sum();
        VALUES.put("TESTS_TOTAL", String.valueOf(cases.size()));
        VALUES.put("TESTS_PASSED", String.valueOf(passed));
        VALUES.put("TESTS_FAILED", String.valueOf(failed));
        VALUES.put("TESTS_ERRORS", String.valueOf(errors));
        VALUES.put("TESTS_SKIPPED", String.valueOf(skipped));
        VALUES.put("TC_IDS", String.valueOf(distinctIds));
        VALUES.put("TEST_CLASSES", String.valueOf(byClass.size()));

        StringBuilder md = new StringBuilder("# Test execution summary (generated by scripts/Summarize.java)\n\n");
        md.append("Executed test cases (JUnit/jqwik invocations): **").append(cases.size()).append("** - passed ")
                .append(passed).append(", failed ").append(failed).append(", errors ").append(errors)
                .append(", skipped ").append(skipped).append(". Distinct test-case IDs: ").append(distinctIds)
                .append(". Test classes: ").append(byClass.size()).append(".\n\n");
        md.append("| Technique | Group | Test-case IDs | Executions | Passed | Failed/Error |\n|---|---|---|---|---|---|\n");
        StringBuilder html = new StringBuilder("<table><thead><tr><th>Technique</th><th>Group</th><th>Test-case IDs</th>"
                + "<th>Executions</th><th>Passed</th><th>Failed / error</th></tr></thead><tbody>\n");
        for (Map.Entry<String, int[]> e : byGroup.entrySet()) {
            int[] v = e.getValue();
            String label = TECHNIQUE.getOrDefault(e.getKey(), e.getKey());
            int ids = idsByGroup.get(e.getKey()).size();
            md.append("| ").append(label).append(" | TC-").append(e.getKey()).append(" | ").append(ids).append(" | ")
                    .append(v[0]).append(" | ").append(v[1]).append(" | ").append(v[2]).append(" |\n");
            html.append("<tr><td>").append(label).append("</td><td>TC-").append(e.getKey()).append("</td><td class=\"n\">")
                    .append(ids).append("</td><td class=\"n\">").append(v[0]).append("</td><td class=\"n\">").append(v[1])
                    .append("</td><td class=\"n\">").append(v[2]).append("</td></tr>\n");
            VALUES.put("IDS_" + e.getKey().replace('-', '_'), String.valueOf(ids));
            VALUES.put("RUNS_" + e.getKey().replace('-', '_'), String.valueOf(v[0]));
        }
        md.append("| **Total** | | **").append(distinctIds).append("** | **").append(cases.size()).append("** | **")
                .append(passed).append("** | **").append(failed + errors).append("** |\n\n");
        html.append("<tr class=\"total\"><td>Total</td><td></td><td class=\"n\">").append(distinctIds)
                .append("</td><td class=\"n\">").append(cases.size()).append("</td><td class=\"n\">").append(passed)
                .append("</td><td class=\"n\">").append(failed + errors).append("</td></tr></tbody></table>\n");
        FRAGMENTS.put("TECHNIQUE_TABLE", html.toString());

        md.append("## Per test class\n\n| Test class | Executions | Passed |\n|---|---|---|\n");
        StringBuilder classHtml = new StringBuilder("<table><thead><tr><th>Test class</th><th>Executions</th>"
                + "<th>Passed</th></tr></thead><tbody>\n");
        byClass.forEach((k, v) -> {
            md.append("| ").append(k).append(" | ").append(v[0]).append(" | ").append(v[1]).append(" |\n");
            classHtml.append("<tr><td><code>").append(k.replace("edu.sen4013.crs.", "")).append("</code></td><td class=\"n\">")
                    .append(v[0]).append("</td><td class=\"n\">").append(v[1]).append("</td></tr>\n");
        });
        classHtml.append("</tbody></table>\n");
        FRAGMENTS.put("CLASS_TABLE", classHtml.toString());
        Files.writeString(RESULTS.resolve("test-summary.md"), md.toString(), StandardCharsets.UTF_8);

        StringBuilder list = new StringBuilder("# All executed test cases (from target/surefire-reports)\n\n"
                + "| # | ID | Test case (display name, parameters) | Class | Result |\n|---|---|---|---|---|\n");
        StringBuilder listHtml = new StringBuilder("<table class=\"appx\"><thead><tr><th>#</th><th>ID</th>"
                + "<th>Test case (display name and actual parameters)</th><th>Class</th><th>Result</th></tr></thead><tbody>\n");
        int n = 0;
        for (Case c : cases) {
            n++;
            String shortName = (c.name().startsWith(c.id() + ": ") ? c.name().substring(c.id().length() + 2) : c.name())
                    .replaceFirst("(\\S)\\[(\\d+)]", "$1 [$2]");
            String cls = c.clazz().substring(c.clazz().lastIndexOf('.') + 1);
            list.append("| ").append(n).append(" | ").append(c.id()).append(" | ").append(shortName.replace("|", "\\|"))
                    .append(" | ").append(cls).append(" | ").append(c.status()).append(" |\n");
            listHtml.append("<tr><td class=\"n\">").append(n).append("</td><td class=\"id\">").append(c.id()).append("</td><td>")
                    .append(esc(shortName)).append("</td><td>").append(cls).append("</td><td>").append(c.status())
                    .append("</td></tr>\n");
        }
        listHtml.append("</tbody></table>\n");
        FRAGMENTS.put("TEST_CASE_LIST", listHtml.toString());
        Files.writeString(RESULTS.resolve("test-cases.md"), list.toString(), StandardCharsets.UTF_8);
    }

    /** Joins docs/traceability-source.txt (manual requirement mapping) with the real results. */
    static void traceability(List<Case> cases) throws IOException {
        Path source = Path.of("docs", "traceability-source.txt");
        if (!Files.exists(source)) {
            return;
        }
        StringBuilder md = new StringBuilder("# Traceability matrix (generated by scripts/Summarize.java)\n\n"
                + "Requirement mapping: `docs/traceability-source.txt`. Result column: executions of that test case in the "
                + "last `mvn verify` run (surefire XML).\n\n"
                + "| TC ID | Requirement / rule | Technique | Test class#method | Last result |\n|---|---|---|---|---|\n");
        StringBuilder html = new StringBuilder("<table class=\"appx trace\"><thead><tr><th>TC ID</th><th>Requirement / rule</th>"
                + "<th>Technique</th><th>Test class#method</th><th>Last result</th></tr></thead><tbody>\n");
        Map<String, java.util.Set<String>> covered = new TreeMap<>();
        int rows = 0;
        for (String line : Files.readAllLines(source)) {
            if (line.startsWith("#") || line.isBlank()) {
                continue;
            }
            String[] f = line.split("\\|", 5);
            long total = cases.stream().filter(c -> c.id().equals(f[0])).count();
            long ok = cases.stream().filter(c -> c.id().equals(f[0]) && "PASSED".equals(c.status())).count();
            String result = total == 0 ? "NOT RUN" : (ok == total ? "PASSED" : "FAILED") + " (" + ok + "/" + total + ")";
            md.append("| ").append(f[0]).append(" | ").append(f[1]).append(" | ").append(f[2]).append(" | `")
                    .append(f[3]).append("` | ").append(result).append(" |\n");
            html.append("<tr><td class=\"id\">").append(f[0]).append("</td><td>").append(esc(f[1]).replace(",", ", ")).append("</td><td>").append(f[2])
                    .append("</td><td><code>").append(f[3]).append("</code></td><td>").append(result).append("</td></tr>\n");
            for (String r : f[1].split(",")) {
                covered.computeIfAbsent(r.trim().replaceAll(" \\(.*\\)", ""), k -> new java.util.TreeSet<>()).add(f[0]);
            }
            rows++;
        }
        html.append("</tbody></table>\n");
        java.util.Set<String> traced = new java.util.HashSet<>();
        for (String line : Files.readAllLines(source)) {
            if (!line.startsWith("#") && !line.isBlank()) {
                traced.add(line.split("\\|", 2)[0]);
            }
        }
        java.util.Set<String> untraced = new java.util.TreeSet<>();
        cases.stream().map(Case::id).filter(id -> id.startsWith("TC-") && !traced.contains(id)).forEach(untraced::add);
        if (!untraced.isEmpty()) {
            throw new IllegalStateException("test-case IDs missing from docs/traceability-source.txt: " + untraced);
        }
        FRAGMENTS.put("TRACEABILITY_TABLE", html.toString());
        VALUES.put("TRACE_ROWS", String.valueOf(rows));
        md.append("\n## Requirement -> test cases\n\n| Requirement | # test cases |\n|---|---|\n");
        covered.forEach((k, v) -> md.append("| ").append(k).append(" | ").append(v.size()).append(" |\n"));
        Files.writeString(Path.of("docs", "traceability-matrix.md"), md.toString(), StandardCharsets.UTF_8);
    }

    /** v1.0-initial (first full run) vs. the current run. */
    static void regressionComparison(List<Case> current) throws Exception {
        List<Case> v10 = readSurefire(Path.of("docs", "results", "runs", "v1.0-surefire"));
        if (v10.isEmpty()) {
            return;
        }
        long v10Fail = v10.stream().filter(c -> !"PASSED".equals(c.status())).count();
        long curFail = current.stream().filter(c -> !"PASSED".equals(c.status())).count();
        VALUES.put("V10_TOTAL", String.valueOf(v10.size()));
        VALUES.put("V10_FAILED", String.valueOf(v10.stream().filter(c -> "FAILED".equals(c.status())).count()));
        VALUES.put("V10_ERRORS", String.valueOf(v10.stream().filter(c -> "ERROR".equals(c.status())).count()));
        VALUES.put("V10_PASSED", String.valueOf(v10.size() - v10Fail));
        StringBuilder html = new StringBuilder("<table><thead><tr><th>Run</th><th>Executions</th><th>Passed</th>"
                + "<th>Failed / error</th></tr></thead><tbody>\n");
        html.append("<tr><td>v1.0-initial (first full run)</td><td class=\"n\">").append(v10.size()).append("</td><td class=\"n\">")
                .append(v10.size() - v10Fail).append("</td><td class=\"n\">").append(v10Fail).append("</td></tr>\n");
        html.append("<tr><td>final run (v1.2-after-pit)</td><td class=\"n\">").append(current.size()).append("</td><td class=\"n\">")
                .append(current.size() - curFail).append("</td><td class=\"n\">").append(curFail).append("</td></tr>\n");
        html.append("</tbody></table>\n");
        FRAGMENTS.put("REGRESSION_TABLE", html.toString());
        StringBuilder failures = new StringBuilder("<table class=\"appx\"><thead><tr><th>Status</th><th>Class</th>"
                + "<th>Test case (display name and parameters)</th></tr></thead><tbody>\n");
        for (Case c : v10) {
            if (!"PASSED".equals(c.status())) {
                failures.append("<tr><td>").append(c.status()).append("</td><td><code>")
                        .append(c.clazz().substring(c.clazz().lastIndexOf('.') + 1)).append("</code></td><td>")
                        .append(esc(undouble(c.name(), c.id()))).append("</td></tr>\n");
            }
        }
        FRAGMENTS.put("V10_FAILURES", failures.append("</tbody></table>\n").toString());
    }

    // ---------------------------------------------------------------- JaCoCo

    static void coverage() throws IOException {
        Path csv = Path.of("target", "site", "jacoco", "jacoco.csv");
        if (!Files.exists(csv)) {
            return;
        }
        Map<String, long[]> pkgs = new TreeMap<>();
        Map<String, long[]> classes = new TreeMap<>();
        long[] total = new long[6];
        for (String line : Files.readAllLines(csv).subList(1, Files.readAllLines(csv).size())) {
            String[] f = line.split(",");
            long[] v = {Long.parseLong(f[3]), Long.parseLong(f[4]), Long.parseLong(f[5]), Long.parseLong(f[6]),
                    Long.parseLong(f[7]), Long.parseLong(f[8])};   // instr missed/covered, branch m/c, line m/c
            String pkg = f[1].replace("edu.sen4013.crs.", "");
            long[] p = pkgs.computeIfAbsent(pkg, k -> new long[6]);
            for (int i = 0; i < 6; i++) {
                p[i] += v[i];
                total[i] += v[i];
            }
            classes.put(pkg + "." + f[2], v);
        }
        VALUES.put("LINE_PCT", pct(total[5], total[4]));
        VALUES.put("BRANCH_PCT", pct(total[3], total[2]));
        VALUES.put("INSTR_PCT", pct(total[1], total[0]));
        VALUES.put("LINES_COVERED", total[5] + " / " + (total[4] + total[5]));
        VALUES.put("BRANCHES_COVERED", total[3] + " / " + (total[2] + total[3]));
        StringBuilder md = new StringBuilder("# Coverage summary (JaCoCo, generated from target/site/jacoco/jacoco.csv)\n\n"
                + "Main/demo excluded. Total: line " + VALUES.get("LINE_PCT") + "%, branch " + VALUES.get("BRANCH_PCT")
                + "%, instruction " + VALUES.get("INSTR_PCT") + "%.\n\n| Package | Line % | Branch % | Instruction % | Lines (cov/total) | Branches (cov/total) |\n|---|---|---|---|---|---|\n");
        StringBuilder html = new StringBuilder("<table><thead><tr><th>Package</th><th>Line %</th><th>Branch %</th>"
                + "<th>Instruction %</th><th>Lines covered / total</th><th>Branches covered / total</th></tr></thead><tbody>\n");
        pkgs.forEach((k, v) -> {
            md.append("| ").append(k).append(" | ").append(pct(v[5], v[4])).append(" | ").append(pct(v[3], v[2]))
                    .append(" | ").append(pct(v[1], v[0])).append(" | ").append(v[5]).append("/").append(v[4] + v[5])
                    .append(" | ").append(v[3]).append("/").append(v[2] + v[3]).append(" |\n");
            html.append("<tr><td>").append(k).append("</td><td class=\"n\">").append(pct(v[5], v[4])).append("</td><td class=\"n\">")
                    .append(pct(v[3], v[2])).append("</td><td class=\"n\">").append(pct(v[1], v[0])).append("</td><td class=\"n\">")
                    .append(v[5]).append(" / ").append(v[4] + v[5]).append("</td><td class=\"n\">").append(v[3]).append(" / ")
                    .append(v[2] + v[3]).append("</td></tr>\n");
        });
        html.append("<tr class=\"total\"><td>Total</td><td class=\"n\">").append(VALUES.get("LINE_PCT")).append("</td><td class=\"n\">")
                .append(VALUES.get("BRANCH_PCT")).append("</td><td class=\"n\">").append(VALUES.get("INSTR_PCT"))
                .append("</td><td class=\"n\">").append(VALUES.get("LINES_COVERED")).append("</td><td class=\"n\">")
                .append(VALUES.get("BRANCHES_COVERED")).append("</td></tr></tbody></table>\n");
        FRAGMENTS.put("COVERAGE_TABLE", html.toString());
        md.append("\n## Per class\n\n| Class | Line % | Branch % |\n|---|---|---|\n");
        classes.forEach((k, v) -> md.append("| ").append(k).append(" | ").append(pct(v[5], v[4])).append(" | ")
                .append(v[2] + v[3] == 0 ? "n/a" : pct(v[3], v[2])).append(" |\n"));
        Path before = Path.of("docs", "results", "runs", "jacoco-before-branch-gap.csv");
        if (Files.exists(before)) {
            long[] b = new long[6];
            List<String> lines = Files.readAllLines(before);
            for (String line : lines.subList(1, lines.size())) {
                String[] f = line.split(",");
                for (int i = 0; i < 6; i++) {
                    b[i] += Long.parseLong(f[3 + i]);
                }
            }
            VALUES.put("LINE_PCT_BEFORE", pct(b[5], b[4]));
            VALUES.put("BRANCH_PCT_BEFORE", pct(b[3], b[2]));
            md.append("\nBefore the branch-gap tests (TC-STR-BR): line ").append(VALUES.get("LINE_PCT_BEFORE"))
                    .append("%, branch ").append(VALUES.get("BRANCH_PCT_BEFORE")).append("%.\n");
        }
        Files.writeString(RESULTS.resolve("coverage-summary.md"), md.toString(), StandardCharsets.UTF_8);
    }

    // ---------------------------------------------------------------- PIT

    record MutStats(int generated, int killed, int survived, int noCoverage, int timedOut, int other,
                    Map<String, int[]> perClass, List<String[]> survivors) {
        int detected() {
            return killed + timedOut;
        }

        String score() {
            return pct(detected(), generated - detected());
        }

        String strength() {
            int covered = generated - noCoverage;
            return pct(detected(), covered - detected());
        }
    }

    static MutStats readPit(Path xml) throws Exception {
        Document doc = parse(xml);
        NodeList list = doc.getElementsByTagName("mutation");
        int killed = 0;
        int survived = 0;
        int noCov = 0;
        int timedOut = 0;
        int other = 0;
        Map<String, int[]> perClass = new TreeMap<>();
        List<String[]> survivors = new ArrayList<>();
        for (int i = 0; i < list.getLength(); i++) {
            Element m = (Element) list.item(i);
            String status = m.getAttribute("status");
            String clazz = text(m, "mutatedClass").replace("edu.sen4013.crs.", "");
            int[] c = perClass.computeIfAbsent(clazz, k -> new int[4]);  // generated, detected, survived, nocov
            c[0]++;
            switch (status) {
                case "KILLED" -> { killed++; c[1]++; }
                case "TIMED_OUT", "MEMORY_ERROR", "RUN_ERROR" -> { timedOut++; c[1]++; }
                case "SURVIVED" -> {
                    survived++;
                    c[2]++;
                    survivors.add(new String[] {clazz, text(m, "mutatedMethod"), text(m, "lineNumber"),
                            text(m, "mutator").substring(text(m, "mutator").lastIndexOf('.') + 1),
                            text(m, "description")});
                }
                case "NO_COVERAGE" -> { noCov++; c[3]++; }
                default -> other++;
            }
        }
        return new MutStats(list.getLength(), killed, survived, noCov, timedOut, other, perClass, survivors);
    }

    static void mutation() throws Exception {
        Path after = Path.of("target", "pit-reports", "mutations.xml");
        Path before = Path.of("docs", "results", "runs", "pit-before-mutations.xml");
        Path archivedAfter = Path.of("docs", "results", "runs", "pit-after-mutations.xml");
        if (!Files.exists(after) && Files.exists(archivedAfter)) {
            after = archivedAfter;
        }
        if (!Files.exists(after) && Files.exists(before)) {
            System.out.println("target/pit-reports/mutations.xml missing - using the archived first run only");
            after = before;
        }
        if (!Files.exists(after)) {
            System.out.println("No PIT report found (target/pit-reports/mutations.xml) - mutation summary skipped");
            FRAGMENTS.put("MUTATION_SECTION", MUTATION_NOT_RUN);
            FRAGMENTS.put("MUTATION_INCIDENTS", "<tr><td>INC-13</td><td>PIT mutation testing is configured (pom.xml, CI job) but "
                    + "could not be executed in the environment where this report was generated: the sandbox denies the local "
                    + "socket that PIT uses to talk to its minion JVMs (\"Operation not permitted\"). No mutation score is reported.</td>"
                    + "<td>Major (V&amp;V gap)</td><td>Run <code>mvn org.pitest:pitest-maven:mutationCoverage</code> on a normal machine "
                    + "or in the CI job, analyse survivors, add tests, re-run.</td></tr>");
            VALUES.put("MUTATION_KEY_NUMBERS", "mutation testing configured but <b>not executed</b> in this environment (INC-13)");
            return;
        }
        MutStats a = readPit(after);
        // the first run is archived in docs/results/runs before the second run; identical files = only one run so far
        boolean sameRun = Files.exists(before) && Files.mismatch(before, after) == -1L;
        MutStats b = Files.exists(before) && !sameRun ? readPit(before) : null;
        MutStats first = b != null ? b : a;
        Map<String, String[]> analysis = readSurvivorAnalysis();
        VALUES.put("MUT_GENERATED", String.valueOf(a.generated()));
        VALUES.put("MUT_KILLED", String.valueOf(a.detected()));
        VALUES.put("MUT_SURVIVED", String.valueOf(a.survived()));
        VALUES.put("MUT_NOCOV", String.valueOf(a.noCoverage()));
        VALUES.put("MUT_SCORE", a.score());
        VALUES.put("MUT_STRENGTH", a.strength());
        int firstEquivalent = countVerdict(first.survivors(), analysis, "Equivalent");
        int firstGaps = first.survivors().size() - firstEquivalent;
        VALUES.put("MUT_FIRST_EQUIVALENT", String.valueOf(firstEquivalent));
        VALUES.put("MUT_FIRST_GAPS", String.valueOf(firstGaps));
        StringBuilder md = new StringBuilder("# Mutation testing summary (PIT 1.30.2, STRONGER mutators)\n\n"
                + "Generated from docs/results/runs/pit-before-mutations.xml (first run) and target/pit-reports/mutations.xml "
                + "(latest run). Score = detected / generated; test strength = detected / (generated - no coverage). "
                + "Detected = KILLED + TIMED_OUT. Score without equivalent mutants = detected / (generated - equivalent), "
                + "where equivalent is the manual verdict in docs/results/pit-survivor-analysis.tsv.\n\n"
                + "| Run | Generated | Detected | Survived | No coverage | Mutation score | Test strength | Score without equivalent |\n"
                + "|---|---|---|---|---|---|---|---|\n");
        StringBuilder html = new StringBuilder("<table><thead><tr><th>Run</th><th class=\"n\">Generated</th><th class=\"n\">Detected</th>"
                + "<th class=\"n\">Survived</th><th class=\"n\">No coverage</th><th class=\"n\">Mutation score</th>"
                + "<th class=\"n\">Test strength</th><th class=\"n\">Score without equivalent</th></tr></thead><tbody>\n");
        if (b != null) {
            VALUES.put("MUT_SCORE_BEFORE", b.score());
            VALUES.put("MUT_STRENGTH_BEFORE", b.strength());
            VALUES.put("MUT_GENERATED_BEFORE", String.valueOf(b.generated()));
            VALUES.put("MUT_SURVIVED_BEFORE", String.valueOf(b.survived()));
            VALUES.put("MUT_KILLED_BEFORE", String.valueOf(b.detected()));
            VALUES.put("MUT_NOCOV_BEFORE", String.valueOf(b.noCoverage()));
            row(md, html, "First run (before the new tests)", b, firstEquivalent);
        }
        int lastEquivalent = countVerdict(a.survivors(), analysis, "Equivalent");
        row(md, html, b == null ? "First run" : "Second run (after TC-STR-BR-15..18 and INC-12)", a, lastEquivalent);
        html.append("</tbody></table>\n");
        FRAGMENTS.put("MUTATION_TABLE", html.toString());

        md.append("\n## Per class (latest run)\n\n| Class | Generated | Detected | Survived | No coverage | Score |\n|---|---|---|---|---|---|\n");
        StringBuilder perClass = new StringBuilder("<table class=\"small\"><thead><tr><th>Class</th><th class=\"n\">Generated</th>"
                + "<th class=\"n\">Detected</th><th class=\"n\">Survived</th><th class=\"n\">No coverage</th><th class=\"n\">Score</th>"
                + "</tr></thead><tbody>\n");
        a.perClass().forEach((k, v) -> {
            md.append("| ").append(k).append(" | ").append(v[0]).append(" | ").append(v[1]).append(" | ").append(v[2])
                    .append(" | ").append(v[3]).append(" | ").append(pct(v[1], v[0] - v[1])).append(" |\n");
            perClass.append("<tr><td><code>").append(k).append("</code></td><td class=\"n\">").append(v[0])
                    .append("</td><td class=\"n\">").append(v[1]).append("</td><td class=\"n\">").append(v[2])
                    .append("</td><td class=\"n\">").append(v[3]).append("</td><td class=\"n\">")
                    .append(pct(v[1], v[0] - v[1])).append("</td></tr>\n");
        });
        perClass.append("</tbody></table>\n");
        FRAGMENTS.put("MUTATION_CLASS_TABLE", perClass.toString());
        FRAGMENTS.put("SURVIVORS_FIRST", analysedSurvivorTable(md, "Surviving mutants of the first run", first.survivors(), analysis));
        FRAGMENTS.put("MUTATION_SECOND_RUN", b != null
                ? compactSurvivorTable(md, a.survivors(), b.survivors(), analysis)
                : "<div class=\"box\"><b>Second run pending.</b> The tests added for the test gaps (TC-STR-BR-15..18) "
                        + "have not been measured by PIT yet.</div>\n");
        Files.writeString(RESULTS.resolve("mutation-summary.md"), md.toString(), StandardCharsets.UTF_8);
        FRAGMENTS.put("MUTATION_SECTION", "");      // section 4.6 is written in the template from the fragments above
        FRAGMENTS.put("MUTATION_INCIDENTS", "");
        VALUES.put("MUTATION_KEY_NUMBERS", b == null
                ? "mutation score " + a.score() + " % (test strength " + a.strength() + " %, first PIT run)"
                : "mutation score " + b.score() + " % &rarr; " + a.score() + " % (" + b.survived() + " &rarr; " + a.survived()
                        + " surviving mutants)");
    }

    /** Manual verdicts per surviving mutant: key "class|method|line|mutator" -> {verdict, why, action}. */
    static Map<String, String[]> readSurvivorAnalysis() throws IOException {
        Map<String, String[]> map = new LinkedHashMap<>();
        Path tsv = RESULTS.resolve("pit-survivor-analysis.tsv");
        if (!Files.exists(tsv)) {
            return map;
        }
        List<String> lines = Files.readAllLines(tsv, StandardCharsets.UTF_8);
        for (String line : lines.subList(1, lines.size())) {
            if (line.isBlank()) {
                continue;
            }
            String[] f = line.split("\t", -1);
            map.put(f[0] + "|" + f[1] + "|" + f[2] + "|" + f[3], new String[] {f[4], f[5], f[6]});
        }
        return map;
    }

    static String[] verdictOf(String[] survivor, Map<String, String[]> analysis) {
        return analysis.get(survivor[0] + "|" + survivor[1] + "|" + survivor[2] + "|" + survivor[3]);
    }

    static int countVerdict(List<String[]> survivors, Map<String, String[]> analysis, String verdict) {
        int n = 0;
        for (String[] s : survivors) {
            String[] v = verdictOf(s, analysis);
            if (v != null && v[0].startsWith(verdict)) {
                n++;
            }
        }
        return n;
    }

    /** Second-run survivors: one line each, pointing to the row of the first-run table that holds the reasoning. */
    static String compactSurvivorTable(StringBuilder md, List<String[]> survivors, List<String[]> firstRun,
                                       Map<String, String[]> analysis) {
        md.append("\n## Surviving mutants of the second run\n\n| # | Class | Method | Line | Mutator | Verdict | First-run row |\n"
                + "|---|---|---|---|---|---|---|\n");
        StringBuilder html = new StringBuilder("<table class=\"appx mut\"><thead><tr><th>#</th><th>Class</th><th>Method</th>"
                + "<th class=\"n\">Line</th><th>Mutator</th><th>Verdict</th><th>Reason: Table 4.14 row</th></tr></thead><tbody>\n");
        int i = 0;
        for (String[] s : survivors) {
            String[] v = verdictOf(s, analysis);
            String verdict = v == null ? "not analysed yet" : v[0];
            int firstRow = 0;
            for (int k = 0; k < firstRun.size(); k++) {
                if (java.util.Arrays.equals(java.util.Arrays.copyOf(firstRun.get(k), 4), java.util.Arrays.copyOf(s, 4))) {
                    firstRow = k + 1;
                }
            }
            i++;
            String ref = firstRow > 0 ? "#" + firstRow : "new survivor";
            String clazz = s[0].substring(s[0].lastIndexOf('.') + 1);
            String mutator = s[3].replace("Mutator", "").replace("RemoveConditional_", "RemoveConditional ");
            md.append("| ").append(i).append(" | ").append(s[0]).append(" | ").append(s[1]).append(" | ").append(s[2])
                    .append(" | ").append(s[3]).append(" | ").append(verdict).append(" | ").append(ref).append(" |\n");
            html.append("<tr><td class=\"n\">").append(i).append("</td><td><code>").append(clazz).append("</code></td><td><code>")
                    .append(esc(s[1])).append("</code></td><td class=\"n\">").append(s[2]).append("</td><td>").append(mutator)
                    .append("</td><td><b>").append(verdict).append("</b></td><td>").append(ref).append("</td></tr>\n");
        }
        if (survivors.isEmpty()) {
            html.append("<tr><td colspan=\"7\">none</td></tr>\n");
        }
        return html.append("</tbody></table>\n").toString();
    }

    static String analysedSurvivorTable(StringBuilder md, String title, List<String[]> survivors, Map<String, String[]> analysis) {
        md.append("\n## ").append(title).append("\n\n| # | Class | Method | Line | Mutator | Verdict | Why it survived | Action |\n"
                + "|---|---|---|---|---|---|---|---|\n");
        StringBuilder html = new StringBuilder("<table class=\"appx mut\"><thead><tr><th>#</th><th>Class</th><th>Method</th>"
                + "<th class=\"n\">Line</th><th>Mutator</th><th>Verdict</th><th>Why it survived</th><th>Action</th></tr></thead><tbody>\n");
        int i = 0;
        for (String[] s : survivors) {
            String[] v = verdictOf(s, analysis);
            if (v == null) {
                v = new String[] {"not analysed yet", esc(s[4]), "&ndash;"};
            }
            i++;
            String mutator = s[3].replace("Mutator", "").replace("RemoveConditional_", "RemoveConditional ");
            String clazz = s[0].substring(s[0].lastIndexOf('.') + 1);
            md.append("| ").append(i).append(" | ").append(s[0]).append(" | ").append(s[1]).append(" | ").append(s[2])
                    .append(" | ").append(s[3]).append(" | ").append(v[0]).append(" | ").append(v[1]).append(" | ").append(v[2])
                    .append(" |\n");
            html.append("<tr><td class=\"n\">").append(i).append("</td><td><code>").append(clazz).append("</code></td><td><code>")
                    .append(esc(s[1])).append("</code></td><td class=\"n\">").append(s[2]).append("</td><td>").append(mutator)
                    .append("</td><td><b>").append(v[0]).append("</b></td><td>").append(esc(v[1])).append("</td><td>")
                    .append(v[2]).append("</td></tr>\n");
        }
        if (survivors.isEmpty()) {
            html.append("<tr><td colspan=\"8\">none</td></tr>\n");
        }
        return html.append("</tbody></table>\n").toString();
    }

    static final String MUTATION_NOT_RUN = """
            <div class="box"><b>Status: configured, not executed.</b> No mutation score is reported in this document,
            because no PIT run completed in the environment where the report was generated.</div>
            <p><b>What was prepared.</b> <code>pom.xml</code> configures PIT 1.30.2 with the JUnit 5 plugin 1.2.3, the
            <i>STRONGER</i> mutator group (conditionals boundary, negate conditionals, math, increments, return values,
            void method calls, remove conditionals, switch mutations), target classes <code>edu.sen4013.crs.*</code> without
            <code>Main</code> and the demo package, HTML and XML output, and the slow-tagged tests excluded so that every
            mutant runs the fast suite. The GitHub Actions job <code>mutation-testing</code> runs the same goal on
            <code>main</code> or on demand and uploads <code>target/pit-reports</code>.</p>
            <p><b>What happened.</b> The goal <code>mvn org.pitest:pitest-maven:mutationCoverage</code> was started several
            times. PIT first failed while writing a temporary JAR (fixed by pointing <code>java.io.tmpdir</code> to a writable
            folder), then in its coverage stage with <code>Operation not permitted</code>: PIT starts separate "minion" JVMs
            and talks to them through a local socket, and the sandbox in which the AI agent ran the build does not allow
            binding a local port. This is a limitation of the execution environment, not of the SUT or of the tests; it is
            logged as INC-13.</p>
            <p><b>How to complete it.</b> Run the goal on a normal developer machine or let the CI job run; then
            <code>java scripts/Summarize.java</code> reads <code>target/pit-reports/mutations.xml</code> and replaces this
            section with the measured tables (score, test strength, per class, surviving mutants). The planned procedure is:
            keep the first report as <code>docs/results/runs/pit-before-mutations.xml</code>, classify each surviving mutant
            as equivalent or as a test gap, add tests for the gaps, and run PIT again to report the before/after scores.</p>
            <p><b>What can be said without PIT.</b> Line and branch coverage are {{LINE_PCT}} % and {{BRANCH_PCT}} %, but coverage only shows
            that code was executed, not that a fault would be noticed (Inozemtseva &amp; Holmes, 2014). The boundary tests
            check both sides of every relational operator in the rules (e.g. limit and limit + 1 credits, closeAt and closeAt
            + 1 minute), which is exactly what the conditionals-boundary mutator attacks, and almost all assertions compare
            exact values (outcome, reason, position, BigDecimal amounts) rather than "not null". These are reasons to expect a
            high score, <b>not a measurement</b>.</p>
            """;

    static void demoOutput() throws IOException {
        Path demo = RESULTS.resolve("demo-output.txt");
        FRAGMENTS.put("DEMO_OUTPUT", Files.exists(demo) ? esc(Files.readString(demo, StandardCharsets.UTF_8).stripTrailing())
                : "(run `java -jar target/crs.jar demo` first)");
    }

    static void row(StringBuilder md, StringBuilder html, String label, MutStats s, int equivalent) {
        String adjusted = pct(s.detected(), s.generated() - equivalent - s.detected());
        md.append("| ").append(label).append(" | ").append(s.generated()).append(" | ").append(s.detected()).append(" | ")
                .append(s.survived()).append(" | ").append(s.noCoverage()).append(" | ").append(s.score()).append("% | ")
                .append(s.strength()).append("% | ").append(adjusted).append("% (").append(equivalent).append(" equivalent) |\n");
        html.append("<tr><td>").append(label).append("</td><td class=\"n\">").append(s.generated()).append("</td><td class=\"n\">")
                .append(s.detected()).append("</td><td class=\"n\">").append(s.survived()).append("</td><td class=\"n\">")
                .append(s.noCoverage()).append("</td><td class=\"n\">").append(s.score()).append("%</td><td class=\"n\">")
                .append(s.strength()).append("%</td><td class=\"n\">").append(adjusted).append("% (").append(equivalent)
                .append(" eq.)</td></tr>\n");
    }

    // ---------------------------------------------------------------- MBT + pairwise

    static void mbt() throws IOException {
        for (String name : List.of("random-walk-stats", "bounded-exploration-stats")) {
            Path p = Path.of("target", "mbt", name + ".properties");
            if (!Files.exists(p)) {
                p = Path.of("docs", "results", "mbt", name + ".properties");
            }
            if (Files.exists(p)) {
                Properties props = new Properties();
                try (var in = Files.newInputStream(p)) {
                    props.load(in);
                }
                Files.createDirectories(RESULTS.resolve("mbt"));
                if (p.startsWith("target")) {
                    Files.copy(p, RESULTS.resolve("mbt").resolve(name + ".properties"),
                            java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                }
                for (String key : props.stringPropertyNames()) {
                    VALUES.put(("MBT_" + name.split("-")[0] + "_" + key).toUpperCase(Locale.ROOT).replace('.', '_'),
                            props.getProperty(key));
                }
            }
        }
    }

    static void pairwise() throws IOException {
        Path csv = Path.of("src", "test", "resources", "combinatorial", "register_pairwise.csv");
        if (!Files.exists(csv)) {
            return;
        }
        List<String> lines = Files.readAllLines(csv).stream().filter(l -> !l.isBlank()).toList();
        VALUES.put("PAIRWISE_ROWS", String.valueOf(lines.size() - 1));
        StringBuilder html = new StringBuilder("<table class=\"small\"><thead><tr><th>#</th>");
        for (String h : lines.get(0).split(",")) {
            html.append("<th>").append(h).append("</th>");
        }
        html.append("<th>Oracle</th></tr></thead><tbody>\n");
        Map<String, Integer> outcomes = new TreeMap<>();
        for (int i = 1; i < lines.size(); i++) {
            String[] f = lines.get(i).split(",");
            outcomes.merge(oracle(f), 1, Integer::sum);
            html.append("<tr><td class=\"n\">").append(i).append("</td>");
            for (String v : f) {
                html.append("<td>").append(v).append("</td>");
            }
            html.append("<td><b>").append(oracle(f)).append("</b></td></tr>\n");
        }
        FRAGMENTS.put("PAIRWISE_TABLE", html.append("</tbody></table>\n").toString());
        StringBuilder dist = new StringBuilder();
        outcomes.entrySet().stream().sorted((x, y) -> y.getValue() - x.getValue())
                .forEach(e -> dist.append(dist.length() == 0 ? "" : ", ").append(e.getKey()).append(' ').append(e.getValue()));
        VALUES.put("PAIRWISE_OUTCOMES", dist.toString());
        VALUES.put("PAIRWISE_CLOSED", String.valueOf(outcomes.getOrDefault("REGISTRATION_CLOSED", 0)));
        int early = earlyRejections(outcomes);
        VALUES.put("PAIRWISE_MASKED_EARLY", String.valueOf(early));
        int late = outcomes.getOrDefault("TIME_CONFLICT", 0) + outcomes.getOrDefault("CREDIT_LIMIT_EXCEEDED", 0);
        VALUES.put("PAIRWISE_MASKED_LATE", String.valueOf(late));
        VALUES.put("PAIRWISE_REACH_BR12", String.valueOf(lines.size() - 1 - early - late));

        // INC-12: the array before the fix (kept in docs/results/runs) for the before/after comparison
        Path beforeCsv = Path.of("docs", "results", "runs", "pairwise-before-INC12.csv");
        if (Files.exists(beforeCsv)) {
            List<String> old = Files.readAllLines(beforeCsv).stream().filter(l -> !l.isBlank()).toList();
            Map<String, Integer> oldOutcomes = new TreeMap<>();
            for (int i = 1; i < old.size(); i++) {
                oldOutcomes.merge(oracle(old.get(i).split(",")), 1, Integer::sum);
            }
            StringBuilder oldDist = new StringBuilder();
            oldOutcomes.entrySet().stream().sorted((x, y) -> y.getValue() - x.getValue())
                    .forEach(e -> oldDist.append(oldDist.length() == 0 ? "" : ", ").append(e.getKey()).append(' ').append(e.getValue()));
            VALUES.put("PAIRWISE_ROWS_BEFORE", String.valueOf(old.size() - 1));
            VALUES.put("PAIRWISE_OUTCOMES_BEFORE", oldDist.toString());
            VALUES.put("PAIRWISE_MASKED_EARLY_BEFORE", String.valueOf(earlyRejections(oldOutcomes)));
            VALUES.put("PAIRWISE_CLOSED_BEFORE", String.valueOf(oldOutcomes.getOrDefault("REGISTRATION_CLOSED", 0)));
        }
    }

    /** Rows decided by BR-03, BR-05 or BR-09: every later factor of such a row is masked. */
    static int earlyRejections(Map<String, Integer> outcomes) {
        return outcomes.getOrDefault("REGISTRATION_CLOSED", 0) + outcomes.getOrDefault("HOLD_ACTIVE", 0)
                + outcomes.getOrDefault("PREREQUISITE_NOT_MET", 0);
    }

    /** Same precedence rule as the test oracle (spec §4.2), duplicated here only for the report table. */
    static String oracle(String[] f) {
        if (!"OPEN".equals(f[0])) {
            return "REGISTRATION_CLOSED";
        }
        if (List.of("FINANCIAL", "REGISTRAR", "ADVISOR_NO_APPROVAL").contains(f[1])) {
            return "HOLD_ACTIVE";
        }
        if ("NOT_MET".equals(f[2])) {
            return "PREREQUISITE_NOT_MET";
        }
        if ("YES".equals(f[5])) {
            return "TIME_CONFLICT";
        }
        if ("NEAR_LIMIT".equals(f[4])) {
            return "CREDIT_LIMIT_EXCEEDED";
        }
        return switch (f[6]) {
            case "SEATS" -> "ENROLLED";
            case "FULL_WL_OPEN" -> "WAITLISTED";
            default -> "SECTION_FULL";
        };
    }

    // ---------------------------------------------------------------- template

    static void fillTemplate() throws IOException {
        Path template = Path.of("docs", "report", "Project_Report.template.html");
        if (!Files.exists(template)) {
            return;
        }
        String html = Files.readString(template, StandardCharsets.UTF_8);
        for (Map.Entry<String, String> e : FRAGMENTS.entrySet()) {
            html = html.replace("{{" + e.getKey() + "}}", e.getValue());
        }
        for (Map.Entry<String, String> e : VALUES.entrySet()) {
            html = html.replace("{{" + e.getKey() + "}}", e.getValue());
        }
        Matcher left = Pattern.compile("\\{\\{[A-Z0-9_]+}}").matcher(html);
        List<String> missing = new ArrayList<>();
        while (left.find()) {
            missing.add(left.group());
        }
        if (!missing.isEmpty()) {
            throw new IllegalStateException("unfilled placeholders in report template: " + missing);
        }
        Files.writeString(Path.of("docs", "report", "Project_Report.html"), html, StandardCharsets.UTF_8);
        System.out.println("Report written: docs/report/Project_Report.html");
    }

    // ---------------------------------------------------------------- helpers

    static String valuesAsProperties() {
        StringBuilder sb = new StringBuilder("# Key numbers of the last run (generated by scripts/Summarize.java)\n");
        VALUES.forEach((k, v) -> sb.append(k).append('=').append(v).append('\n'));
        return sb.toString();
    }

    static Document parse(Path file) throws Exception {
        DocumentBuilderFactory f = DocumentBuilderFactory.newInstance();
        f.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        return f.newDocumentBuilder().parse(file.toFile());
    }

    static String text(Element e, String tag) {
        NodeList l = e.getElementsByTagName(tag);
        return l.getLength() == 0 ? "" : l.item(0).getTextContent();
    }

    static String pct(long covered, long missed) {
        long total = covered + missed;
        return total == 0 ? "n/a" : String.format(Locale.ROOT, "%.1f", 100.0 * covered / total);
    }

    /** The v1.0 surefire XML repeated the display name before the parameters ("X X[3] args"); keep one copy. */
    static String undouble(String name, String id) {
        int second = name.indexOf(id, id.length());
        if (second <= 0) {
            return name;
        }
        String head = name.substring(0, second).trim();
        String rest = name.substring(second);
        return rest.startsWith(head) ? rest.replaceFirst("(\\S)\\[(\\d+)]", "$1 [$2]") : name;
    }

    static String esc(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
