package edu.sen4013.crs.domain;

import java.math.BigDecimal;

/** BAU-style letter grades on the 4.0 scale (spec §3.1). */
public enum LetterGrade {
    AA("4.0"), BA("3.5"), BB("3.0"), CB("2.5"), CC("2.0"), DC("1.5"), DD("1.0"), FD("0.5"), FF("0.0");

    private static final BigDecimal PREREQUISITE_PASS = new BigDecimal("1.0");
    private static final BigDecimal RETAKE_LIMIT = new BigDecimal("2.0");

    private final BigDecimal points;

    LetterGrade(String points) {
        this.points = new BigDecimal(points);
    }

    public BigDecimal points() {
        return points;
    }

    /** DD or better satisfies a prerequisite. */
    public boolean isPassingForPrerequisite() {
        return points.compareTo(PREREQUISITE_PASS) >= 0;
    }

    /** DC, DD, FD, FF may be retaken; CC or better may not. */
    public boolean allowsRetake() {
        return points.compareTo(RETAKE_LIMIT) < 0;
    }
}
