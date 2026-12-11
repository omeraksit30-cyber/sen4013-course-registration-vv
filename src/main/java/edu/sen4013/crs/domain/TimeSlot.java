package edu.sen4013.crs.domain;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Objects;

/** A weekly meeting time. Touching slots (end == other.start) do not overlap (spec §3.6). */
public record TimeSlot(DayOfWeek day, LocalTime start, LocalTime end) {
    public TimeSlot {
        Objects.requireNonNull(day, "day must not be null");
        Objects.requireNonNull(start, "start must not be null");
        Objects.requireNonNull(end, "end must not be null");
        if (!start.isBefore(end)) {
            throw new IllegalArgumentException("start must be strictly before end: " + start + " - " + end);
        }
    }

    public static TimeSlot of(DayOfWeek day, String start, String end) {
        return new TimeSlot(day, LocalTime.parse(start), LocalTime.parse(end));
    }

    /** sameDay && start < other.end && other.start < end. */
    public boolean overlaps(TimeSlot other) {
        return day == other.day && start.isBefore(other.end) && other.start.isBefore(end);
    }

    @Override
    public String toString() {
        return day.toString().substring(0, 3) + " " + start + "-" + end;
    }
}
