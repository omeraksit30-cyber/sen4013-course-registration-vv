package edu.sen4013.crs.functional;

import static edu.sen4013.crs.demo.SampleData.AYSE;
import static edu.sen4013.crs.demo.SampleData.BURAK;
import static edu.sen4013.crs.demo.SampleData.CAN;
import static edu.sen4013.crs.demo.SampleData.ELIF;
import static edu.sen4013.crs.demo.SampleData.MERT;
import static edu.sen4013.crs.demo.SampleData.SELIN;
import static edu.sen4013.crs.demo.SampleData.ZEYNEP;
import static org.assertj.core.api.Assertions.assertThat;

import edu.sen4013.crs.Main;
import edu.sen4013.crs.demo.SampleData;
import edu.sen4013.crs.domain.AcademicStanding;
import edu.sen4013.crs.domain.EnrollmentStatus;
import edu.sen4013.crs.service.Outcome;
import edu.sen4013.crs.service.RegistrationResult;
import edu.sen4013.crs.service.RegistrationService;
import edu.sen4013.crs.service.RejectionReason;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Acceptance / use-case scenarios (spec §8.11) on the realistic demo data. They support <b>validation</b>:
 * "are we building the right product?" – each test is a user story of a stakeholder.
 */
class AcceptanceScenarioTest {
    private RegistrationService service;

    @BeforeEach
    void setUp() {
        service = new SampleData().newService(SampleData.demoClock());
    }

    @Test
    @DisplayName("TC-FUN-UC-01: honor student registers SEN4013 + SEN4999 without conflict and pays only the 500.00 fee")
    void honorStudentWithFullScholarship() {
        assertThat(service.standingOf(AYSE)).isEqualTo(AcademicStanding.HONOR);
        assertThat(service.creditLimitOf(AYSE)).isEqualTo(27);
        assertThat(service.register(AYSE, "SEN4013-01").outcome()).isEqualTo(Outcome.ENROLLED);
        assertThat(service.register(AYSE, "SEN4999-01").outcome()).isEqualTo(Outcome.ENROLLED);
        assertThat(service.enrolledCredits(AYSE)).isEqualTo(5);
        assertThat(service.tuitionOf(AYSE)).isEqualByComparingTo("500.00");
    }

    @Test
    @DisplayName("TC-FUN-UC-02: a probation student cannot exceed 15 credits")
    void probationStudentLimit() {
        assertThat(service.standingOf(CAN)).isEqualTo(AcademicStanding.PROBATION);
        assertThat(service.register(CAN, "SEN2001-01").outcome()).isEqualTo(Outcome.ENROLLED);
        assertThat(service.register(CAN, "MATH2001-02").outcome()).isEqualTo(Outcome.ENROLLED);
        assertThat(service.register(CAN, "PHYS1001-01").outcome()).isEqualTo(Outcome.ENROLLED);
        assertThat(service.register(CAN, "MATH1001-01").outcome()).isEqualTo(Outcome.ENROLLED);
        assertThat(service.enrolledCredits(CAN)).isEqualTo(13);
        assertThat(service.register(CAN, "SEN1001-01").reason()).isEqualTo(RejectionReason.CREDIT_LIMIT_EXCEEDED);
        assertThat(service.tuitionOf(CAN)).isEqualByComparingTo("28500.00");
    }

    @Test
    @DisplayName("TC-FUN-UC-03: when the enrolled student drops SEN4013-01, the first waitlisted student is enrolled automatically")
    void dropPromotesWaitlistedStudent() {
        service.register(AYSE, "SEN4013-01");
        RegistrationResult waitlisted = service.register(MERT, "SEN4013-01");
        assertThat(waitlisted.outcome()).isEqualTo(Outcome.WAITLISTED);
        assertThat(waitlisted.waitlistPosition()).isEqualTo(1);
        assertThat(service.register(SELIN, "SEN4013-01").reason()).isEqualTo(RejectionReason.SECTION_FULL);

        RegistrationResult drop = service.drop(AYSE, "SEN4013-01");
        assertThat(drop.outcome()).isEqualTo(Outcome.DROPPED);
        assertThat(drop.promotedStudentId()).contains(MERT);
        assertThat(service.enrolledStudents("SEN4013-01")).containsExactly(MERT);
        assertThat(service.waitlist("SEN4013-01")).isEmpty();
        assertThat(service.historyOf(MERT, "SEN4013-01"))
                .containsExactly(EnrollmentStatus.WAITLISTED, EnrollmentStatus.ENROLLED);
        assertThat(service.tuitionOf(MERT)).isEqualByComparingTo("4250.00");
    }

