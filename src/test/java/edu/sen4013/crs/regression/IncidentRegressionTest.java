package edu.sen4013.crs.regression;

import static edu.sen4013.crs.domain.LetterGrade.AA;
import static edu.sen4013.crs.domain.LetterGrade.BA;
import static edu.sen4013.crs.domain.LetterGrade.CC;
import static edu.sen4013.crs.support.StudentBuilder.aStudent;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatNoException;

import edu.sen4013.crs.domain.CompletedCourse;
import edu.sen4013.crs.domain.Course;
import edu.sen4013.crs.domain.TimeSlot;
import edu.sen4013.crs.repository.InMemoryCourseCatalog;
import edu.sen4013.crs.service.GpaCalculator;
import edu.sen4013.crs.service.Outcome;
import edu.sen4013.crs.service.PrerequisiteChecker;
import edu.sen4013.crs.service.RejectionReason;
import edu.sen4013.crs.support.ExpectedOutcomeOracle;
import edu.sen4013.crs.support.InvariantChecker;
import edu.sen4013.crs.support.RegisterFactors;
import edu.sen4013.crs.support.TestWorld;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.DayOfWeek;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** One permanent regression test per resolved incident (docs/incidents.md). */
@Tag("regression")
class IncidentRegressionTest {

    @Test
    @DisplayName("TC-REG-INC-01: invariant checker accepts a world with empty rosters and waitlists")
    void inc01EmptyRosters() {
        TestWorld w = TestWorld.world().courseWithSection("TGT", 3, 1, 1).student(aStudent().id("S1").build());
        assertThatNoException().isThrownBy(() -> {
            InvariantChecker.checkState(w.service(), w.students, w.sections);
            InvariantChecker.checkFifo(InvariantChecker.waitlists(w.service(), w.sections),
                    InvariantChecker.waitlists(w.service(), w.sections));
        });
    }

    @Test
    @DisplayName("TC-REG-INC-02: a section occupant needs the prerequisite to be a valid fixture")
    void inc02OccupantNeedsPrerequisite() {
        TestWorld w = TestWorld.world().course("PRE", 3).course("TGT", 3, 1, "PRE")
                .section("TGT-01", "TGT", 1, 1, TimeSlot.of(DayOfWeek.MONDAY, "09:00", "10:50"))
                .student(aStudent().id("NO_PRE").build())
                .student(aStudent().id("WITH_PRE").withPassed("PRE", CC).build());
        assertThat(w.service().register("NO_PRE", "TGT-01").reason()).isEqualTo(RejectionReason.PREREQUISITE_NOT_MET);
        assertThat(w.service().register("WITH_PRE", "TGT-01").outcome()).isEqualTo(Outcome.ENROLLED);
    }

    @Test
    @DisplayName("TC-REG-INC-03: with 4 students and 2 + 2 places SECTION_FULL cannot occur")
    void inc03SectionFullUnreachable() {
        TestWorld w = TestWorld.world().courseWithSection("TGT", 3, 2, 2);
        for (String id : List.of("A", "B", "C", "D")) {
            w.student(aStudent().id(id).build());
            assertThat(w.service().register(id, "TGT-01").isRejected()).isFalse();
        }
        assertThat(w.service().enrolledStudents("TGT-01")).hasSize(2);
        assertThat(w.service().waitlist("TGT-01")).hasSize(2);
    }

    @Test
    @DisplayName("TC-REG-INC-04: surefire includes *Properties so the jqwik property classes are executed")
    void inc04PropertiesIncluded() throws IOException {
        String pom = Files.readString(Path.of("pom.xml"));
        assertThat(pom).contains("<include>**/*Properties.java</include>", "<include>**/*Test.java</include>");
    }

    @Test
    @DisplayName("TC-REG-INC-05a: a student with two records of the same course and attempt is rejected")
    void inc05StudentRejectsDuplicateAttempt() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> aStudent().withAttempt("C0", AA, 1).withAttempt("C0", BA, 1).build())
                .withMessageContaining("duplicate attempt 1 for course C0");
    }

    @Test
    @DisplayName("TC-REG-INC-05b: GPA and prerequisite checks reject duplicate attempts instead of depending on order")
    void inc05CalculatorsRejectDuplicateAttempt() {
        InMemoryCourseCatalog catalog = new InMemoryCourseCatalog();
        catalog.add(new Course("C0", "t", 1));
        List<CompletedCourse> duplicate = List.of(new CompletedCourse("C0", AA, 1), new CompletedCourse("C0", BA, 1));
        assertThatIllegalArgumentException().isThrownBy(() -> new GpaCalculator().calculate(duplicate, catalog));
        assertThatIllegalArgumentException().isThrownBy(() -> PrerequisiteChecker.latestAttempts(duplicate));
    }

    @Test
    @DisplayName("TC-REG-INC-05c: distinct attempts are still accepted and the highest attempt counts in any order")
    void inc05DistinctAttemptsOrderIndependent() {
        InMemoryCourseCatalog catalog = new InMemoryCourseCatalog();
        catalog.add(new Course("C0", "t", 1));
        GpaCalculator calc = new GpaCalculator();
        List<CompletedCourse> forward = List.of(new CompletedCourse("C0", AA, 1), new CompletedCourse("C0", BA, 2));
        List<CompletedCourse> backward = List.of(new CompletedCourse("C0", BA, 2), new CompletedCourse("C0", AA, 1));
        assertThat(calc.calculate(forward, catalog)).contains(new BigDecimal("3.50"));
        assertThat(calc.calculate(backward, catalog)).contains(new BigDecimal("3.50"));
    }

    @Test
    @DisplayName("TC-REG-INC-12: no input masking - the covering array uses only valid levels, every invalid level has "
            + "its own single-fault test, and no row is stopped by BR-03/BR-05/BR-09")
    void inc12NoInputMasking() throws IOException {
        List<String> lines;
        try (var in = IncidentRegressionTest.class.getResourceAsStream("/combinatorial/register_pairwise.csv")) {
            lines = new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8).lines()
                    .filter(l -> !l.isBlank()).skip(1).toList();
        }
        var factors = RegisterFactors.FACTORS;
        java.util.Set<String> invalid = new java.util.HashSet<>();
        for (String[] v : RegisterFactors.INVALID_VALUES) {
            invalid.add(v[0] + "=" + v[1]);
        }
        assertThat(lines).isNotEmpty();
        for (String line : lines) {
            String[] row = line.split(",");
            for (int f = 0; f < factors.size(); f++) {
                assertThat(factors.get(f).levels()).as("row %s, factor %s", line, factors.get(f).name()).contains(row[f]);
                assertThat(invalid).as("row %s", line).doesNotContain(factors.get(f).name() + "=" + row[f]);
            }
            assertThat(ExpectedOutcomeOracle.expected(row[0], row[1], row[2], row[3], row[4], row[5], row[6]))
                    .as("row %s is masked by an early rule", line)
                    .isNotIn("REGISTRATION_CLOSED", "HOLD_ACTIVE", "PREREQUISITE_NOT_MET");
        }
        // nothing was lost: every level of the full model is either a valid level or an invalid single-fault value
        for (var full : RegisterFactors.ALL_LEVELS) {
            var valid = factors.stream().filter(f -> f.name().equals(full.name())).findFirst().orElseThrow().levels();
            for (String level : full.levels()) {
                assertThat(valid.contains(level) ^ invalid.contains(full.name() + "=" + level))
                        .as("%s=%s must be exactly one of valid / invalid", full.name(), level).isTrue();
            }
        }
    }
}
