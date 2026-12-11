package edu.sen4013.crs.support;

/**
 * Specification-level oracle for the pairwise rows (spec §8.6). It works ONLY on factor levels and applies the
 * precedence table of spec §4.2. It never calls the system under test.
 */
public final class ExpectedOutcomeOracle {
    private ExpectedOutcomeOracle() { }

    /** Returns the expected rejection reason name, or "ENROLLED" / "WAITLISTED". */
    public static String expected(String period, String hold, String prerequisite, String gpaBand, String load,
                                  String timeConflict, String sectionState) {
        if (!"OPEN".equals(period)) {
            return "REGISTRATION_CLOSED";                                     // BR-03
        }
        if ("FINANCIAL".equals(hold) || "REGISTRAR".equals(hold) || "ADVISOR_NO_APPROVAL".equals(hold)) {
            return "HOLD_ACTIVE";                                             // BR-05
        }
        if ("NOT_MET".equals(prerequisite)) {
            return "PREREQUISITE_NOT_MET";                                    // BR-09
        }
        if ("YES".equals(timeConflict)) {
            return "TIME_CONFLICT";                                           // BR-10
        }
        if ("NEAR_LIMIT".equals(load)) {
            return "CREDIT_LIMIT_EXCEEDED";                                   // BR-11: (limit - 2) + 3 > limit
        }
        return switch (sectionState) {                                       // BR-12
            case "SEATS" -> "ENROLLED";
            case "FULL_WL_OPEN" -> "WAITLISTED";
            default -> "SECTION_FULL";
        };
    }
}
