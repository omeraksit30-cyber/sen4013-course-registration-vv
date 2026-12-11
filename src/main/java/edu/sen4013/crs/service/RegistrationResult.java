package edu.sen4013.crs.service;

import java.util.Objects;
import java.util.Optional;

/**
 * Result of {@link RegistrationService#register} or {@link RegistrationService#drop}.
 *
 * @param reason            null unless the outcome is REJECTED
 * @param waitlistPosition  1-based position when WAITLISTED, 0 otherwise
 * @param promotedStudentId the student promoted from the waitlist (drop only)
 */
public record RegistrationResult(Outcome outcome, RejectionReason reason, int waitlistPosition,
                                 Optional<String> promotedStudentId, String message) {
    public RegistrationResult {
        Objects.requireNonNull(outcome, "outcome must not be null");
        if ((outcome == Outcome.REJECTED) != (reason != null)) {
            throw new IllegalArgumentException("reason must be set exactly when the outcome is REJECTED");
        }
        if ((outcome == Outcome.WAITLISTED) != (waitlistPosition > 0)) {
            throw new IllegalArgumentException("waitlistPosition must be > 0 exactly when WAITLISTED");
        }
        promotedStudentId = promotedStudentId == null ? Optional.empty() : promotedStudentId;
        message = message == null ? "" : message;
    }

    public static RegistrationResult enrolled(String message) {
        return new RegistrationResult(Outcome.ENROLLED, null, 0, Optional.empty(), message);
    }

    public static RegistrationResult waitlisted(int position, String message) {
        return new RegistrationResult(Outcome.WAITLISTED, null, position, Optional.empty(), message);
    }

    public static RegistrationResult dropped(Optional<String> promotedStudentId, String message) {
        return new RegistrationResult(Outcome.DROPPED, null, 0, promotedStudentId, message);
    }

    public static RegistrationResult rejected(RejectionReason reason, String message) {
        return new RegistrationResult(Outcome.REJECTED, Objects.requireNonNull(reason), 0, Optional.empty(), message);
    }

    public boolean isRejected() {
        return outcome == Outcome.REJECTED;
    }
}
