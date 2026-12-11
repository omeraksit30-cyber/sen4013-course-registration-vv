package edu.sen4013.crs.service;

import edu.sen4013.crs.domain.AcademicStanding;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;

/**
 * BR-19: standing bands and credit limits. The GPA is rounded to 2 decimals (HALF_UP) <em>before</em> it is
 * compared with the band limits, so 2.995 counts as 3.00 (HIGH).
 */
public final class CreditLimitPolicy {
    private static final BigDecimal TWO = new BigDecimal("2.00");
    private static final BigDecimal THREE = new BigDecimal("3.00");
    private static final BigDecimal THREE_AND_HALF = new BigDecimal("3.50");

    public AcademicStanding standingFor(Optional<BigDecimal> gpa) {
        if (gpa.isEmpty()) {
            return AcademicStanding.NEW_STUDENT;
        }
        BigDecimal rounded = gpa.get().setScale(2, RoundingMode.HALF_UP);
        if (rounded.compareTo(TWO) < 0) {
            return AcademicStanding.PROBATION;
        }
        if (rounded.compareTo(THREE) < 0) {
            return AcademicStanding.NORMAL;
        }
        if (rounded.compareTo(THREE_AND_HALF) < 0) {
            return AcademicStanding.HIGH;
        }
        return AcademicStanding.HONOR;
    }

    public int limitFor(Optional<BigDecimal> gpa) {
        return standingFor(gpa).maxCredits();
    }
}
