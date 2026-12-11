package edu.sen4013.crs.structural;

import static edu.sen4013.crs.domain.LetterGrade.CC;
import static edu.sen4013.crs.domain.LetterGrade.DC;
import static edu.sen4013.crs.domain.LetterGrade.DD;
import static edu.sen4013.crs.domain.LetterGrade.FF;
import static edu.sen4013.crs.support.StudentBuilder.aStudent;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import edu.sen4013.crs.domain.CompletedCourse;
import edu.sen4013.crs.domain.Course;
import edu.sen4013.crs.domain.Enrollment;
import edu.sen4013.crs.domain.EnrollmentStatus;
import edu.sen4013.crs.domain.Hold;
import edu.sen4013.crs.domain.HoldType;
import edu.sen4013.crs.domain.Section;
import edu.sen4013.crs.domain.Student;
import edu.sen4013.crs.domain.TimeSlot;
import edu.sen4013.crs.repository.InMemoryCourseCatalog;
import edu.sen4013.crs.repository.InMemorySectionRepository;
import edu.sen4013.crs.repository.InMemoryStudentRepository;
import edu.sen4013.crs.service.Outcome;
import edu.sen4013.crs.service.RegistrationResult;
import edu.sen4013.crs.service.RejectionReason;
import edu.sen4013.crs.support.TestWorld;
import java.time.DayOfWeek;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Tests added after the first JaCoCo run to cover branches that the black-box tests missed (spec §8.4).
 * Each display name says which branch of which method it covers.
 */
class BranchGapTest {
    private static final TimeSlot SLOT = TimeSlot.of(DayOfWeek.MONDAY, "09:00", "10:50");

    @Test
    @DisplayName("TC-STR-BR-01: repositories - findById(null) branch returns empty; catalog findAll")
    void repositoriesNullId() {
        assertThat(new InMemoryStudentRepository().findById(null)).isEmpty();
        assertThat(new InMemorySectionRepository().findById(null)).isEmpty();
        InMemoryCourseCatalog catalog = new InMemoryCourseCatalog();
        assertThat(catalog.findByCode(null)).isEmpty();
        catalog.add(new Course("C1", "t", 3));
        assertThat(catalog.findAll()).extracting(Course::code).containsExactly("C1");
    }

    @Test
    @DisplayName("TC-STR-BR-02: Course constructor - null/blank code, null title and null prerequisites branches")
    void courseConstructorBranches() {
        assertThatIllegalArgumentException().isThrownBy(() -> new Course(null, "t", 3));
        assertThatIllegalArgumentException().isThrownBy(() -> new Course("  ", "t", 3));
        Course course = new Course("C1", null, 3, null, 1);
        assertThat(course.title()).isEqualTo("C1");
        assertThat(course.prerequisites()).isEmpty();
    }

    @Test
    @DisplayName("TC-STR-BR-03: Student constructor - null/blank id and null name/holds/transcript branches")
    void studentConstructorBranches() {
        assertThatIllegalArgumentException().isThrownBy(() -> new Student(null, "n", 1, true, null, false, null, 0));
        assertThatIllegalArgumentException().isThrownBy(() -> new Student(" ", "n", 1, true, null, false, null, 0));
        Student s = new Student("S9", null, 1, true, null, false, null, 0);
        assertThat(s.fullName()).isEqualTo("S9");
        assertThat(s.holds()).isEmpty();
        assertThat(s.completedCourses()).isEmpty();
    }

    @Test
    @DisplayName("TC-STR-BR-04: Student copy methods withHolds / withAdvisorApproval / withActive")
    void studentCopyMethods() {
        Student s = aStudent().id("S9").build();
        Student held = s.withHolds(Set.of(Hold.active(HoldType.ADVISOR))).withAdvisorApproval(true).withActive(false);
        assertThat(held.hasActiveHold(HoldType.ADVISOR)).isTrue();
        assertThat(held.advisorApproval()).isTrue();
        assertThat(held.active()).isFalse();
        assertThat(held.id()).isEqualTo("S9");
        assertThat(s.holds()).isEmpty();
    }

