package edu.sen4013.crs.domain;

import java.util.Objects;

/** An administrative hold; inactive holds are ignored by the hold policy. */
public record Hold(HoldType type, boolean active) {
    public Hold {
        Objects.requireNonNull(type, "hold type must not be null");
    }

    public static Hold active(HoldType type) {
        return new Hold(type, true);
    }

    public static Hold inactive(HoldType type) {
        return new Hold(type, false);
    }
}
