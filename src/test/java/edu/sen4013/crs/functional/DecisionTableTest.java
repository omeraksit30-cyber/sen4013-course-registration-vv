package edu.sen4013.crs.functional;

import static edu.sen4013.crs.domain.LetterGrade.CC;
import static edu.sen4013.crs.support.StudentBuilder.aStudent;
import static org.assertj.core.api.Assertions.assertThat;

import edu.sen4013.crs.domain.HoldType;
import edu.sen4013.crs.domain.TimeSlot;
import edu.sen4013.crs.service.HoldPolicy;
import edu.sen4013.crs.service.Outcome;
import edu.sen4013.crs.service.RegistrationResult;
import edu.sen4013.crs.service.RejectionReason;
import edu.sen4013.crs.service.TuitionCalculator;
import edu.sen4013.crs.support.FixedClocks;
import edu.sen4013.crs.support.StudentBuilder;
import edu.sen4013.crs.support.TestWorld;
import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

/** Decision tables (spec §8.3): DT-1 hold policy, DT-2 register precedence, DT-3 tuition. */
class DecisionTableTest {

    // ================================================================= DT-1 hold policy (BR-05)
    // Conditions: F = active FINANCIAL, R = active REGISTRAR, A = active ADVISOR, P = advisor approval.
    // Collapsed rules: R1 F=T -> blocked | R2 F=F,R=T -> blocked | R3 F=F,R=F,A=T,P=F -> blocked
    //                  R4 F=F,R=F,A=T,P=T -> allowed | R5 F=F,R=F,A=F -> allowed (P don't care)

    @ParameterizedTest(name = "{displayName} [{index}] F={0} R={1} A={2} P={3} -> blocked={4} ({5})")
    @CsvSource({
            "true,  true,  true,  true,  true,  R1",
            "true,  true,  true,  false, true,  R1",
            "true,  true,  false, true,  true,  R1",
            "true,  true,  false, false, true,  R1",
            "true,  false, true,  true,  true,  R1",
            "true,  false, true,  false, true,  R1",
            "true,  false, false, true,  true,  R1",
            "true,  false, false, false, true,  R1",
            "false, true,  true,  true,  true,  R2",
            "false, true,  true,  false, true,  R2",
            "false, true,  false, true,  true,  R2",
            "false, true,  false, false, true,  R2",
            "false, false, true,  false, true,  R3",
            "false, false, true,  true,  false, R4",
            "false, false, false, true,  false, R5",
            "false, false, false, false, false, R5"})
    @DisplayName("TC-FUN-DT-01: hold policy decision table, all 16 condition combinations (unit)")
    void holdPolicyTable(boolean f, boolean r, boolean a, boolean p, boolean blocked, String rule) {
        assertThat(new HoldPolicy().isBlocked(studentWithHolds(f, r, a, p).build())).isEqualTo(blocked);
    }

    @ParameterizedTest(name = "{displayName} [{index}] F={0} R={1} A={2} P={3} -> {4}")
    @CsvSource({
            "true,  false, false, false, HOLD_ACTIVE",
            "false, true,  false, false, HOLD_ACTIVE",
            "false, false, true,  false, HOLD_ACTIVE",
            "false, false, true,  true,  ENROLLED",
            "false, false, false, false, ENROLLED"})
    @DisplayName("TC-FUN-DT-02: each collapsed hold rule R1..R5 through register()")
    void holdPolicyEndToEnd(boolean f, boolean r, boolean a, boolean p, String expected) {
        TestWorld w = TestWorld.world().courseWithSection("TGT", 3, 5, 0)
                .student(studentWithHolds(f, r, a, p).id("S1").build());
        RegistrationResult result = w.service().register("S1", "TGT-01");
        assertThat(result.isRejected() ? result.reason().name() : result.outcome().name()).isEqualTo(expected);
    }

    @Test
    @DisplayName("TC-FUN-DT-03: holds never block a drop")
    void holdsDoNotBlockDrop() {
        TestWorld w = TestWorld.world().courseWithSection("TGT", 3, 5, 0).student(aStudent().id("S1").build());
        assertThat(w.service().register("S1", "TGT-01").outcome()).isEqualTo(Outcome.ENROLLED);
        w.student(aStudent().id("S1").withHold(HoldType.FINANCIAL).withHold(HoldType.REGISTRAR)
                .withHold(HoldType.ADVISOR).build());
        assertThat(w.service().drop("S1", "TGT-01").outcome()).isEqualTo(Outcome.DROPPED);
    }

    private static StudentBuilder studentWithHolds(boolean f, boolean r, boolean a, boolean p) {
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
        return b;
    }

    // ================================================================= DT-2 register precedence (spec §4.2)

