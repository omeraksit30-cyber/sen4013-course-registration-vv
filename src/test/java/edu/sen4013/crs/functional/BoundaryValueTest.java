package edu.sen4013.crs.functional;

import static edu.sen4013.crs.domain.LetterGrade.AA;
import static edu.sen4013.crs.domain.LetterGrade.BA;
import static edu.sen4013.crs.domain.LetterGrade.BB;
import static edu.sen4013.crs.domain.LetterGrade.CB;
import static edu.sen4013.crs.domain.LetterGrade.CC;
import static edu.sen4013.crs.domain.LetterGrade.DC;
import static edu.sen4013.crs.domain.LetterGrade.DD;
import static edu.sen4013.crs.support.StudentBuilder.aStudent;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import edu.sen4013.crs.domain.AcademicStanding;
import edu.sen4013.crs.domain.CompletedCourse;
import edu.sen4013.crs.domain.LetterGrade;
import edu.sen4013.crs.domain.TimeSlot;
import edu.sen4013.crs.service.CreditLimitPolicy;
import edu.sen4013.crs.service.Outcome;
import edu.sen4013.crs.service.RegistrationResult;
import edu.sen4013.crs.service.RejectionReason;
import edu.sen4013.crs.service.TuitionCalculator;
import edu.sen4013.crs.support.FixedClocks;
import edu.sen4013.crs.support.TestWorld;
import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

/** Boundary value analysis (spec §8.2). Expected values come from spec §4. */
class BoundaryValueTest {

    // ------------------------------------------------------------ registration window (BR-03)

    static Stream<Arguments> registrationWindow() {
        return Stream.of(
                Arguments.of("openAt - 1 min", FixedClocks.OPEN_AT.minusMinutes(1), Outcome.REJECTED),
                Arguments.of("openAt", FixedClocks.OPEN_AT, Outcome.ENROLLED),
                Arguments.of("closeAt", FixedClocks.CLOSE_AT, Outcome.ENROLLED),
                Arguments.of("closeAt + 1 min", FixedClocks.CLOSE_AT.plusMinutes(1), Outcome.REJECTED));
    }

    @ParameterizedTest(name = "{displayName} [{index}] {0} -> {2}")
    @MethodSource("registrationWindow")
    @DisplayName("TC-FUN-BVA-01: registration window bounds are inclusive")
    void registrationWindow(String label, LocalDateTime now, Outcome expected) {
        RegistrationResult result = simpleWorld().at(now).service().register("S1", "TGT-01");
        assertThat(result.outcome()).isEqualTo(expected);
        if (expected == Outcome.REJECTED) {
            assertThat(result.reason()).isEqualTo(RejectionReason.REGISTRATION_CLOSED);
        }
    }

    // ------------------------------------------------------------ drop window (BR-15)

    static Stream<Arguments> dropWindow() {
        return Stream.of(
                Arguments.of("between closeAt and dropDeadline", FixedClocks.CLOSE_AT.plusMinutes(1), Outcome.DROPPED),
                Arguments.of("dropDeadline", FixedClocks.DROP_DEADLINE, Outcome.DROPPED),
                Arguments.of("dropDeadline + 1 min", FixedClocks.DROP_DEADLINE.plusMinutes(1), Outcome.REJECTED));
    }

    @ParameterizedTest(name = "{displayName} [{index}] {0} -> {2}")
    @MethodSource("dropWindow")
    @DisplayName("TC-FUN-BVA-02: drop window ends inclusively at dropDeadline")
    void dropWindow(String label, LocalDateTime dropTime, Outcome expected) {
        TestWorld w = simpleWorld();
        assertThat(w.service().register("S1", "TGT-01").outcome()).isEqualTo(Outcome.ENROLLED);
        RegistrationResult result = w.at(dropTime).service().drop("S1", "TGT-01");
        assertThat(result.outcome()).isEqualTo(expected);
        if (expected == Outcome.REJECTED) {
            assertThat(result.reason()).isEqualTo(RejectionReason.DROP_PERIOD_CLOSED);
        }
    }

    @Test
    @DisplayName("TC-FUN-BVA-03: drop at openAt - 1 min gives DROP_PERIOD_CLOSED")
    void dropBeforeOpen() {
        TestWorld w = simpleWorld().at(FixedClocks.OPEN_AT.minusMinutes(1));
        assertThat(w.service().drop("S1", "TGT-01").reason()).isEqualTo(RejectionReason.DROP_PERIOD_CLOSED);
    }

    // ------------------------------------------------------------ capacity and waitlist (BR-12)

    @Test
    @DisplayName("TC-FUN-BVA-04: capacity - 1 enrolled -> next student is ENROLLED")
    void lastSeat() {
        TestWorld w = crowdWorld(3, 2, 4);
        fill(w, 2);
        assertThat(w.service().register("P3", "TGT-01").outcome()).isEqualTo(Outcome.ENROLLED);
    }

