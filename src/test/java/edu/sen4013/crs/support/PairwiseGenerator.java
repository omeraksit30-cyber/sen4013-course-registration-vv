package edu.sen4013.crs.support;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Deterministic greedy pairwise (2-way) covering-array generator in the style of AETG: every new row starts from
 * an uncovered pair, the remaining factors are filled in a random order with the level that covers the most
 * still-uncovered pairs, and the best of {@value #CANDIDATES} candidate rows is kept. Forbidden pairs (constraints)
 * are never placed in a row and are not required to be covered. A fixed seed makes the output reproducible.
 *
 * <p>Run {@code main(outputCsv)} to (re)generate {@code register_pairwise.csv}.
 */
public final class PairwiseGenerator {
    static final int CANDIDATES = 50;
    public static final long SEED = 4013L;

    public record Factor(String name, List<String> levels) { }

    /** A pair of factor levels that must never appear together in one row. */
    public record ForbiddenPair(String factorA, String levelA, String factorB, String levelB) { }

    private PairwiseGenerator() { }

    public static List<String[]> generate(List<Factor> factors, List<ForbiddenPair> forbidden, long seed) {
        Random random = new Random(seed);
        int n = factors.size();
        Set<String> uncovered = new LinkedHashSet<>(requiredPairs(factors, forbidden));
        List<String[]> rows = new ArrayList<>();
        while (!uncovered.isEmpty()) {
            List<String> uncoveredList = new ArrayList<>(uncovered);
            int[] best = null;
            int bestGain = -1;
            for (int c = 0; c < CANDIDATES; c++) {
                int[] row = new int[n];
                Arrays.fill(row, -1);
                String[] seedPair = uncoveredList.get(random.nextInt(uncoveredList.size())).split(":");
                row[Integer.parseInt(seedPair[0])] = Integer.parseInt(seedPair[1]);
                row[Integer.parseInt(seedPair[2])] = Integer.parseInt(seedPair[3]);
                List<Integer> order = new ArrayList<>();
                for (int f = 0; f < n; f++) {
                    if (row[f] < 0) {
                        order.add(f);
                    }
                }
                Collections.shuffle(order, random);
                for (int f : order) {
                    int bestLevel = -1;
                    int bestLevelGain = -1;
                    List<Integer> levels = new ArrayList<>();
                    for (int l = 0; l < factors.get(f).levels().size(); l++) {
                        levels.add(l);
                    }
                    Collections.shuffle(levels, random);
                    for (int l : levels) {
                        if (violates(factors, forbidden, row, f, l)) {
                            continue;
                        }
                        int gain = 0;
                        for (int g = 0; g < n; g++) {
                            if (g != f && row[g] >= 0 && uncovered.contains(key(f, l, g, row[g]))) {
                                gain++;
                            }
                        }
                        if (gain > bestLevelGain) {
                            bestLevelGain = gain;
                            bestLevel = l;
                        }
                    }
                    row[f] = bestLevel;
                }
                int gain = 0;
                for (int a = 0; a < n; a++) {
                    for (int b = a + 1; b < n; b++) {
                        if (uncovered.contains(key(a, row[a], b, row[b]))) {
                            gain++;
                        }
                    }
                }
                if (gain > bestGain) {
                    bestGain = gain;
                    best = row;
                }
            }
            for (int a = 0; a < n; a++) {
                for (int b = a + 1; b < n; b++) {
                    uncovered.remove(key(a, best[a], b, best[b]));
                }
            }
            String[] named = new String[n];
            for (int f = 0; f < n; f++) {
                named[f] = factors.get(f).levels().get(best[f]);
            }
            rows.add(named);
        }
        return rows;
    }

    /** All level pairs of all factor pairs, minus the forbidden ones. Key format "f:l:g:m" with f < g. */
    public static Set<String> requiredPairs(List<Factor> factors, List<ForbiddenPair> forbidden) {
        Set<String> pairs = new LinkedHashSet<>();
        for (int f = 0; f < factors.size(); f++) {
            for (int g = f + 1; g < factors.size(); g++) {
                for (int l = 0; l < factors.get(f).levels().size(); l++) {
                    for (int m = 0; m < factors.get(g).levels().size(); m++) {
                        if (!isForbidden(factors, forbidden, f, l, g, m)) {
                            pairs.add(key(f, l, g, m));
                        }
                    }
                }
            }
        }
        return pairs;
    }

    public static boolean isForbidden(List<Factor> factors, List<ForbiddenPair> forbidden, int f, int l, int g, int m) {
        for (ForbiddenPair p : forbidden) {
            if (matches(factors, p.factorA(), p.levelA(), f, l) && matches(factors, p.factorB(), p.levelB(), g, m)
                    || matches(factors, p.factorA(), p.levelA(), g, m) && matches(factors, p.factorB(), p.levelB(), f, l)) {
                return true;
            }
        }
        return false;
    }

    private static boolean matches(List<Factor> factors, String factor, String level, int f, int l) {
        return factors.get(f).name().equals(factor) && factors.get(f).levels().get(l).equals(level);
    }

    private static boolean violates(List<Factor> factors, List<ForbiddenPair> forbidden, int[] row, int f, int l) {
        for (int g = 0; g < row.length; g++) {
            if (g != f && row[g] >= 0 && isForbidden(factors, forbidden, f, l, g, row[g])) {
                return true;
            }
        }
        return false;
    }

    public static String key(int f, int l, int g, int m) {
        return f < g ? f + ":" + l + ":" + g + ":" + m : g + ":" + m + ":" + f + ":" + l;
    }

    public static String toCsv(List<Factor> factors, List<String[]> rows) {
        StringBuilder sb = new StringBuilder();
        List<String> header = new ArrayList<>();
        factors.forEach(f -> header.add(f.name()));
        sb.append(String.join(",", header)).append('\n');
        for (String[] row : rows) {
            sb.append(String.join(",", row)).append('\n');
        }
        return sb.toString();
    }

    public static void main(String[] args) throws IOException {
        List<String[]> rows = generate(RegisterFactors.FACTORS, RegisterFactors.FORBIDDEN, SEED);
        String csv = toCsv(RegisterFactors.FACTORS, rows);
        Path out = Path.of(args.length > 0 ? args[0] : "src/test/resources/combinatorial/register_pairwise.csv");
        Files.writeString(out, csv, StandardCharsets.UTF_8);
        System.out.println("Wrote " + rows.size() + " pairwise rows to " + out);
    }
}