    /** Rule faults in the specified evaluation order. */
    enum Fault {
        CLOSED(RejectionReason.REGISTRATION_CLOSED),
        INACTIVE(RejectionReason.STUDENT_INACTIVE),
        HOLD(RejectionReason.HOLD_ACTIVE),
        ALREADY_REGISTERED(RejectionReason.ALREADY_REGISTERED),
        ALREADY_PASSED(RejectionReason.ALREADY_PASSED),
        CLASS_STANDING(RejectionReason.CLASS_STANDING_NOT_MET),
        PREREQUISITE(RejectionReason.PREREQUISITE_NOT_MET),
        TIME_CONFLICT(RejectionReason.TIME_CONFLICT),
        CREDIT_LIMIT(RejectionReason.CREDIT_LIMIT_EXCEEDED),
        SECTION_FULL(RejectionReason.SECTION_FULL);

        final RejectionReason reason;

        Fault(RejectionReason reason) {
            this.reason = reason;
        }
    }

    static Stream<Arguments> namedPrecedenceRows() {
        return Stream.of(
                Arguments.of(EnumSet.of(Fault.CLOSED, Fault.HOLD), RejectionReason.REGISTRATION_CLOSED),
                Arguments.of(EnumSet.of(Fault.HOLD, Fault.PREREQUISITE), RejectionReason.HOLD_ACTIVE),
                Arguments.of(EnumSet.of(Fault.TIME_CONFLICT, Fault.CREDIT_LIMIT), RejectionReason.TIME_CONFLICT),
                Arguments.of(EnumSet.of(Fault.CREDIT_LIMIT, Fault.SECTION_FULL), RejectionReason.CREDIT_LIMIT_EXCEEDED),
                Arguments.of(EnumSet.of(Fault.INACTIVE, Fault.HOLD, Fault.PREREQUISITE), RejectionReason.STUDENT_INACTIVE),
                Arguments.of(EnumSet.of(Fault.ALREADY_PASSED, Fault.CLASS_STANDING), RejectionReason.ALREADY_PASSED),
                Arguments.of(EnumSet.of(Fault.CLASS_STANDING, Fault.PREREQUISITE), RejectionReason.CLASS_STANDING_NOT_MET),
                Arguments.of(EnumSet.allOf(Fault.class), RejectionReason.REGISTRATION_CLOSED),
                Arguments.of(EnumSet.complementOf(EnumSet.of(Fault.CLOSED)), RejectionReason.STUDENT_INACTIVE));
    }

    @ParameterizedTest(name = "{displayName} [{index}] {0} -> {1}")
    @MethodSource("namedPrecedenceRows")
    @DisplayName("TC-FUN-DT-04: named multi-fault precedence rows")
    void namedPrecedence(Set<Fault> faults, RejectionReason expected) {
        assertThat(registerWith(faults).reason()).isEqualTo(expected);
    }

    static Stream<Arguments> allFaultPairs() {
        List<Arguments> rows = new ArrayList<>();
        Fault[] all = Fault.values();
        for (int i = 0; i < all.length; i++) {
            for (int j = i + 1; j < all.length; j++) {
                rows.add(Arguments.of(all[i], all[j]));       // expected = all[i], the earlier rule in spec §4.2
            }
        }
        return rows.stream();
    }

    @ParameterizedTest(name = "{displayName} [{index}] {0} + {1} -> {0}")
    @MethodSource("allFaultPairs")
    @DisplayName("TC-FUN-DT-05: every pair of failing rules returns the earlier rule (45 pairs)")
    void pairPrecedence(Fault earlier, Fault later) {
        assertThat(registerWith(EnumSet.of(earlier, later)).reason()).isEqualTo(earlier.reason);
    }

    @ParameterizedTest(name = "{displayName} [{index}] {0}")
    @MethodSource("singleFaults")
    @DisplayName("TC-FUN-DT-06: each fault alone gives its own reason (fixture sanity check)")
    void singleFault(Fault fault) {
        assertThat(registerWith(EnumSet.of(fault)).reason()).isEqualTo(fault.reason);
    }

    static Stream<Fault> singleFaults() {
        return Stream.of(Fault.values());
    }

    @Test
    @DisplayName("TC-FUN-DT-07: no fault -> ENROLLED (fixture sanity check)")
    void noFault() {
        assertThat(registerWith(EnumSet.noneOf(Fault.class)).outcome()).isEqualTo(Outcome.ENROLLED);
    }

    @Test
    @DisplayName("TC-FUN-DT-08: unknown student wins over unknown section; unknown section wins over closed period")
    void identityPrecedence() {
        TestWorld w = TestWorld.world().courseWithSection("TGT", 3, 5, 0).student(aStudent().id("S1").build())
                .at(FixedClocks.CLOSE_AT.plusDays(1));
        assertThat(w.service().register("NOPE", "NOPE-01").reason()).isEqualTo(RejectionReason.UNKNOWN_STUDENT);
        assertThat(w.service().register("S1", "NOPE-01").reason()).isEqualTo(RejectionReason.UNKNOWN_SECTION);
    }

