package edu.sen4013.crs.support;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

/** A clock whose time can be moved by a test (setup inside the window, then act at a boundary). */
public final class MutableClock extends Clock {
    private Instant instant;
    private final ZoneId zone;

    public MutableClock(LocalDateTime time) {
        this.zone = FixedClocks.ZONE;
        set(time);
    }

    public void set(LocalDateTime time) {
        this.instant = time.atZone(zone).toInstant();
    }

    @Override
    public ZoneId getZone() {
        return zone;
    }

    @Override
    public Clock withZone(ZoneId newZone) {
        throw new UnsupportedOperationException("tests use Europe/Istanbul only");
    }

    @Override
    public Instant instant() {
        return instant;
    }
}
