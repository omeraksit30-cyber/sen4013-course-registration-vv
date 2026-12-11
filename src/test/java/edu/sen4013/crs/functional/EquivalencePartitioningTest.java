package edu.sen4013.crs.functional;

import static edu.sen4013.crs.support.StudentBuilder.aStudent;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatNoException;

import edu.sen4013.crs.domain.CompletedCourse;
import edu.sen4013.crs.domain.Course;
import edu.sen4013.crs.domain.HoldType;
import edu.sen4013.crs.domain.LetterGrade;
import edu.sen4013.crs.domain.RegistrationPeriod;
import edu.sen4013.crs.domain.Section;
import edu.sen4013.crs.domain.TimeSlot;
import edu.sen4013.crs.service.Outcome;
import edu.sen4013.crs.service.RegistrationResult;
import edu.sen4013.crs.service.RejectionReason;
import edu.sen4013.crs.support.FixedClocks;
import edu.sen4013.crs.support.TestWorld;
import java.time.DayOfWeek;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Equivalence partitioning (spec §8.1). Each test covers one valid or invalid class with a representative value.
 * Expected values come from the spec (§3, §4), not from the implementation.
 */
class EquivalencePartitioningTest {

    private static final TimeSlot SLOT = TimeSlot.of(DayOfWeek.MONDAY, "09:00", "10:50");

    // ------------------------------------------------------------ Student year (DV-01)

