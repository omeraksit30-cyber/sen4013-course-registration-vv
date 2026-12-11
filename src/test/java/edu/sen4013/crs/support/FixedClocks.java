package edu.sen4013.crs.support;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;

/** Fixed clocks in Europe/Istanbul and the standard test registration period. */
public final class FixedClocks {
    public static final ZoneId ZONE = ZoneId.of("Europe/Istanbul");
    public static final LocalDateTime OPEN_AT = LocalDateTime.of(2026, 12, 7, 9, 0);
    public static final LocalDateTime CLOSE_AT = LocalDateTime.of(2026, 12, 18, 17, 0);
    public static final LocalDateTime DROP_DEADLINE = LocalDateTime.of(2026, 12, 25, 17, 0);
    /** A moment well inside the registration window. */
    public static final LocalDateTime MID = LocalDateTime.of(2026, 12, 11, 10, 0);

    private FixedClocks() { }

    public static Clock at(LocalDateTime time) {
        return Clock.fixed(time.atZone(ZONE).toInstant(), ZONE);
    }
}
