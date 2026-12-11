package edu.sen4013.crs.model;

import static edu.sen4013.crs.support.StudentBuilder.aStudent;
import static org.assertj.core.api.Assertions.assertThat;

import edu.sen4013.crs.domain.EnrollmentStatus;
import edu.sen4013.crs.domain.LetterGrade;
import edu.sen4013.crs.domain.TimeSlot;
import edu.sen4013.crs.service.Outcome;
import edu.sen4013.crs.service.RegistrationResult;
import edu.sen4013.crs.service.RegistrationService;
import edu.sen4013.crs.service.RejectionReason;
import edu.sen4013.crs.support.TestWorld;
import java.time.DayOfWeek;
import java.util.EnumSet;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * State machine of one (student S, section TGT-01) pair (spec §8.5): all-transitions T1..T13, all-states and
 * transition pairs. TGT-01 has capacity 1 and waitlist capacity 1; O1/O2 are other students.
 * State NONE = no entry for the pair ({@code statusOf} is empty).
 */
class StateMachineTransitionTest {
    private static final TimeSlot SLOT = TimeSlot.of(DayOfWeek.MONDAY, "09:00", "10:50");
    private TestWorld w;
    private RegistrationService svc;

    @BeforeEach
    void setUp() {
        w = TestWorld.world()
                .course("TGT", 3).section("TGT-01", "TGT", 1, 1, SLOT)
                .course("CONF", 3).section("CONF-01", "CONF", 5, 0, SLOT)          // overlaps TGT-01
                .student(aStudent().id("S").withTranscript(java.util.List.of()).build())
                .student(aStudent().id("O1").build())
                .student(aStudent().id("O2").build());
        svc = w.service();
    }

    private Optional<EnrollmentStatus> state() {
        return svc.statusOf("S", "TGT-01");
    }

    private void ok(RegistrationResult r) {
        assertThat(r.isRejected()).as("set-up step %s", r).isFalse();
    }

    @Test
    @DisplayName("TC-MBT-01: T1 NONE -register [seat free]-> ENROLLED")
    void t1() {
        assertThat(svc.register("S", "TGT-01").outcome()).isEqualTo(Outcome.ENROLLED);
        assertThat(state()).contains(EnrollmentStatus.ENROLLED);
    }

    @Test
    @DisplayName("TC-MBT-02: T2 NONE -register [full, waitlist space]-> WAITLISTED(1)")
    void t2() {
        ok(svc.register("O1", "TGT-01"));
        RegistrationResult r = svc.register("S", "TGT-01");
        assertThat(r.outcome()).isEqualTo(Outcome.WAITLISTED);
        assertThat(r.waitlistPosition()).isEqualTo(1);
        assertThat(state()).contains(EnrollmentStatus.WAITLISTED);
    }

    @Test
    @DisplayName("TC-MBT-03: T3 NONE -register [full, waitlist full]-> NONE / SECTION_FULL")
    void t3() {
        ok(svc.register("O1", "TGT-01"));
        ok(svc.register("O2", "TGT-01"));
        assertThat(svc.register("S", "TGT-01").reason()).isEqualTo(RejectionReason.SECTION_FULL);
        assertThat(state()).isEmpty();
    }

    @Test
    @DisplayName("TC-MBT-04: T4 ENROLLED -drop-> DROPPED (and the waitlist head is promoted)")
    void t4() {
        ok(svc.register("S", "TGT-01"));
        ok(svc.register("O1", "TGT-01"));
        RegistrationResult r = svc.drop("S", "TGT-01");
        assertThat(r.outcome()).isEqualTo(Outcome.DROPPED);
        assertThat(r.promotedStudentId()).contains("O1");
        assertThat(state()).contains(EnrollmentStatus.DROPPED);
    }

    @Test
    @DisplayName("TC-MBT-05: T5 WAITLISTED -drop-> DROPPED (no promotion)")
    void t5() {
        ok(svc.register("O1", "TGT-01"));
        ok(svc.register("S", "TGT-01"));
        RegistrationResult r = svc.drop("S", "TGT-01");
        assertThat(r.outcome()).isEqualTo(Outcome.DROPPED);
        assertThat(r.promotedStudentId()).isEmpty();
        assertThat(state()).contains(EnrollmentStatus.DROPPED);
        assertThat(svc.waitlist("TGT-01")).isEmpty();
    }

    @Test
    @DisplayName("TC-MBT-06: T6 WAITLISTED -seat freed [eligible]-> ENROLLED (promoted)")
    void t6() {
        ok(svc.register("O1", "TGT-01"));
        ok(svc.register("S", "TGT-01"));
        assertThat(svc.drop("O1", "TGT-01").promotedStudentId()).contains("S");
        assertThat(state()).contains(EnrollmentStatus.ENROLLED);
    }

