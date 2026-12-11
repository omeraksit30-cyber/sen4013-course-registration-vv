package edu.sen4013.crs.structural;

import static edu.sen4013.crs.support.StudentBuilder.aStudent;
import static org.assertj.core.api.Assertions.assertThat;

import edu.sen4013.crs.domain.Course;
import edu.sen4013.crs.domain.EnrollmentStatus;
import edu.sen4013.crs.domain.Section;
import edu.sen4013.crs.domain.Student;
import edu.sen4013.crs.domain.TimeSlot;
import edu.sen4013.crs.service.Outcome;
import edu.sen4013.crs.service.RegistrationResult;
import edu.sen4013.crs.service.RegistrationService;
import edu.sen4013.crs.support.TestWorld;
import java.time.DayOfWeek;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Tests added after the first PIT run (report §4.6). Each one closes a test gap shown by a surviving mutant;
 * the display name names the mutant (class:line, mutator). Equivalent mutants get no test - see
 * docs/results/pit-survivor-analysis.tsv.
 */
class MutationGapTest {
    private static final TimeSlot SLOT = TimeSlot.of(DayOfWeek.MONDAY, "09:00", "10:50");

    /** TGT-01 has one seat and one waitlist place; S has an empty transcript, so its credit limit is 21. */
    private static TestWorld waitlistWorld() {
        return TestWorld.world()
                .course("TGT", 3).section("TGT-01", "TGT", 1, 1, SLOT)
                .student(aStudent().id("S").withTranscript(List.of()).build())
                .student(aStudent().id("O1").build());
    }

    @Test
    @DisplayName("TC-STR-BR-15: BR-17 promotion at exactly the credit limit (18 + 3 = 21 = limit) is allowed "
            + "[kills RegistrationService:164 ConditionalsBoundary]")
    void promotionOnPointOfCreditLimit() {
        TestWorld w = waitlistWorld();
        RegistrationService svc = w.service();
        assertThat(svc.register("O1", "TGT-01").outcome()).isEqualTo(Outcome.ENROLLED);
        assertThat(svc.register("S", "TGT-01").outcome()).isEqualTo(Outcome.WAITLISTED);
        w.enrollLoad("S", 18);
        assertThat(svc.creditLimitOf("S")).isEqualTo(21);

        RegistrationResult r = svc.drop("O1", "TGT-01");

        assertThat(r.promotedStudentId()).contains("S");
        assertThat(svc.statusOf("S", "TGT-01")).contains(EnrollmentStatus.ENROLLED);
        assertThat(svc.enrolledCredits("S")).isEqualTo(21);
    }

    @Test
    @DisplayName("TC-STR-BR-16: drop message names the promoted student, plain 'Dropped' without promotion "
            + "[kills RegistrationService:149 EmptyObjectReturnVals]")
    void dropMessageNamesPromotedStudent() {
        TestWorld w = waitlistWorld();
        RegistrationService svc = w.service();
        svc.register("O1", "TGT-01");
        svc.register("S", "TGT-01");

        assertThat(svc.drop("O1", "TGT-01").message()).isEqualTo("Dropped; S promoted from the waitlist");
        assertThat(svc.drop("S", "TGT-01").message()).isEqualTo("Dropped");
    }

    @Test
    @DisplayName("TC-STR-BR-17: RegistrationResult keeps a non-null message [kills RegistrationResult:24 RemoveConditional]")
    void resultKeepsMessage() {
        assertThat(new RegistrationResult(Outcome.DROPPED, null, 0, Optional.empty(), "done").message())
                .isEqualTo("done");
        assertThat(RegistrationResult.enrolled("Enrolled in TGT-01").message()).isEqualTo("Enrolled in TGT-01");
    }

    @Test
    @DisplayName("TC-STR-BR-18: constructors keep a given fullName / title / instructor (spec §3.2, §3.4, §3.5) "
            + "[kills Student:13, Course:11, Section:25 RemoveConditional]")
    void constructorsKeepGivenNames() {
        Student student = new Student("S1001", "Ayse Yilmaz", 2, true, Set.of(), false, List.of(), 0);
        Course course = new Course("SEN4013", "Software Verification and Validation", 3);
        Section section = new Section("SEN4013-01", "SEN4013", 30, 5, List.of(SLOT), "Dr. Demir");

        assertThat(student.fullName()).isEqualTo("Ayse Yilmaz");
        assertThat(course.title()).isEqualTo("Software Verification and Validation");
        assertThat(section.instructor()).isEqualTo("Dr. Demir");
    }
}
