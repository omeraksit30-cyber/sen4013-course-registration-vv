package edu.sen4013.crs.combinatorial;

import static org.assertj.core.api.Assertions.assertThat;

import edu.sen4013.crs.support.PairwiseGenerator;
import edu.sen4013.crs.support.RegisterFactors;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Proves that register_pairwise.csv is a valid 2-way covering array for the 7 register factors (spec §8.6). */
class PairwiseCoverageTest {
    private static List<String[]> rows;
    private static String csvText;

    @BeforeAll
    static void load() throws IOException {
        try (InputStream in = PairwiseCoverageTest.class.getResourceAsStream("/combinatorial/register_pairwise.csv")) {
            csvText = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
        rows = new ArrayList<>();
        String[] lines = csvText.split("\n");
        for (int i = 1; i < lines.length; i++) {
            if (!lines[i].isBlank()) {
                rows.add(lines[i].trim().split(","));
            }
        }
    }

    @Test
    @DisplayName("TC-CMB-01: every feasible pair of levels of every two factors appears in the CSV")
    void allPairsCovered() {
        Set<String> covered = new HashSet<>();
        var factors = RegisterFactors.FACTORS;
        for (String[] row : rows) {
            for (int f = 0; f < factors.size(); f++) {
                for (int g = f + 1; g < factors.size(); g++) {
                    covered.add(PairwiseGenerator.key(f, factors.get(f).levels().indexOf(row[f]),
                            g, factors.get(g).levels().indexOf(row[g])));
                }
            }
        }
        Set<String> required = PairwiseGenerator.requiredPairs(factors, RegisterFactors.FORBIDDEN);
        Set<String> missing = new HashSet<>(required);
        missing.removeAll(covered);
        assertThat(missing).as("uncovered pairs").isEmpty();
        assertThat(required).hasSize(221);      // ((sum of levels)^2 - sum of squares) / 2 = (23^2 - 85) / 2 = 222, minus 1 forbidden pair
    }

    @Test
    @DisplayName("TC-CMB-02: no row contains the infeasible pair (prerequisite MET with a NEW student)")
    void constraintRespected() {
        for (String[] row : rows) {
            assertThat("MET".equals(row[2]) && "NEW".equals(row[3])).as(String.join(",", row)).isFalse();
        }
    }

    @Test
    @DisplayName("TC-CMB-03: covering array is much smaller than the 2,700 exhaustive combinations and is reproducible")
    void sizeAndReproducibility() {
        assertThat(RegisterFactors.EXHAUSTIVE).isEqualTo(2700);
        assertThat(rows.size()).isBetween(25, 40);   // lower bound 25 = 5 x 5 (hold x gpaBand)
        String regenerated = PairwiseGenerator.toCsv(RegisterFactors.FACTORS,
                PairwiseGenerator.generate(RegisterFactors.FACTORS, RegisterFactors.FORBIDDEN, PairwiseGenerator.SEED));
        assertThat(csvText).isEqualTo(regenerated);
    }
}
