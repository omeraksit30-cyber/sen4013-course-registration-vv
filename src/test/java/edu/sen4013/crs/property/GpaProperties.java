package edu.sen4013.crs.property;

import static org.assertj.core.api.Assertions.assertThat;

import edu.sen4013.crs.domain.CompletedCourse;
import edu.sen4013.crs.domain.Course;
import edu.sen4013.crs.domain.LetterGrade;
import edu.sen4013.crs.repository.InMemoryCourseCatalog;
import edu.sen4013.crs.service.GpaCalculator;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import net.jqwik.api.Arbitraries;
import net.jqwik.api.Arbitrary;
import net.jqwik.api.Combinators;
import net.jqwik.api.ForAll;
import net.jqwik.api.Label;
import net.jqwik.api.Property;
import net.jqwik.api.Provide;

/** Properties of the GPA calculation (spec §8.7). */
class GpaProperties {
    private final GpaCalculator calculator = new GpaCalculator();
    private final InMemoryCourseCatalog catalog = new InMemoryCourseCatalog();

    GpaProperties() {
        for (int i = 0; i < 6; i++) {
            catalog.add(new Course("C" + i, "t", i + 1));
        }
    }

    @Property(tries = 500)
    @Label("TC-PBT-07: GPA is empty only for an empty transcript and otherwise within [0.00, 4.00]")
    void gpaInRange(@ForAll("transcripts") List<CompletedCourse> transcript) {
        Optional<BigDecimal> gpa = calculator.calculate(transcript, catalog);
        assertThat(gpa.isEmpty()).isEqualTo(transcript.isEmpty());
        gpa.ifPresent(g -> assertThat(g).isBetween(BigDecimal.ZERO, new BigDecimal("4.00")));
    }

    @Property(tries = 500)
    @Label("TC-PBT-08: permuting the transcript does not change the GPA")
    void permutationInvariant(@ForAll("transcripts") List<CompletedCourse> transcript, @ForAll Random random) {
        List<CompletedCourse> shuffled = new ArrayList<>(transcript);
        Collections.shuffle(shuffled, random);
        assertThat(calculator.calculate(shuffled, catalog)).isEqualTo(calculator.calculate(transcript, catalog));
    }

    @Provide
    Arbitrary<List<CompletedCourse>> transcripts() {
        return Combinators.combine(
                        Arbitraries.integers().between(0, 5).map(i -> "C" + i),
                        Arbitraries.of(LetterGrade.class),
                        Arbitraries.integers().between(1, 3))
                .as(CompletedCourse::new).list().ofMaxSize(12)
                .uniqueElements(c -> c.courseCode() + "#" + c.attempt());   // valid transcripts only (DV-08, INC-05)
    }
}