    @Test
    @DisplayName("TC-FUN-BVA-05: exactly capacity enrolled -> next student is WAITLISTED at position 1")
    void firstWaitlistPlace() {
        TestWorld w = crowdWorld(3, 2, 4);
        fill(w, 3);
        RegistrationResult result = w.service().register("P4", "TGT-01");
        assertThat(result.outcome()).isEqualTo(Outcome.WAITLISTED);
        assertThat(result.waitlistPosition()).isEqualTo(1);
    }

    @Test
    @DisplayName("TC-FUN-BVA-06: waitlist at wl - 1 -> next student is WAITLISTED at position wl")
    void lastWaitlistPlace() {
        TestWorld w = crowdWorld(3, 2, 6);
        fill(w, 4);
        RegistrationResult result = w.service().register("P5", "TGT-01");
        assertThat(result.outcome()).isEqualTo(Outcome.WAITLISTED);
        assertThat(result.waitlistPosition()).isEqualTo(2);
    }

    @Test
    @DisplayName("TC-FUN-BVA-07: section and waitlist full -> SECTION_FULL")
    void waitlistFull() {
        TestWorld w = crowdWorld(3, 2, 6);
        fill(w, 5);
        assertThat(w.service().register("P6", "TGT-01").reason()).isEqualTo(RejectionReason.SECTION_FULL);
    }

    @Test
    @DisplayName("TC-FUN-BVA-08: waitlistCapacity = 0 and section full -> SECTION_FULL")
    void noWaitlist() {
        TestWorld w = crowdWorld(1, 0, 2);
        fill(w, 1);
        assertThat(w.service().register("P2", "TGT-01").reason()).isEqualTo(RejectionReason.SECTION_FULL);
    }

    // ------------------------------------------------------------ credit limit per standing (BR-11, BR-19)

    @ParameterizedTest
    @EnumSource(AcademicStanding.class)
    @DisplayName("TC-FUN-BVA-09: enrolled + new credits = limit -> ENROLLED (each standing)")
    void creditsAtLimit(AcademicStanding standing) {
        TestWorld w = standingWorld(standing);
        int limit = standing.maxCredits();
        w.enrollLoad("S1", limit - 3);
        w.courseWithSection("NEW3", 3, 5, 0);
        assertThat(w.service().creditLimitOf("S1")).isEqualTo(limit);
        assertThat(w.service().register("S1", "NEW3-01").outcome()).isEqualTo(Outcome.ENROLLED);
        assertThat(w.service().enrolledCredits("S1")).isEqualTo(limit);
    }

    @ParameterizedTest
    @EnumSource(AcademicStanding.class)
    @DisplayName("TC-FUN-BVA-10: enrolled + new credits = limit + 1 -> CREDIT_LIMIT_EXCEEDED (each standing)")
    void creditsOverLimit(AcademicStanding standing) {
        TestWorld w = standingWorld(standing);
        int limit = standing.maxCredits();
        w.enrollLoad("S1", limit - 3);
        w.courseWithSection("NEW4", 4, 5, 0);
        assertThat(w.service().register("S1", "NEW4-01").reason()).isEqualTo(RejectionReason.CREDIT_LIMIT_EXCEEDED);
    }

    // ------------------------------------------------------------ GPA bands (BR-19)

    @ParameterizedTest(name = "{displayName} [{index}] GPA {0} -> {1}")
    @CsvSource({"1.99, 15", "2.00, 21", "2.99, 21", "3.00, 24", "3.49, 24", "3.50, 27", "0.00, 15", "4.00, 27"})
    @DisplayName("TC-FUN-BVA-11: CreditLimitPolicy band boundaries")
    void gpaBandsUnit(BigDecimal gpa, int expectedLimit) {
        assertThat(new CreditLimitPolicy().limitFor(Optional.of(gpa))).isEqualTo(expectedLimit);
    }

    @Test
    @DisplayName("TC-FUN-BVA-12: no GPA (new student) -> limit 21")
    void noGpa() {
        assertThat(new CreditLimitPolicy().limitFor(Optional.empty())).isEqualTo(21);
        assertThat(new CreditLimitPolicy().standingFor(Optional.empty())).isEqualTo(AcademicStanding.NEW_STUDENT);
    }