    @Test
    @DisplayName("TC-STR-BR-05: Section constructor - null/blank id and course, null slots, null instructor branches")
    void sectionConstructorBranches() {
        assertThatIllegalArgumentException().isThrownBy(() -> new Section(null, "C", 1, 0, List.of(SLOT), "I"));
        assertThatIllegalArgumentException().isThrownBy(() -> new Section(" ", "C", 1, 0, List.of(SLOT), "I"));
        assertThatIllegalArgumentException().isThrownBy(() -> new Section("X", null, 1, 0, List.of(SLOT), "I"));
        assertThatIllegalArgumentException().isThrownBy(() -> new Section("X", " ", 1, 0, List.of(SLOT), "I"));
        assertThatIllegalArgumentException().isThrownBy(() -> new Section("X", "C", 1, 0, null, "I"));
        assertThat(new Section("X", "C", 1, 0, List.of(SLOT), null).instructor()).isEqualTo("TBA");
    }

    @Test
    @DisplayName("TC-STR-BR-06: Section.overlaps - nested loop, overlap found only on the second slot")
    void sectionOverlapsSecondSlot() {
        Section a = new Section("A", "C", 1, 0, List.of(TimeSlot.of(DayOfWeek.TUESDAY, "09:00", "10:00"), SLOT), "I");
        Section b = new Section("B", "D", 1, 0, List.of(TimeSlot.of(DayOfWeek.FRIDAY, "09:00", "10:00"),
                TimeSlot.of(DayOfWeek.MONDAY, "10:00", "11:00")), "I");
        Section c = new Section("C", "E", 1, 0, List.of(TimeSlot.of(DayOfWeek.FRIDAY, "12:00", "13:00")), "I");
        assertThat(a.overlaps(b)).isTrue();
        assertThat(a.overlaps(c)).isFalse();
    }

    @Test
    @DisplayName("TC-STR-BR-07: CompletedCourse null/blank code; TimeSlot and Enrollment toString branches")
    void smallBranches() {
        assertThatIllegalArgumentException().isThrownBy(() -> new CompletedCourse(null, CC, 1));
        assertThatIllegalArgumentException().isThrownBy(() -> new CompletedCourse(" ", CC, 1));
        assertThat(SLOT.toString()).isEqualTo("MON 09:00-10:50");
        assertThat(new Enrollment("S", "X", EnrollmentStatus.WAITLISTED, 2).toString()).isEqualTo("S@X:WAITLISTED#2");
        assertThat(new Enrollment("S", "X", EnrollmentStatus.ENROLLED, 0).toString()).isEqualTo("S@X:ENROLLED");
    }

    @Test
    @DisplayName("TC-STR-BR-08: PrerequisiteChecker.latestAttempts - retake passes a prerequisite that was failed before")
    void latestAttemptPassesPrerequisite() {
        TestWorld w = prerequisiteWorld(aStudent().id("S1").withAttempt("PRE", FF, 1).withAttempt("PRE", DD, 2));
        assertThat(w.service().register("S1", "ADV-01").outcome()).isEqualTo(Outcome.ENROLLED);
    }

    @Test
    @DisplayName("TC-STR-BR-09: PrerequisiteChecker.latestAttempts - a later failed attempt cancels an earlier pass")
    void latestAttemptFailsPrerequisite() {
        TestWorld w = prerequisiteWorld(aStudent().id("S1").withAttempt("PRE", FF, 2).withAttempt("PRE", DD, 1));
        assertThat(w.service().register("S1", "ADV-01").reason()).isEqualTo(RejectionReason.PREREQUISITE_NOT_MET);
    }

    @Test
    @DisplayName("TC-STR-BR-10: ALREADY_PASSED uses the latest attempt (CC then DC -> retake allowed; DC then CC -> passed)")
    void alreadyPassedUsesLatestAttempt() {
        TestWorld w = TestWorld.world().courseWithSection("TGT", 3, 5, 0)
                .student(aStudent().id("S1").withAttempt("TGT", CC, 1).withAttempt("TGT", DC, 2).build())
                .student(aStudent().id("S2").withAttempt("TGT", DC, 1).withAttempt("TGT", CC, 2).build());
        assertThat(w.service().register("S1", "TGT-01").outcome()).isEqualTo(Outcome.ENROLLED);
        assertThat(w.service().register("S2", "TGT-01").reason()).isEqualTo(RejectionReason.ALREADY_PASSED);
    }