    @Test
    @DisplayName("TC-FUN-UC-04: a financial hold blocks registration, an approved advisor hold does not")
    void holds() {
        assertThat(service.register(ELIF, "SEN4013-01").reason()).isEqualTo(RejectionReason.HOLD_ACTIVE);
        assertThat(service.register(MERT, "SEN4013-01").outcome()).isEqualTo(Outcome.ENROLLED);
    }

    @Test
    @DisplayName("TC-FUN-UC-05: a student cannot take two overlapping sections but can choose another section")
    void timeConflictAndAlternativeSection() {
        assertThat(service.register(CAN, "SEN2001-01").outcome()).isEqualTo(Outcome.ENROLLED);
        assertThat(service.register(CAN, "MATH2001-01").reason()).isEqualTo(RejectionReason.TIME_CONFLICT);
        assertThat(service.register(CAN, "MATH2001-02").outcome()).isEqualTo(Outcome.ENROLLED);
    }

    @Test
    @DisplayName("TC-FUN-UC-06: a first-year new student gets first-year courses only and a discounted tuition")
    void newStudent() {
        assertThat(service.gpaOf(ZEYNEP)).isEmpty();
        assertThat(service.standingOf(ZEYNEP)).isEqualTo(AcademicStanding.NEW_STUDENT);
        assertThat(service.register(ZEYNEP, "SEN2001-01").reason()).isEqualTo(RejectionReason.CLASS_STANDING_NOT_MET);
        assertThat(service.register(ZEYNEP, "SEN1001-01").outcome()).isEqualTo(Outcome.ENROLLED);
        assertThat(service.tuitionOf(ZEYNEP)).isEqualByComparingTo("8000.00");
    }

    @Test
    @DisplayName("TC-FUN-UC-07: failed or low-grade courses can be retaken, passed courses and missing prerequisites cannot")
    void retakesAndPrerequisites() {
        assertThat(service.register(CAN, "PHYS1001-01").outcome()).isEqualTo(Outcome.ENROLLED);   // FF -> retake
        assertThat(service.register(AYSE, "SEN3005-01").reason()).isEqualTo(RejectionReason.ALREADY_PASSED);
        assertThat(service.register(BURAK, "MATH2001-02").reason()).isEqualTo(RejectionReason.PREREQUISITE_NOT_MET);
    }

    @Test
    @DisplayName("TC-FUN-UC-08: the scripted CLI demo story produces the specified outcome for every step")
    void demoStory() {
        List<String> actual = new ArrayList<>();
        for (SampleData.Step step : SampleData.story()) {
            RegistrationResult r = "drop".equals(step.action())
                    ? service.drop(step.studentId(), step.sectionId())
                    : service.register(step.studentId(), step.sectionId());
            actual.add(r.isRejected() ? r.reason().name() : r.outcome().name());
        }
        assertThat(actual).containsExactly(
                "ENROLLED", "ENROLLED", "WAITLISTED", "SECTION_FULL", "HOLD_ACTIVE", "ALREADY_REGISTERED",
                "ALREADY_PASSED", "ENROLLED", "TIME_CONFLICT", "ENROLLED", "ENROLLED", "PREREQUISITE_NOT_MET",
                "CLASS_STANDING_NOT_MET", "ENROLLED", "STUDENT_INACTIVE", "ENROLLED", "ENROLLED",
                "CREDIT_LIMIT_EXCEEDED", "DROPPED", "NOT_REGISTERED");
    }

    @Test
    @DisplayName("TC-FUN-UC-09: the CLI prints the demo table and the help text (FR-07)")
    void cliRuns() {
        String demo = captureMain("demo");
        assertThat(demo).contains("SECTION_FULL", "TIME_CONFLICT", "CREDIT_LIMIT_EXCEEDED", "HOLD_ACTIVE",
                "PREREQUISITE_NOT_MET", "Final state per student", "28500.00");
        assertThat(captureMain("help")).contains("Usage: java -jar target/crs.jar");
    }

    private static String captureMain(String command) {
        PrintStream original = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(buffer, true, StandardCharsets.UTF_8));
            Main.main(new String[] {command});
        } finally {
            System.setOut(original);
        }
        return buffer.toString(StandardCharsets.UTF_8);
    }
}