    static Stream<Arguments> exactGpaTranscripts() {
        // major credits of grade A + minor credits of grade B -> exact GPA before rounding
        return Stream.of(
                Arguments.of(CC, 79, DC, 1, "1.99", 15),  // 159.5 / 80 = 1.99375
                Arguments.of(CC, 10, CC, 0, "2.00", 21),
                Arguments.of(BB, 79, CB, 1, "2.99", 21),  // 239.5 / 80 = 2.99375
                Arguments.of(BB, 10, BB, 0, "3.00", 24),
                Arguments.of(BA, 79, BB, 1, "3.49", 24),  // 279.5 / 80 = 3.49375
                Arguments.of(BA, 10, BA, 0, "3.50", 27));
    }

    @ParameterizedTest(name = "{displayName} [{index}] GPA {4} -> {5}")
    @MethodSource("exactGpaTranscripts")
    @DisplayName("TC-FUN-BVA-13: end-to-end GPA band boundaries through RegistrationService")
    void gpaBandsEndToEnd(LetterGrade major, int majorCr, LetterGrade minor, int minorCr, String gpa, int limit) {
        TestWorld w = TestWorld.world();
        List<CompletedCourse> transcript = w.transcript(major, majorCr, minor, minorCr);
        w.student(aStudent().id("S1").withTranscript(transcript).build());
        assertThat(w.service().gpaOf("S1")).contains(new BigDecimal(gpa));
        assertThat(w.service().creditLimitOf("S1")).isEqualTo(limit);
    }

    @ParameterizedTest(name = "{displayName} [{index}] {0} -> {1}")
    @CsvSource({"2.995, 24", "2.994, 21", "1.995, 21", "1.994, 15", "3.495, 27", "3.494, 24"})
    @DisplayName("TC-FUN-BVA-14: GPA is rounded HALF_UP to 2 decimals before the band check")
    void roundingAcrossBand(BigDecimal unroundedGpa, int expectedLimit) {
        assertThat(new CreditLimitPolicy().limitFor(Optional.of(unroundedGpa))).isEqualTo(expectedLimit);
    }

    @Test
    @DisplayName("TC-FUN-BVA-15: end-to-end GPA 2.995 rounds to 3.00 and gives HIGH (24)")
    void roundingEndToEnd() {
        TestWorld w = TestWorld.world();
        w.student(aStudent().id("S1").withTranscript(w.transcript(BB, 99, CB, 1)).build()); // 299.5 / 100
        assertThat(w.service().gpaOf("S1")).contains(new BigDecimal("3.00"));
        assertThat(w.service().standingOf("S1")).isEqualTo(AcademicStanding.HIGH);
        assertThat(w.service().creditLimitOf("S1")).isEqualTo(24);
    }

    // ------------------------------------------------------------ time overlap (BR-10, DV-05)

    @ParameterizedTest(name = "{displayName} [{index}] {0}")
    @CsvSource({
            "touching (end == other.start),   MONDAY, 09:00, 10:50, MONDAY,  10:50, 12:00, false",
            "1 minute overlap,                MONDAY, 09:00, 10:50, MONDAY,  10:49, 12:00, true",
            "identical slots,                 MONDAY, 09:00, 10:50, MONDAY,  09:00, 10:50, true",
            "same time on different days,     MONDAY, 09:00, 10:50, TUESDAY, 09:00, 10:50, false",
            "one slot inside the other,       MONDAY, 09:00, 12:00, MONDAY,  10:00, 11:00, true",
            "touching the other way round,    MONDAY, 10:50, 12:00, MONDAY,  09:00, 10:50, false"})
    @DisplayName("TC-FUN-BVA-16: time slot overlap boundaries")
    void overlapBoundaries(String label, DayOfWeek d1, String s1, String e1, DayOfWeek d2, String s2, String e2,
                           boolean expected) {
        assertThat(TimeSlot.of(d1, s1, e1).overlaps(TimeSlot.of(d2, s2, e2))).isEqualTo(expected);
    }

    @Test
    @DisplayName("TC-FUN-BVA-17: touching sections can both be ENROLLED; 1 minute overlap gives TIME_CONFLICT")
    void touchingSectionsEndToEnd() {
        TestWorld w = TestWorld.world().course("A", 3).course("B", 3).course("C", 3)
                .section("A-01", "A", 5, 0, TimeSlot.of(DayOfWeek.MONDAY, "09:00", "10:50"))
                .section("B-01", "B", 5, 0, TimeSlot.of(DayOfWeek.MONDAY, "10:50", "12:00"))
                .section("C-01", "C", 5, 0, TimeSlot.of(DayOfWeek.MONDAY, "08:00", "09:01"))
                .student(aStudent().id("S1").build());
        assertThat(w.service().register("S1", "A-01").outcome()).isEqualTo(Outcome.ENROLLED);
        assertThat(w.service().register("S1", "B-01").outcome()).isEqualTo(Outcome.ENROLLED);
        assertThat(w.service().register("S1", "C-01").reason()).isEqualTo(RejectionReason.TIME_CONFLICT);
    }