    @Test
    @DisplayName("TC-STR-BR-11: RegistrationResult invariants - inconsistent outcome/reason/position combinations are rejected")
    void registrationResultValidation() {
        assertThatIllegalArgumentException().isThrownBy(() ->
                new RegistrationResult(Outcome.ENROLLED, RejectionReason.SECTION_FULL, 0, Optional.empty(), "x"));
        assertThatIllegalArgumentException().isThrownBy(() ->
                new RegistrationResult(Outcome.REJECTED, null, 0, Optional.empty(), "x"));
        assertThatIllegalArgumentException().isThrownBy(() ->
                new RegistrationResult(Outcome.WAITLISTED, null, 0, Optional.empty(), "x"));
        assertThatIllegalArgumentException().isThrownBy(() ->
                new RegistrationResult(Outcome.ENROLLED, null, 3, Optional.empty(), "x"));
        RegistrationResult r = new RegistrationResult(Outcome.DROPPED, null, 0, null, null);
        assertThat(r.promotedStudentId()).isEmpty();
        assertThat(r.message()).isEmpty();
    }

    @Test
    @DisplayName("TC-STR-BR-12: RegistrationService queries - unknown ids, no history, not on the waitlist")
    void serviceQueryBranches() {
        TestWorld w = TestWorld.world().courseWithSection("TGT", 3, 5, 0).student(aStudent().id("S1").build());
        assertThat(w.service().historyOf("S1", "TGT-01")).isEmpty();
        assertThat(w.service().waitlistPosition("S1", "TGT-01")).isEmpty();
        assertThat(w.service().statusOf("S1", "TGT-01")).isEmpty();
        assertThatIllegalArgumentException().isThrownBy(() -> w.service().gpaOf("NOPE"));
        assertThatIllegalArgumentException().isThrownBy(() -> w.service().waitlist("NOPE-01"));
    }

    @Test
    @DisplayName("TC-STR-BR-13: RegistrationService.courseOf - a section whose course is missing is a data error")
    void sectionWithUnknownCourse() {
        TestWorld w = TestWorld.world().section("GHOST-01", "GHOST", 5, 0, SLOT).student(aStudent().id("S1").build());
        assertThatThrownBy(() -> w.service().register("S1", "GHOST-01"))
                .isInstanceOf(IllegalStateException.class).hasMessageContaining("unknown course GHOST");
    }

    @Test
    @DisplayName("TC-STR-BR-14: Enrollment.waitlistPosition - renumbered after a drop ahead; empty when ENROLLED")
    void enrollmentWaitlistPositionRenumbered() {
        TestWorld w = TestWorld.world().courseWithSection("TGT", 3, 1, 3);
        for (String id : List.of("E", "A", "B", "C")) {
            w.student(aStudent().id(id).build());
            w.service().register(id, "TGT-01");
        }
        assertThat(w.service().drop("B", "TGT-01").outcome()).isEqualTo(Outcome.DROPPED);
        assertThat(w.service().enrollmentsOf("A").get(0).waitlistPosition()).hasValue(1);
        assertThat(w.service().enrollmentsOf("C").get(0).waitlistPosition()).hasValue(2);
        assertThat(w.service().waitlistPosition("C", "TGT-01")).hasValue(2);
        assertThat(w.service().enrollmentsOf("E").get(0).waitlistPosition()).isEmpty();
    }

    private static TestWorld prerequisiteWorld(edu.sen4013.crs.support.StudentBuilder student) {
        return TestWorld.world().course("PRE", 3).course("ADV", 3, 1, "PRE").section("ADV-01", "ADV", 5, 0, SLOT)
                .student(student.build());
    }
}