    @Test
    @DisplayName("TC-MBT-07: T7 WAITLISTED -seat freed [time conflict]-> REMOVED_FROM_WAITLIST")
    void t7Conflict() {
        ok(svc.register("O1", "TGT-01"));
        ok(svc.register("S", "TGT-01"));
        ok(svc.register("S", "CONF-01"));         // allowed: waitlisted sections are ignored by BR-10
        RegistrationResult r = svc.drop("O1", "TGT-01");
        assertThat(r.promotedStudentId()).isEmpty();
        assertThat(state()).contains(EnrollmentStatus.REMOVED_FROM_WAITLIST);
        assertThat(svc.enrolledStudents("TGT-01")).isEmpty();
    }

    @Test
    @DisplayName("TC-MBT-08: T7 WAITLISTED -seat freed [over credit limit]-> REMOVED_FROM_WAITLIST")
    void t7OverLimit() {
        ok(svc.register("O1", "TGT-01"));
        ok(svc.register("S", "TGT-01"));
        w.enrollLoad("S", 19);                      // new student limit 21: 19 + 3 = 22 > 21
        RegistrationResult r = svc.drop("O1", "TGT-01");
        assertThat(r.promotedStudentId()).isEmpty();
        assertThat(state()).contains(EnrollmentStatus.REMOVED_FROM_WAITLIST);
    }

    @Test
    @DisplayName("TC-MBT-09: T8 DROPPED -register [seat free]-> ENROLLED")
    void t8() {
        ok(svc.register("S", "TGT-01"));
        ok(svc.drop("S", "TGT-01"));
        assertThat(svc.register("S", "TGT-01").outcome()).isEqualTo(Outcome.ENROLLED);
        assertThat(state()).contains(EnrollmentStatus.ENROLLED);
    }

    @Test
    @DisplayName("TC-MBT-10: T9 ENROLLED -register-> ENROLLED / ALREADY_REGISTERED")
    void t9() {
        ok(svc.register("S", "TGT-01"));
        assertThat(svc.register("S", "TGT-01").reason()).isEqualTo(RejectionReason.ALREADY_REGISTERED);
        assertThat(state()).contains(EnrollmentStatus.ENROLLED);
    }

    @Test
    @DisplayName("TC-MBT-11: T10 WAITLISTED -register-> WAITLISTED / ALREADY_REGISTERED")
    void t10() {
        ok(svc.register("O1", "TGT-01"));
        ok(svc.register("S", "TGT-01"));
        assertThat(svc.register("S", "TGT-01").reason()).isEqualTo(RejectionReason.ALREADY_REGISTERED);
        assertThat(state()).contains(EnrollmentStatus.WAITLISTED);
        assertThat(svc.waitlistPosition("S", "TGT-01")).hasValue(1);
    }

    @Test
    @DisplayName("TC-MBT-12: T11 NONE -drop-> NONE / NOT_REGISTERED")
    void t11() {
        assertThat(svc.drop("S", "TGT-01").reason()).isEqualTo(RejectionReason.NOT_REGISTERED);
        assertThat(state()).isEmpty();
    }

    @Test
    @DisplayName("TC-MBT-13: T12 DROPPED -drop-> DROPPED / NOT_REGISTERED")
    void t12() {
        ok(svc.register("S", "TGT-01"));
        ok(svc.drop("S", "TGT-01"));
        assertThat(svc.drop("S", "TGT-01").reason()).isEqualTo(RejectionReason.NOT_REGISTERED);
        assertThat(state()).contains(EnrollmentStatus.DROPPED);
    }

    @Test
    @DisplayName("TC-MBT-14: T13 REMOVED_FROM_WAITLIST -register [seat free]-> ENROLLED")
    void t13() {
        ok(svc.register("O1", "TGT-01"));
        ok(svc.register("S", "TGT-01"));
        ok(svc.register("S", "CONF-01"));
        ok(svc.drop("O1", "TGT-01"));                       // S removed (conflict)
        ok(svc.drop("S", "CONF-01"));                       // conflict gone
        assertThat(svc.register("S", "TGT-01").outcome()).isEqualTo(Outcome.ENROLLED);
        assertThat(state()).contains(EnrollmentStatus.ENROLLED);
    }

    @Test
    @DisplayName("TC-MBT-15: all-states - one path visits NONE, WAITLISTED, REMOVED_FROM_WAITLIST, ENROLLED, DROPPED")
    void allStates() {
        Set<String> visited = new java.util.HashSet<>();
        visited.add(state().map(Enum::name).orElse("NONE"));
        ok(svc.register("O1", "TGT-01"));
        ok(svc.register("S", "TGT-01"));                         // T2
        visited.add(state().orElseThrow().name());
        ok(svc.register("S", "CONF-01"));
        ok(svc.drop("O1", "TGT-01"));                            // T7
        visited.add(state().orElseThrow().name());
        ok(svc.drop("S", "CONF-01"));
        ok(svc.register("S", "TGT-01"));                         // T13
        visited.add(state().orElseThrow().name());
        ok(svc.drop("S", "TGT-01"));                             // T4
        visited.add(state().orElseThrow().name());
        Set<String> all = new java.util.HashSet<>(Set.of("NONE"));
        EnumSet.allOf(EnrollmentStatus.class).forEach(s -> all.add(s.name()));
        assertThat(visited).isEqualTo(all);
    }

