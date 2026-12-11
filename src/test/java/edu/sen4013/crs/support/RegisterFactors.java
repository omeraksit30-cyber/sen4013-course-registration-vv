package edu.sen4013.crs.support;

import edu.sen4013.crs.support.PairwiseGenerator.Factor;
import edu.sen4013.crs.support.PairwiseGenerator.ForbiddenPair;
import java.util.List;
import java.util.Map;

/**
 * The 7 input factors of {@code register} for combinatorial testing (spec §8.6).
 *
 * <p>INC-12 (input masking): in the first covering array the invalid levels of the early rules (BR-03 period,
 * BR-05 hold, BR-09 prerequisite) were mixed into the rows. A row with an invalid value is rejected by that rule
 * and every later factor in the row is never evaluated, so its pairs were "covered" without being tested
 * (19 of 26 rows ended in REGISTRATION_CLOSED). Following the usual practice for negative values (e.g. the "~"
 * prefix in PICT), the covering array now uses only the VALID levels of those three factors, and each invalid
 * level is tested on its own, one at a time, with all other factors at {@link #BASE} values (single-fault
 * tests, {@link #INVALID_VALUES}).
 */
public final class RegisterFactors {

    /** The full input model, including the invalid levels (used only to check that nothing was lost). */
    public static final List<Factor> ALL_LEVELS = List.of(
            new Factor("period", List.of("BEFORE_OPEN", "OPEN", "AFTER_CLOSE")),
            new Factor("hold", List.of("NONE", "FINANCIAL", "REGISTRAR", "ADVISOR_NO_APPROVAL", "ADVISOR_APPROVED")),
            new Factor("prerequisite", List.of("NONE_REQUIRED", "MET", "NOT_MET")),
            new Factor("gpaBand", List.of("NEW", "PROBATION", "NORMAL", "HIGH", "HONOR")),
            new Factor("load", List.of("LOW", "NEAR_LIMIT")),
            new Factor("timeConflict", List.of("NO", "YES")),
            new Factor("sectionState", List.of("SEATS", "FULL_WL_OPEN", "FULL_WL_FULL")));

    /** Factors of the pairwise covering array: valid levels only for period, hold and prerequisite. */
    public static final List<Factor> FACTORS = List.of(
            new Factor("period", List.of("OPEN")),
            new Factor("hold", List.of("NONE", "ADVISOR_APPROVED")),
            new Factor("prerequisite", List.of("NONE_REQUIRED", "MET")),
            new Factor("gpaBand", List.of("NEW", "PROBATION", "NORMAL", "HIGH", "HONOR")),
            new Factor("load", List.of("LOW", "NEAR_LIMIT")),
            new Factor("timeConflict", List.of("NO", "YES")),
            new Factor("sectionState", List.of("SEATS", "FULL_WL_OPEN", "FULL_WL_FULL")));

    /**
     * Infeasible combination: a NEW student has no completed courses, so a prerequisite cannot be MET.
     * In the valid model 1*2*1*1*2*2*3 = 24 of the 240 combinations are infeasible.
     */
    public static final List<ForbiddenPair> FORBIDDEN = List.of(
            new ForbiddenPair("prerequisite", "MET", "gpaBand", "NEW"));

    /** Valid base row for the single-fault tests: every rule passes and the student is ENROLLED. */
    public static final Map<String, String> BASE = Map.of(
            "period", "OPEN", "hold", "NONE", "prerequisite", "NONE_REQUIRED", "gpaBand", "NORMAL",
            "load", "LOW", "timeConflict", "NO", "sectionState", "SEATS");

    /** The invalid (negative) levels, each tested once on its own: factor name -> level. */
    public static final List<String[]> INVALID_VALUES = List.of(
            new String[] {"period", "BEFORE_OPEN"},
            new String[] {"period", "AFTER_CLOSE"},
            new String[] {"hold", "FINANCIAL"},
            new String[] {"hold", "REGISTRAR"},
            new String[] {"hold", "ADVISOR_NO_APPROVAL"},
            new String[] {"prerequisite", "NOT_MET"});

    /** Exhaustive size of the valid model (1*2*2*5*2*2*3). */
    public static final int EXHAUSTIVE = 1 * 2 * 2 * 5 * 2 * 2 * 3;

    /** Exhaustive size of the full model with the invalid levels (3*5*3*5*2*2*3), for comparison. */
    public static final int EXHAUSTIVE_ALL_LEVELS = 3 * 5 * 3 * 5 * 2 * 2 * 3;

    /** Returns the base row with one factor replaced, in the column order of {@link #FACTORS}. */
    public static String[] baseWith(String factor, String level) {
        String[] row = new String[FACTORS.size()];
        for (int f = 0; f < FACTORS.size(); f++) {
            String name = FACTORS.get(f).name();
            row[f] = name.equals(factor) ? level : BASE.get(name);
        }
        return row;
    }

    private RegisterFactors() { }
}
