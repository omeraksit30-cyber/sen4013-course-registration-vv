package edu.sen4013.crs.domain;

import java.time.LocalDateTime;
import java.util.Objects;

/** Registration and drop windows. All bounds are inclusive (spec §3.8). */
public record RegistrationPeriod(LocalDateTime openAt, LocalDateTime closeAt, LocalDateTime dropDeadline) {
    public RegistrationPeriod {
        Objects.requireNonNull(openAt, "openAt must not be null");
        Objects.requireNonNull(closeAt, "closeAt must not be null");
        Objects.requireNonNull(dropDeadline, "dropDeadline must not be null");
        if (!openAt.isBefore(closeAt)) {
            throw new IllegalArgumentException("openAt must be before closeAt");
        }
        if (dropDeadline.isBefore(closeAt)) {
            throw new IllegalArgumentException("dropDeadline must not be before closeAt");
        }
    }

    /** openAt <= now <= closeAt. */
    public boolean isRegistrationOpen(LocalDateTime now) {
        return !now.isBefore(openAt) && !now.isAfter(closeAt);
    }

    /** openAt <= now <= dropDeadline. */
    public boolean isDropOpen(LocalDateTime now) {
        return !now.isBefore(openAt) && !now.isAfter(dropDeadline);
    }
}
