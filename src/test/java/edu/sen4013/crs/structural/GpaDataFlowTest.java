package edu.sen4013.crs.structural;

import static edu.sen4013.crs.domain.LetterGrade.AA;
import static edu.sen4013.crs.domain.LetterGrade.CB;
import static edu.sen4013.crs.domain.LetterGrade.CC;
import static edu.sen4013.crs.domain.LetterGrade.DD;
import static edu.sen4013.crs.domain.LetterGrade.FF;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import edu.sen4013.crs.domain.CompletedCourse;
import edu.sen4013.crs.domain.Course;
import edu.sen4013.crs.repository.InMemoryCourseCatalog;
import edu.sen4013.crs.service.GpaCalculator;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * All-uses data-flow testing of {@link GpaCalculator#calculate} (spec §8.4). Variables: latest (map), previous,
 * totalPoints, totalCredits, result. The DU-pair table is in the project report (section 4.2).
 */
class GpaDataFlowTest {
    private final GpaCalculator calculator = new GpaCalculator();
    private final InMemoryCourseCatalog catalog = new InMemoryCourseCatalog();

    GpaDataFlowTest() {
        catalog.add(new Course("SEN1001", "Intro", 4));
        catalog.add(new Course("MATH1001", "Calc", 3));
        catalog.add(new Course("PHYS1001", "Phys", 3));
    }

    @Test
    @DisplayName("TC-STR-DF-01: empty transcript - def(latest) reaches use in isEmpty() -> GPA empty")
    void emptyTranscript() {
        assertThat(calculator.calculate(List.of(), catalog)).isEmpty();
    }

    @Test
    @DisplayName("TC-STR-DF-02: single course - previous == null, totals defined once and used in result")
    void singleCourse() {
        assertThat(calculator.calculate(List.of(CompletedCourse.of("SEN1001", CB)), catalog))
                .contains(new BigDecimal("2.50"));
    }

    @Test
    @DisplayName("TC-STR-DF-03: several courses - loop-carried defs of totalPoints/totalCredits (oracle 2.35)")
    void severalCourses() {
        List<CompletedCourse> transcript = List.of(CompletedCourse.of("SEN1001", AA),
                CompletedCourse.of("MATH1001", CB), CompletedCourse.of("PHYS1001", FF));
        assertThat(calculator.calculate(transcript, catalog)).contains(new BigDecimal("2.35"));
    }

    @Test
    @DisplayName("TC-STR-DF-04: retake after original - previous != null and newer attempt replaces it (oracle 2.95)")
    void retakeReplacesOlderAttempt() {
        List<CompletedCourse> transcript = List.of(CompletedCourse.of("SEN1001", AA),
                CompletedCourse.of("MATH1001", CB), new CompletedCourse("PHYS1001", FF, 1),
                new CompletedCourse("PHYS1001", CC, 2));
        assertThat(calculator.calculate(transcript, catalog)).contains(new BigDecimal("2.95"));
    }

    @Test
    @DisplayName("TC-STR-DF-05: retake listed before the original - older attempt must not overwrite (oracle 2.95)")
    void retakeListedFirst() {
        List<CompletedCourse> transcript = List.of(new CompletedCourse("PHYS1001", CC, 2),
                CompletedCourse.of("SEN1001", AA), CompletedCourse.of("MATH1001", CB),
                new CompletedCourse("PHYS1001", FF, 1));
        assertThat(calculator.calculate(transcript, catalog)).contains(new BigDecimal("2.95"));
    }

    @Test
    @DisplayName("TC-STR-DF-06: course missing from the catalog - exception before totals are used")
    void unknownCourse() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> calculator.calculate(List.of(CompletedCourse.of("XYZ999", AA)), catalog))
                .withMessageContaining("XYZ999");
    }

    @Test
    @DisplayName("TC-STR-DF-07: use(result) - division is rounded HALF_UP to 2 decimals (2.025 -> 2.03)")
    void roundingHalfUp() {
        InMemoryCourseCatalog c = new InMemoryCourseCatalog();
        List<CompletedCourse> transcript = new java.util.ArrayList<>();
        for (int i = 0; i < 5; i++) {                         // 5 x 8 cr ... adjusted below to 38 cr of CC
            int credits = i < 4 ? 8 : 6;
            c.add(new Course("CC" + i, "t", credits));
            transcript.add(CompletedCourse.of("CC" + i, CC));
        }
        c.add(new Course("A1", "t", 1));
        c.add(new Course("D1", "t", 1));
        transcript.add(CompletedCourse.of("A1", AA));
        transcript.add(CompletedCourse.of("D1", DD));          // (76 + 4 + 1) / 40 = 2.025
        BigDecimal gpa = calculator.calculate(transcript, c).orElseThrow();
        assertThat(gpa).isEqualTo(new BigDecimal("2.03"));
        assertThat(gpa.scale()).isEqualTo(2);
    }
}