    // ------------------------------------------------------------ minYear (BR-08)

    @ParameterizedTest
    @ValueSource(ints = {2, 3, 4})
    @DisplayName("TC-FUN-BVA-18: year = minYear - 1 -> CLASS_STANDING_NOT_MET; year = minYear -> ENROLLED")
    void minYearBoundary(int minYear) {
        TestWorld w = TestWorld.world().course("ADV", 3, minYear)
                .section("ADV-01", "ADV", 5, 0, TimeSlot.of(DayOfWeek.MONDAY, "09:00", "10:00"))
                .student(aStudent().id("LOW").year(minYear - 1).build())
                .student(aStudent().id("OK").year(minYear).build());
        assertThat(w.service().register("LOW", "ADV-01").reason()).isEqualTo(RejectionReason.CLASS_STANDING_NOT_MET);
        assertThat(w.service().register("OK", "ADV-01").outcome()).isEqualTo(Outcome.ENROLLED);
    }

    // ------------------------------------------------------------ tuition (BR-20)

    @ParameterizedTest(name = "{displayName} [{index}] {0} cr -> {1}")
    @CsvSource({"0, 0.00", "1, 3000.00", "11, 28000.00", "12, 28500.00", "13, 28500.00"})
    @DisplayName("TC-FUN-BVA-19: tuition credit boundaries (0% scholarship)")
    void tuitionCredits(int credits, String expected) {
        assertThat(new TuitionCalculator().calculate(credits, 0)).isEqualByComparingTo(expected);
    }

    @ParameterizedTest(name = "{displayName} [{index}] {0}% -> {1}")
    @CsvSource({"0, 28500.00", "1, 28220.00", "99, 780.00", "100, 500.00"})
    @DisplayName("TC-FUN-BVA-20: tuition scholarship boundaries (12 credits)")
    void tuitionScholarship(int scholarship, String expected) {
        assertThat(new TuitionCalculator().calculate(12, scholarship)).isEqualByComparingTo(expected);
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 101})
    @DisplayName("TC-FUN-BVA-21: scholarship -1 and 101 are rejected by the tuition calculator")
    void tuitionInvalidScholarship(int scholarship) {
        assertThatIllegalArgumentException().isThrownBy(() -> new TuitionCalculator().calculate(12, scholarship));
    }

    @Test
    @DisplayName("TC-FUN-BVA-22: negative credits are rejected by the tuition calculator")
    void tuitionNegativeCredits() {
        assertThatIllegalArgumentException().isThrownBy(() -> new TuitionCalculator().calculate(-1, 0));
    }

    @ParameterizedTest(name = "{displayName} [{index}] {0} cr, {1}% -> {2}")
    @CsvSource({"0, 0, 0.00", "3, 0, 8000.00", "11, 0, 28000.00", "12, 0, 28500.00", "12, 50, 14500.00",
            "12, 100, 500.00", "18, 25, 21500.00"})
    @DisplayName("TC-FUN-BVA-23: tuition oracle values from the specification")
    void tuitionOracle(int credits, int scholarship, String expected) {
        BigDecimal actual = new TuitionCalculator().calculate(credits, scholarship);
        assertThat(actual).isEqualByComparingTo(expected);
        assertThat(actual.scale()).isEqualTo(2);
    }

    // ------------------------------------------------------------ helpers

    private static TestWorld simpleWorld() {
        return TestWorld.world().courseWithSection("TGT", 3, 5, 1).student(aStudent().id("S1").build());
    }

    /** One target section and students P1..Pn. */
    private static TestWorld crowdWorld(int capacity, int waitlist, int students) {
        TestWorld w = TestWorld.world().courseWithSection("TGT", 3, capacity, waitlist);
        for (int i = 1; i <= students; i++) {
            w.student(aStudent().id("P" + i).build());
        }
        return w;
    }

    private static void fill(TestWorld w, int count) {
        for (int i = 1; i <= count; i++) {
            RegistrationResult r = w.service().register("P" + i, "TGT-01");
            assertThat(r.isRejected()).as("set-up registration of P%d", i).isFalse();
        }
    }

    /** A world with student S1 whose transcript yields the requested standing. */
    static TestWorld standingWorld(AcademicStanding standing) {
        TestWorld w = TestWorld.world();
        List<CompletedCourse> transcript = switch (standing) {
            case NEW_STUDENT -> List.of();
            case PROBATION -> w.transcript(DD, 10);
            case NORMAL -> w.transcript(CC, 10);
            case HIGH -> w.transcript(BB, 10);
            case HONOR -> w.transcript(AA, 10);
        };
        w.student(aStudent().id("S1").withTranscript(transcript).build());
        assertThat(w.service().standingOf("S1")).isEqualTo(standing);
        return w;
    }
}