    @Test
    @DisplayName("TC-MBT-16: transition pair T2 -> T6 (waitlisted, then promoted)")
    void pairT2T6() {
        ok(svc.register("O1", "TGT-01"));
        assertThat(svc.register("S", "TGT-01").outcome()).isEqualTo(Outcome.WAITLISTED);
        assertThat(svc.drop("O1", "TGT-01").promotedStudentId()).contains("S");
        assertThat(svc.historyOf("S", "TGT-01")).containsExactly(EnrollmentStatus.WAITLISTED, EnrollmentStatus.ENROLLED);
    }

    @Test
    @DisplayName("TC-MBT-17: transition pair T2 -> T7 (waitlisted, then skipped)")
    void pairT2T7() {
        ok(svc.register("O1", "TGT-01"));
        assertThat(svc.register("S", "TGT-01").outcome()).isEqualTo(Outcome.WAITLISTED);
        ok(svc.register("S", "CONF-01"));
        ok(svc.drop("O1", "TGT-01"));
        assertThat(svc.historyOf("S", "TGT-01"))
                .containsExactly(EnrollmentStatus.WAITLISTED, EnrollmentStatus.REMOVED_FROM_WAITLIST);
    }

    @Test
    @DisplayName("TC-MBT-18: transition pair T4 -> T8 (drop, then register again)")
    void pairT4T8() {
        ok(svc.register("S", "TGT-01"));
        assertThat(svc.drop("S", "TGT-01").outcome()).isEqualTo(Outcome.DROPPED);
        assertThat(svc.register("S", "TGT-01").outcome()).isEqualTo(Outcome.ENROLLED);
        assertThat(svc.historyOf("S", "TGT-01"))
                .containsExactly(EnrollmentStatus.ENROLLED, EnrollmentStatus.DROPPED, EnrollmentStatus.ENROLLED);
    }

    @Test
    @DisplayName("TC-MBT-19: transition pair T6 -> T4 (promoted, then drop promotes the next one)")
    void pairT6T4() {
        ok(svc.register("O1", "TGT-01"));
        ok(svc.register("S", "TGT-01"));
        ok(svc.drop("O1", "TGT-01"));                                    // T6 for S
        ok(svc.register("O2", "TGT-01"));                                // O2 waitlisted
        assertThat(svc.drop("S", "TGT-01").promotedStudentId()).contains("O2");   // T4 for S
        assertThat(state()).contains(EnrollmentStatus.DROPPED);
    }

    @Test
    @DisplayName("TC-MBT-20: sneak path - drop in REMOVED_FROM_WAITLIST gives NOT_REGISTERED")
    void sneakPathDropRemoved() {
        ok(svc.register("O1", "TGT-01"));
        ok(svc.register("S", "TGT-01"));
        ok(svc.register("S", "CONF-01"));
        ok(svc.drop("O1", "TGT-01"));
        assertThat(svc.drop("S", "TGT-01").reason()).isEqualTo(RejectionReason.NOT_REGISTERED);
        assertThat(state()).contains(EnrollmentStatus.REMOVED_FROM_WAITLIST);
    }

    @Test
    @DisplayName("TC-MBT-21: promotion skips an ineligible head and promotes the next eligible candidate (FIFO)")
    void promotionSkipsIneligibleHead() {
        TestWorld w2 = TestWorld.world()
                .course("TGT", 3).section("TGT-01", "TGT", 1, 2, SLOT)
                .course("CONF", 3).section("CONF-01", "CONF", 5, 0, SLOT)
                .student(aStudent().id("O1").build())
                .student(aStudent().id("A").build())
                .student(aStudent().id("B").withPassed("XX", LetterGrade.AA).build());
        w2.course("XX", 3);
        RegistrationService s2 = w2.service();
        ok(s2.register("O1", "TGT-01"));
        ok(s2.register("A", "TGT-01"));
        ok(s2.register("B", "TGT-01"));
        ok(s2.register("A", "CONF-01"));
        assertThat(s2.drop("O1", "TGT-01").promotedStudentId()).contains("B");
        assertThat(s2.statusOf("A", "TGT-01")).contains(EnrollmentStatus.REMOVED_FROM_WAITLIST);
        assertThat(s2.enrolledStudents("TGT-01")).containsExactly("B");
        assertThat(s2.waitlist("TGT-01")).isEmpty();
    }
}
