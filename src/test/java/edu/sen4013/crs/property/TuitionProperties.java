package edu.sen4013.crs.property;

import static org.assertj.core.api.Assertions.assertThat;

import edu.sen4013.crs.service.TuitionCalculator;
import java.math.BigDecimal;
import net.jqwik.api.ForAll;
import net.jqwik.api.Label;
import net.jqwik.api.Property;
import net.jqwik.api.constraints.IntRange;

/** Properties of the tuition function (spec §8.7). */
class TuitionProperties {
    private final TuitionCalculator calculator = new TuitionCalculator();

    @Property(tries = 500)
    @Label("TC-PBT-05: tuition is monotonic in credits for a fixed scholarship")
    void monotonic(@ForAll @IntRange(min = 0, max = 30) int a, @ForAll @IntRange(min = 0, max = 30) int b,
                   @ForAll @IntRange(min = 0, max = 100) int scholarship) {
        int low = Math.min(a, b);
        int high = Math.max(a, b);
        assertThat(calculator.calculate(low, scholarship))
                .isLessThanOrEqualTo(calculator.calculate(high, scholarship));
    }

    @Property(tries = 500)
    @Label("TC-PBT-06: tuition is >= 500.00 when credits > 0, never negative, never above 28,500.00")
    void bounds(@ForAll @IntRange(min = 0, max = 30) int credits, @ForAll @IntRange(min = 0, max = 100) int scholarship) {
        BigDecimal total = calculator.calculate(credits, scholarship);
        assertThat(total).isGreaterThanOrEqualTo(BigDecimal.ZERO).isLessThanOrEqualTo(new BigDecimal("28500.00"));
        if (credits > 0) {
            assertThat(total).isGreaterThanOrEqualTo(new BigDecimal("500.00"));
        }
        assertThat(total.scale()).isEqualTo(2);
    }
}
