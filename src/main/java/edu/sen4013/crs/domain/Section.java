package edu.sen4013.crs.domain;

import java.util.List;

/** A section (class meeting group) of a course (spec §3.5). */
public record Section(String id, String courseCode, int capacity, int waitlistCapacity,
                      List<TimeSlot> timeSlots, String instructor) {
    public Section {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("section id must not be blank");
        }
        if (courseCode == null || courseCode.isBlank()) {
            throw new IllegalArgumentException("courseCode must not be blank");
        }
        if (capacity < 1) {
            throw new IllegalArgumentException("capacity must be >= 1 but was " + capacity);
        }
        if (waitlistCapacity < 0) {
            throw new IllegalArgumentException("waitlistCapacity must be >= 0 but was " + waitlistCapacity);
        }
        if (timeSlots == null || timeSlots.isEmpty()) {
            throw new IllegalArgumentException("a section needs at least one time slot");
        }
        timeSlots = List.copyOf(timeSlots);
        instructor = instructor == null ? "TBA" : instructor;
    }

    /** True if any slot of this section overlaps any slot of the other section. */
    public boolean overlaps(Section other) {
        for (TimeSlot mine : timeSlots) {
            for (TimeSlot theirs : other.timeSlots) {
                if (mine.overlaps(theirs)) {
                    return true;
                }
            }
        }
        return false;
    }
}