    @Test
    @DisplayName("TC-FUN-DT-09: drop precedence - closed drop period wins over NOT_REGISTERED")
    void dropPrecedence() {
        TestWorld w = TestWorld.world().courseWithSection("TGT", 3, 5, 0).student(aStudent().id("S1").build())
                .at(FixedClocks.DROP_DEADLINE.plusMinutes(1));
        assertThat(w.service().drop("S1", "TGT-01").reason()).isEqualTo(RejectionReason.DROP_PERIOD_CLOSED);
    }

    /**
     * Builds a fixture in which exactly the given rule faults are present, then registers S1 for TGT-01.
     * Set-up registrations are done with a "clean" version of S1 inside the window; the final S1 (with holds,
     * inactive flag, transcript, year) is saved just before the call under test.
     */
    static RegistrationResult registerWith(Set<Fault> faults) {
        TimeSlot targetSlot = TimeSlot.of(DayOfWeek.MONDAY, "09:00", "10:50");
        TestWorld w = TestWorld.world()
                .course("PRE", 3)
                .course("TGT", 3, 3, "PRE")
                .section("TGT-01", "TGT", faults.contains(Fault.SECTION_FULL) ? 1 : 5, 0, targetSlot)
                .section("TGT-02", "TGT", 5, 0, TimeSlot.of(DayOfWeek.FRIDAY, "15:00", "16:00"))
                .course("CONF", 3)
                .section("CONF-01", "CONF", 5, 0, targetSlot)
                .student(aStudent().id("OTHER").withPassed("PRE", CC).build())
                .student(aStudent().id("S1").year(4).withPassed("PRE", CC).build());   // clean set-up version

        if (faults.contains(Fault.SECTION_FULL)) {
            assertThat(w.service().register("OTHER", "TGT-01").outcome()).isEqualTo(Outcome.ENROLLED);
        }
        int enrolledCredits = 0;
        if (faults.contains(Fault.ALREADY_REGISTERED)) {
            assertThat(w.service().register("S1", "TGT-02").outcome()).isEqualTo(Outcome.ENROLLED);
            enrolledCredits += 3;
        }
        if (faults.contains(Fault.TIME_CONFLICT)) {
            assertThat(w.service().register("S1", "CONF-01").outcome()).isEqualTo(Outcome.ENROLLED);
            enrolledCredits += 3;
        }
        if (faults.contains(Fault.CREDIT_LIMIT)) {
            w.enrollLoad("S1", 21 - 2 - enrolledCredits);   // 19 enrolled; +3 = 22 > 21
        }

        StudentBuilder finalS1 = aStudent().id("S1").year(faults.contains(Fault.CLASS_STANDING) ? 2 : 4);
        if (!faults.contains(Fault.PREREQUISITE)) {
            finalS1.withPassed("PRE", CC);
        }
        if (faults.contains(Fault.ALREADY_PASSED)) {
            finalS1.withPassed("TGT", CC);
        }
        if (faults.contains(Fault.INACTIVE)) {
            finalS1.inactive();
        }
        if (faults.contains(Fault.HOLD)) {
            finalS1.withHold(HoldType.FINANCIAL);
        }
        w.student(finalS1.build());
        assertThat(w.service().creditLimitOf("S1")).as("fixture keeps the limit at 21").isEqualTo(21);
        if (faults.contains(Fault.CLOSED)) {
            w.at(FixedClocks.CLOSE_AT.plusMinutes(1));
        }
        return w.service().register("S1", "TGT-01");
    }

    // ================================================================= DT-3 tuition (BR-20)
    // credits {0, part-time, full-time} x scholarship {0, partial, 100}

    @ParameterizedTest(name = "{displayName} [{index}] {0} cr, {1}% -> {2}")
    @CsvSource({
            "0,  0,   0.00",
            "0,  40,  0.00",
            "0,  100, 0.00",
            "6,  0,   15500.00",
            "6,  40,  9500.00",
            "6,  100, 500.00",
            "15, 0,   28500.00",
            "15, 40,  17300.00",
            "15, 100, 500.00"})
    @DisplayName("TC-FUN-DT-10: tuition decision table credits x scholarship")
    void tuitionTable(int credits, int scholarship, String expected) {
        assertThat(new TuitionCalculator().calculate(credits, scholarship)).isEqualByComparingTo(expected);
    }

    @Test
    @DisplayName("TC-FUN-DT-11: tuitionOf uses ENROLLED credits only (waitlisted credits are not billed)")
    void tuitionUsesEnrolledCreditsOnly() {
        TestWorld w = TestWorld.world().courseWithSection("A", 6, 5, 0).courseWithSection("B", 4, 1, 1)
                .student(aStudent().id("X").build())
                .student(aStudent().id("S1").scholarship(40).build());
        w.service().register("X", "B-01");
        assertThat(w.service().register("S1", "A-01").outcome()).isEqualTo(Outcome.ENROLLED);
        assertThat(w.service().register("S1", "B-01").outcome()).isEqualTo(Outcome.WAITLISTED);
        assertThat(w.service().tuitionOf("S1")).isEqualByComparingTo("9500.00");
    }
}
