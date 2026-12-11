package edu.sen4013.crs.domain;

/** Status of one (student, section) pair (spec §3.9). */
public enum EnrollmentStatus {
    ENROLLED, WAITLISTED, DROPPED, REMOVED_FROM_WAITLIST;

    public boolean isActive() {
        return this == ENROLLED || this == WAITLISTED;
    }
}