    @ParameterizedTest
    @ValueSource(ints = {1, 2, 3, 4})
    @DisplayName("TC-FUN-EP-01: student year in valid class 1..4 is accepted")
    void validYear(int year) {
        assertThat(aStudent().year(year).build().year()).isEqualTo(year);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -3})
    @DisplayName("TC-FUN-EP-02: student year in invalid class <= 0 is rejected")
    void yearTooLow(int year) {
        assertThatIllegalArgumentException().isThrownBy(() -> aStudent().year(year).build());
    }

    @ParameterizedTest
    @ValueSource(ints = {5, 9})
    @DisplayName("TC-FUN-EP-03: student year in invalid class >= 5 is rejected")
    void yearTooHigh(int year) {
        assertThatIllegalArgumentException().isThrownBy(() -> aStudent().year(year).build());
    }

    // ------------------------------------------------------------ Scholarship (DV-02)

    @Test
    @DisplayName("TC-FUN-EP-04: scholarship in valid class 0..100 is accepted")
    void validScholarship() {
        assertThat(aStudent().scholarship(50).build().scholarshipPercent()).isEqualTo(50);
    }

    @Test
    @DisplayName("TC-FUN-EP-05: scholarship in invalid class < 0 is rejected")
    void negativeScholarship() {
        assertThatIllegalArgumentException().isThrownBy(() -> aStudent().scholarship(-5).build());
    }

    @Test
    @DisplayName("TC-FUN-EP-06: scholarship in invalid class > 100 is rejected")
    void scholarshipAbove100() {
        assertThatIllegalArgumentException().isThrownBy(() -> aStudent().scholarship(150).build());
    }

    // ------------------------------------------------------------ Course credits / minYear (DV-03)

    @Test
    @DisplayName("TC-FUN-EP-07: course credits in valid class 1..8 are accepted")
    void validCredits() {
        assertThat(new Course("C1", "T", 4).credits()).isEqualTo(4);
    }

    @Test
    @DisplayName("TC-FUN-EP-08: course credits 0 are rejected")
    void zeroCredits() {
        assertThatIllegalArgumentException().isThrownBy(() -> new Course("C1", "T", 0));
    }

    @Test
    @DisplayName("TC-FUN-EP-09: course credits > 8 are rejected")
    void tooManyCredits() {
        assertThatIllegalArgumentException().isThrownBy(() -> new Course("C1", "T", 12));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 5})
    @DisplayName("TC-FUN-EP-10: course minYear outside 1..4 is rejected")
    void invalidMinYear(int minYear) {
        assertThatIllegalArgumentException().isThrownBy(() -> new Course("C1", "T", 3, Set.of(), minYear));
    }

    // ------------------------------------------------------------ Section capacity / waitlist (DV-04)

    @Test
    @DisplayName("TC-FUN-EP-11: section capacity >= 1 is accepted")
    void validCapacity() {
        assertThat(new Section("X-01", "X", 30, 5, List.of(SLOT), "I").capacity()).isEqualTo(30);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -2})
    @DisplayName("TC-FUN-EP-12: section capacity 0 or negative is rejected")
    void invalidCapacity(int capacity) {
        assertThatIllegalArgumentException().isThrownBy(() -> new Section("X-01", "X", capacity, 1, List.of(SLOT), "I"));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 3})
    @DisplayName("TC-FUN-EP-13: waitlist capacity 0 or > 0 is accepted")
    void validWaitlistCapacity(int wl) {
        assertThat(new Section("X-01", "X", 1, wl, List.of(SLOT), "I").waitlistCapacity()).isEqualTo(wl);
    }

    @Test
    @DisplayName("TC-FUN-EP-14: negative waitlist capacity is rejected")
    void negativeWaitlistCapacity() {
        assertThatIllegalArgumentException().isThrownBy(() -> new Section("X-01", "X", 1, -1, List.of(SLOT), "I"));
    }

    @Test
    @DisplayName("TC-FUN-EP-15: a section without time slots is rejected")
    void sectionWithoutSlots() {
        assertThatIllegalArgumentException().isThrownBy(() -> new Section("X-01", "X", 1, 0, List.of(), "I"));
    }

    // ------------------------------------------------------------ TimeSlot (DV-05)

    @Test
    @DisplayName("TC-FUN-EP-16: time slot with start < end is accepted")
    void validSlot() {
        assertThatNoException().isThrownBy(() -> TimeSlot.of(DayOfWeek.MONDAY, "09:00", "09:01"));
    }

    @Test
    @DisplayName("TC-FUN-EP-17: time slot with start == end is rejected")
    void emptySlot() {
        assertThatIllegalArgumentException().isThrownBy(() -> TimeSlot.of(DayOfWeek.MONDAY, "09:00", "09:00"));
    }

    @Test
    @DisplayName("TC-FUN-EP-18: time slot with start > end is rejected")
    void reversedSlot() {
        assertThatIllegalArgumentException().isThrownBy(() -> TimeSlot.of(DayOfWeek.MONDAY, "10:00", "09:00"));
    }

    // ------------------------------------------------------------ Period / transcript (DV-06, DV-07)

    @Test
    @DisplayName("TC-FUN-EP-19: registration period with openAt >= closeAt is rejected")
    void periodOpenAfterClose() {
        assertThatIllegalArgumentException().isThrownBy(() ->
                new RegistrationPeriod(FixedClocks.CLOSE_AT, FixedClocks.CLOSE_AT, FixedClocks.DROP_DEADLINE));
    }

    @Test
    @DisplayName("TC-FUN-EP-20: registration period with dropDeadline < closeAt is rejected")
    void dropDeadlineBeforeClose() {
        assertThatIllegalArgumentException().isThrownBy(() ->
                new RegistrationPeriod(FixedClocks.OPEN_AT, FixedClocks.CLOSE_AT, FixedClocks.CLOSE_AT.minusMinutes(1)));
    }

    @Test
    @DisplayName("TC-FUN-EP-21: completed course with attempt < 1 is rejected")
    void attemptZero() {
        assertThatIllegalArgumentException().isThrownBy(() -> new CompletedCourse("C1", LetterGrade.AA, 0));
    }

    // ------------------------------------------------------------ Grades for prerequisites (BR-09) and retakes (BR-07)

    @ParameterizedTest
    @EnumSource(value = LetterGrade.class, names = {"AA", "BA", "BB", "CB", "CC", "DC", "DD"})
    @DisplayName("TC-FUN-EP-22: prerequisite grade in passing class AA..DD allows registration")
    void prerequisitePassingClass(LetterGrade grade) {
        assertThat(registerWithPrerequisiteGrade(grade).outcome()).isEqualTo(Outcome.ENROLLED);
    }

    @ParameterizedTest
    @EnumSource(value = LetterGrade.class, names = {"FD", "FF"})
    @DisplayName("TC-FUN-EP-23: prerequisite grade in failing class FD/FF gives PREREQUISITE_NOT_MET")
    void prerequisiteFailingClass(LetterGrade grade) {
        assertThat(registerWithPrerequisiteGrade(grade).reason()).isEqualTo(RejectionReason.PREREQUISITE_NOT_MET);
    }

    @ParameterizedTest
    @EnumSource(value = LetterGrade.class, names = {"AA", "BA", "BB", "CB", "CC"})
    @DisplayName("TC-FUN-EP-24: earlier grade CC or better gives ALREADY_PASSED")
    void alreadyPassedClass(LetterGrade grade) {
        assertThat(registerAfterEarlierGrade(grade).reason()).isEqualTo(RejectionReason.ALREADY_PASSED);
    }

    @ParameterizedTest
    @EnumSource(value = LetterGrade.class, names = {"DC", "DD", "FD", "FF"})
    @DisplayName("TC-FUN-EP-25: earlier grade DC..FF allows a retake")
    void retakeAllowedClass(LetterGrade grade) {
        assertThat(registerAfterEarlierGrade(grade).outcome()).isEqualTo(Outcome.ENROLLED);
    }

    // ------------------------------------------------------------ Identity and status classes (BR-01, BR-02, BR-04, BR-05, BR-13, BR-14)

    @Test
    @DisplayName("TC-FUN-EP-26: register with unknown student id gives UNKNOWN_STUDENT")
    void unknownStudentRegister() {
        assertThat(standardWorld().service().register("NOPE", "TGT-01").reason()).isEqualTo(RejectionReason.UNKNOWN_STUDENT);
    }

    @Test
    @DisplayName("TC-FUN-EP-27: register with unknown section id gives UNKNOWN_SECTION")
    void unknownSectionRegister() {
        assertThat(standardWorld().service().register("S1", "NOPE-01").reason()).isEqualTo(RejectionReason.UNKNOWN_SECTION);
    }

    @Test
    @DisplayName("TC-FUN-EP-28: drop with unknown student id gives UNKNOWN_STUDENT")
    void unknownStudentDrop() {
        assertThat(standardWorld().service().drop("NOPE", "TGT-01").reason()).isEqualTo(RejectionReason.UNKNOWN_STUDENT);
    }

    @Test
    @DisplayName("TC-FUN-EP-29: drop with unknown section id gives UNKNOWN_SECTION")
    void unknownSectionDrop() {
        assertThat(standardWorld().service().drop("S1", "NOPE-01").reason()).isEqualTo(RejectionReason.UNKNOWN_SECTION);
    }

    @Test
    @DisplayName("TC-FUN-EP-30: inactive student gives STUDENT_INACTIVE")
    void inactiveStudent() {
        TestWorld w = standardWorld().student(aStudent().id("S2").inactive().build());
        assertThat(w.service().register("S2", "TGT-01").reason()).isEqualTo(RejectionReason.STUDENT_INACTIVE);
    }

    @ParameterizedTest
    @EnumSource(HoldType.class)
    @DisplayName("TC-FUN-EP-31: an inactive hold of any type is ignored")
    void inactiveHoldIgnored(HoldType type) {
        TestWorld w = standardWorld().student(aStudent().id("S2").withInactiveHold(type).build());
        assertThat(w.service().register("S2", "TGT-01").outcome()).isEqualTo(Outcome.ENROLLED);
    }

    @Test
    @DisplayName("TC-FUN-EP-32: drop of a section the student never registered for gives NOT_REGISTERED")
    void dropNotRegistered() {
        assertThat(standardWorld().service().drop("S1", "TGT-01").reason()).isEqualTo(RejectionReason.NOT_REGISTERED);
    }

    // ------------------------------------------------------------ helpers

    private static TestWorld standardWorld() {
        return TestWorld.world().courseWithSection("TGT", 3, 5, 1).student(aStudent().id("S1").build());
    }

    private static RegistrationResult registerWithPrerequisiteGrade(LetterGrade grade) {
        TestWorld w = TestWorld.world().course("PRE", 3).course("ADV", 3, 1, "PRE")
                .section("ADV-01", "ADV", 5, 0, SLOT)
                .student(aStudent().id("S1").withPassed("PRE", grade).build());
        return w.service().register("S1", "ADV-01");
    }

    private static RegistrationResult registerAfterEarlierGrade(LetterGrade grade) {
        TestWorld w = TestWorld.world().courseWithSection("TGT", 3, 5, 0)
                .student(aStudent().id("S1").withPassed("TGT", grade).build());
        return w.service().register("S1", "TGT-01");
    }
}
