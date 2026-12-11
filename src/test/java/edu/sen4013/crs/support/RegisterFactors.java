package edu.sen4013.crs.support;

import edu.sen4013.crs.support.PairwiseGenerator.Factor;
import edu.sen4013.crs.support.PairwiseGenerator.ForbiddenPair;
import java.util.List;

/** The 7 input factors of {@code register} for combinatorial testing (spec §8.6). */
public final class RegisterFactors {
    public static final List<Factor> FACTORS = List.of(
            new Factor("period", List.of("BEFORE_OPEN", "OPEN", "AFTER_CLOSE")),
            new Factor("hold", List.of("NONE", "FINANCIAL", "REGISTRAR", "ADVISOR_NO_APPROVAL", "ADVISOR_APPROVED")),
            new Factor("prerequisite", List.of("NONE_REQUIRED", "MET", "NOT_MET")),
            new Factor("gpaBand", List.of("NEW", "PROBATION", "NORMAL", "HIGH", "HONOR")),
            new Factor("load", List.of("LOW", "NEAR_LIMIT")),
            new Factor("timeConflict", List.of("NO", "YES")),
            new Factor("sectionState", List.of("SEATS", "FULL_WL_OPEN", "FULL_WL_FULL")));

    /**
     * Infeasible combination: a NEW student has no completed courses, so a prerequisite cannot be MET.
     * 3*5*1*1*2*2*3 = 180 of the 2,700 combinations are infeasible.
     */
    public static final List<ForbiddenPair> FORBIDDEN = List.of(
            new ForbiddenPair("prerequisite", "MET", "gpaBand", "NEW"));

    public static final int EXHAUSTIVE = 3 * 5 * 3 * 5 * 2 * 2 * 3;

    private RegisterFactors() { }
}
