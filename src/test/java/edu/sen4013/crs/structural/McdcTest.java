package edu.sen4013.crs.structural;

import static edu.sen4013.crs.support.StudentBuilder.aStudent;
import static org.assertj.core.api.Assertions.assertThat;

import edu.sen4013.crs.domain.HoldType;
import edu.sen4013.crs.domain.TimeSlot;
import edu.sen4013.crs.service.HoldPolicy;
import edu.sen4013.crs.support.StudentBuilder;
import java.time.DayOfWeek;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Modified condition/decision coverage (spec §8.4) for the two compound decisions.
 *
 * <pre>
 * HoldPolicy:  F || R || (A && !P)          independence pairs: F (T1,T2) R (T1,T3) A (T1,T4) P (T4,T5)
 * TimeSlot:    sameDay && s1<e2 && s2<e1     independence pairs: sameDay (O1,O2) s1<e2 (O1,O3) s2<e1 (O1,O4)
 * </pre>
 */
class McdcTest {
    private final HoldPolicy policy = new HoldPolicy();

    private boolean blocked(boolean f, boolean r, boolean a, boolean p) {
        StudentBuilder b = aStudent();
        if (f) {
            b.withHold(HoldType.FINANCIAL);
        }
        if (r) {
            b.withHold(HoldType.REGISTRAR);
        }
        if (a) {
            b.withHold(HoldType.ADVISOR);
        }
        if (p) {
            b.advisorApproval();
        }
        return policy.isBlocked(b.build());
    }

    @Test
    @DisplayName("TC-STR-MCDC-01: hold T1 baseline F=0 R=0 A=0 P=0 -> not blocked")
    void holdBaseline() {
        assertThat(blocked(false, false, false, false)).isFalse();
    }

    @Test
    @DisplayName("TC-STR-MCDC-02: hold T2 F=1 R=0 A=0 P=0 -> blocked (F flips the outcome vs T1)")
    void holdFinancial() {
        assertThat(blocked(true, false, false, false)).isTrue();
    }

    @Test
    @DisplayName("TC-STR-MCDC-03: hold T3 F=0 R=1 A=0 P=0 -> blocked (R flips the outcome vs T1)")
    void holdRegistrar() {
        assertThat(blocked(false, true, false, false)).isTrue();
    }

    @Test
    @DisplayName("TC-STR-MCDC-04: hold T4 F=0 R=0 A=1 P=0 -> blocked (A flips the outcome vs T1)")
    void holdAdvisorWithoutApproval() {
        assertThat(blocked(false, false, true, false)).isTrue();
    }

    @Test
    @DisplayName("TC-STR-MCDC-05: hold T5 F=0 R=0 A=1 P=1 -> not blocked (P flips the outcome vs T4)")
    void holdAdvisorWithApproval() {
        assertThat(blocked(false, false, true, true)).isFalse();
    }

    private static final TimeSlot A = TimeSlot.of(DayOfWeek.MONDAY, "09:00", "10:00");

    @Test
    @DisplayName("TC-STR-MCDC-06: overlap O1 sameDay=T s1<e2=T s2<e1=T -> overlap")
    void overlapAllTrue() {
        assertThat(A.overlaps(TimeSlot.of(DayOfWeek.MONDAY, "09:30", "10:30"))).isTrue();
    }

    @Test
    @DisplayName("TC-STR-MCDC-07: overlap O2 sameDay=F s1<e2=T s2<e1=T -> no overlap (sameDay independent)")
    void overlapDifferentDay() {
        assertThat(A.overlaps(TimeSlot.of(DayOfWeek.TUESDAY, "09:30", "10:30"))).isFalse();
    }

    @Test
    @DisplayName("TC-STR-MCDC-08: overlap O3 sameDay=T s1<e2=F s2<e1=T -> no overlap (s1<e2 independent)")
    void overlapStartsAfterOtherEnds() {
        TimeSlot late = TimeSlot.of(DayOfWeek.MONDAY, "10:30", "11:00");
        TimeSlot early = TimeSlot.of(DayOfWeek.MONDAY, "09:30", "10:30");
        assertThat(late.overlaps(early)).isFalse();   // late.start(10:30) < early.end(10:30) is false
    }

    @Test
    @DisplayName("TC-STR-MCDC-09: overlap O4 sameDay=T s1<e2=T s2<e1=F -> no overlap (s2<e1 independent)")
    void overlapOtherStartsAfterEnd() {
        assertThat(A.overlaps(TimeSlot.of(DayOfWeek.MONDAY, "10:00", "11:00"))).isFalse(); // 10:00 < 10:00 false
    }
}
