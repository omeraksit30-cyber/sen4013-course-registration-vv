package edu.sen4013.crs.property;

import edu.sen4013.crs.domain.TimeSlot;
import java.time.DayOfWeek;
import java.time.LocalTime;
import net.jqwik.api.Arbitraries;
import net.jqwik.api.Arbitrary;
import net.jqwik.api.Combinators;
import net.jqwik.api.ForAll;
import net.jqwik.api.Label;
import net.jqwik.api.Property;
import net.jqwik.api.Provide;

/** Algebraic properties of {@link TimeSlot#overlaps} (spec §8.7). */
class TimeSlotProperties {

    @Property(tries = 1000)
    @Label("TC-PBT-03: overlap is symmetric - a.overlaps(b) == b.overlaps(a)")
    boolean overlapIsSymmetric(@ForAll("slots") TimeSlot a, @ForAll("slots") TimeSlot b) {
        return a.overlaps(b) == b.overlaps(a);
    }

    @Property(tries = 300)
    @Label("TC-PBT-04: every slot overlaps itself; a slot never overlaps a slot on another day")
    boolean reflexiveAndDaySeparated(@ForAll("slots") TimeSlot a) {
        TimeSlot otherDay = new TimeSlot(a.day().plus(1), a.start(), a.end());
        return a.overlaps(a) && !a.overlaps(otherDay);
    }

    @Provide
    Arbitrary<TimeSlot> slots() {
        return Combinators.combine(
                        Arbitraries.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY),
                        Arbitraries.integers().between(8 * 60, 20 * 60),
                        Arbitraries.integers().between(1, 180))
                .as((day, start, length) -> new TimeSlot(day, LocalTime.of(0, 0).plusMinutes(start),
                        LocalTime.of(0, 0).plusMinutes(Math.min(start + length, 23 * 60 + 59))));
    }
}
