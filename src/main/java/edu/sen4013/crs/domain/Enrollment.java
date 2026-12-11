package edu.sen4013.crs.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.OptionalInt;

/**
 * The life cycle of one (student, section) pair. The status changes over time; every change is kept
 * in a history list for the demo and for debugging.
 */
public final class Enrollment {
    private final String studentId;
    private final String sectionId;
    private EnrollmentStatus status;
    private int waitlistPosition;
    private final List<EnrollmentStatus> history = new ArrayList<>();

    public Enrollment(String studentId, String sectionId, EnrollmentStatus status, int waitlistPosition) {
        this.studentId = Objects.requireNonNull(studentId);
        this.sectionId = Objects.requireNonNull(sectionId);
        this.status = Objects.requireNonNull(status);
        this.waitlistPosition = waitlistPosition;
        history.add(status);
    }

    public String studentId() {
        return studentId;
    }

    public String sectionId() {
        return sectionId;
    }

    public EnrollmentStatus status() {
        return status;
    }

    /** 1-based waitlist position while WAITLISTED, empty otherwise. */
    public OptionalInt waitlistPosition() {
        return status == EnrollmentStatus.WAITLISTED ? OptionalInt.of(waitlistPosition) : OptionalInt.empty();
    }

    public List<EnrollmentStatus> history() {
        return List.copyOf(history);
    }

    public void transitionTo(EnrollmentStatus next, int newWaitlistPosition) {
        this.status = Objects.requireNonNull(next);
        this.waitlistPosition = newWaitlistPosition;
        history.add(next);
    }

    public void updateWaitlistPosition(int position) {
        this.waitlistPosition = position;
    }

    @Override
    public String toString() {
        return studentId + "@" + sectionId + ":" + status
                + (status == EnrollmentStatus.WAITLISTED ? "#" + waitlistPosition : "");
    }
}
