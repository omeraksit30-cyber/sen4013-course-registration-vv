package edu.sen4013.crs.domain;

/** Academic standing bands and their credit limits (spec §4.6). */
public enum AcademicStanding {
    NEW_STUDENT(21), PROBATION(15), NORMAL(21), HIGH(24), HONOR(27);

    private final int maxCredits;

    AcademicStanding(int maxCredits) {
        this.maxCredits = maxCredits;
    }

    public int maxCredits() {
        return maxCredits;
    }
}
