package edu.sen4013.crs.combinatorial;

import static edu.sen4013.crs.domain.LetterGrade.AA;
import static edu.sen4013.crs.domain.LetterGrade.BB;
import static edu.sen4013.crs.domain.LetterGrade.CC;
import static edu.sen4013.crs.domain.LetterGrade.DD;
import static edu.sen4013.crs.support.StudentBuilder.aStudent;
import static org.assertj.core.api.Assertions.assertThat;

import edu.sen4013.crs.domain.CompletedCourse;
import edu.sen4013.crs.domain.HoldType;
import edu.sen4013.crs.domain.LetterGrade;
import edu.sen4013.crs.domain.TimeSlot;
import edu.sen4013.crs.service.Outcome;
import edu.sen4013.crs.service.RegistrationResult;
import edu.sen4013.crs.support.ExpectedOutcomeOracle;
import edu.sen4013.crs.support.FixedClocks;
import edu.sen4013.crs.support.RegisterFactors;
import edu.sen4013.crs.support.StudentBuilder;
import edu.sen4013.crs.support.TestWorld;
import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvFileSource;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Executes every row of the pairwise covering array (spec §8.6) and, since INC-12, one single-fault test per
 * invalid level. A fixture is built from the factor levels and the actual result is compared with
 * {@link ExpectedOutcomeOracle}, which knows only the factor levels.
 */
class RegisterPairwiseTest {
    private static final TimeSlot TARGET_SLOT = TimeSlot.of(DayOfWeek.MONDAY, "09:00", "10:50");

    @ParameterizedTest(name = "[{index}] {0},{1},{2},{3},{4},{5},{6}")
    @CsvFileSource(resources = "/combinatorial/register_pairwise.csv", numLinesToSkip = 1)
    @DisplayName("TC-CMB-04: pairwise row (valid levels only) gives the oracle outcome")
    void pairwiseRow(String period, String hold, String prerequisite, String gpaBand, String load,
                     String timeConflict, String sectionState) {
        runAndCheck(period, hold, prerequisite, gpaBand, load, timeConflict, sectionState);
    }

    /**
     * INC-12: each invalid level of period / hold / prerequisite on its own, all other factors at the valid base
     * values (single-fault negative tests, PICT "~" style). The expected outcome comes from the same oracle.
     */
    @ParameterizedTest(name = "[{index}] {0}={1}")
    @MethodSource("invalidValues")
    @DisplayName("TC-CMB-05: single-fault test - one invalid value, all other factors valid")
    void singleInvalidValue(String factor, String level) {
        String[] r = RegisterFactors.baseWith(factor, level);
        String expected = runAndCheck(r[0], r[1], r[2], r[3], r[4], r[5], r[6]);
        assertThat(expected).isIn("REGISTRATION_CLOSED", "HOLD_ACTIVE", "PREREQUISITE_NOT_MET");
    }

    static Stream<Arguments> invalidValues() {
        return RegisterFactors.INVALID_VALUES.stream().map(v -> Arguments.of(v[0], v[1]));
    }

    /** Builds the fixture for one row, runs register and compares with the oracle. Returns the expected outcome. */
    private static String runAndCheck(String period, String hold, String prerequisite, String gpaBand, String load,
                                      String timeConflict, String sectionState) {
        String expected = ExpectedOutcomeOracle.expected(period, hold, prerequisite, gpaBand, load, timeConflict,
                sectionState);

        TestWorld w = TestWorld.world().course("PRE", 3);
        w.course("TGT", 3, 1, "NONE_REQUIRED".equals(prerequisite) ? new String[0] : new String[] {"PRE"});
        boolean full = !"SEATS".equals(sectionState);
        w.section("TGT-01", "TGT", full ? 1 : 5, 1, TARGET_SLOT);
        w.course("CONF", 3).section("CONF-01", "CONF", 5, 0, TARGET_SLOT);
        // occupants of the target section satisfy every rule (INC-02: they need the prerequisite too)
        w.student(aStudent().id("OTHER1").withPassed("PRE", CC).build())
                .student(aStudent().id("OTHER2").withPassed("PRE", CC).build());

        List<CompletedCourse> transcript = transcriptFor(w, gpaBand, prerequisite);
        w.student(aStudent().id("S").withTranscript(transcript).build());            // clean set-up version
        int limit = w.service().creditLimitOf("S");

        if (full) {
            assertThat(w.service().register("OTHER1", "TGT-01").outcome()).isEqualTo(Outcome.ENROLLED);
        }
        if ("FULL_WL_FULL".equals(sectionState)) {
            assertThat(w.service().register("OTHER2", "TGT-01").outcome()).isEqualTo(Outcome.WAITLISTED);
        }
        int loadCredits = "LOW".equals(load) ? 3 : limit - 2;
        if ("YES".equals(timeConflict)) {
            assertThat(w.service().register("S", "CONF-01").outcome()).isEqualTo(Outcome.ENROLLED);
            loadCredits -= 3;
        }
        w.enrollLoad("S", loadCredits);

        w.student(withHold(aStudent().id("S").withTranscript(transcript), hold).build());   // final version
        if ("BEFORE_OPEN".equals(period)) {
            w.at(FixedClocks.OPEN_AT.minusMinutes(1));
        } else if ("AFTER_CLOSE".equals(period)) {
            w.at(FixedClocks.CLOSE_AT.plusMinutes(1));
        }

        RegistrationResult result = w.service().register("S", "TGT-01");
        String actual = result.isRejected() ? result.reason().name() : result.outcome().name();
        assertThat(actual).isEqualTo(expected);
        if ("WAITLISTED".equals(expected)) {
            assertThat(result.waitlistPosition()).isEqualTo(1);
        }
        return expected;
    }

    /** 10 filler credits of the band's grade; if MET, PRE is passed with the same grade (GPA unchanged). */
    private static List<CompletedCourse> transcriptFor(TestWorld w, String band, String prerequisite) {
        if ("NEW".equals(band)) {
            return List.of();
        }
        LetterGrade grade = switch (band) {
            case "PROBATION" -> DD;
            case "NORMAL" -> CC;
            case "HIGH" -> BB;
            default -> AA;
        };
        List<CompletedCourse> transcript = new ArrayList<>(w.transcript(grade, 10));
        if ("MET".equals(prerequisite)) {
            transcript.add(CompletedCourse.of("PRE", grade));
        }
        return transcript;
    }

    private static StudentBuilder withHold(StudentBuilder b, String hold) {
        return switch (hold) {
            case "FINANCIAL" -> b.withHold(HoldType.FINANCIAL);
            case "REGISTRAR" -> b.withHold(HoldType.REGISTRAR);
            case "ADVISOR_NO_APPROVAL" -> b.withHold(HoldType.ADVISOR);
            case "ADVISOR_APPROVED" -> b.withHold(HoldType.ADVISOR).advisorApproval();
            default -> b;
        };
    }
}
