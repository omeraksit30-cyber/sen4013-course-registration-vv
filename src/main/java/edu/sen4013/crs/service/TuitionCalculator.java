package edu.sen4013.crs.service;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** BR-20: term tuition. The service fee is added after the scholarship discount. */
public final class TuitionCalculator {
    public static final BigDecimal PER_CREDIT = new BigDecimal("2500.00");
    public static final BigDecimal FULL_TIME_FLAT = new BigDecimal("28000.00");
    public static final BigDecimal SERVICE_FEE = new BigDecimal("500.00");
    public static final int FULL_TIME_CREDITS = 12;
    private static final BigDecimal HUNDRED = new BigDecimal("100");

    public BigDecimal calculate(int credits, int scholarshipPercent) {
        if (credits < 0) {
            throw new IllegalArgumentException("credits must be >= 0 but was " + credits);
        }
        if (scholarshipPercent < 0 || scholarshipPercent > 100) {
            throw new IllegalArgumentException("scholarshipPercent must be in 0..100 but was " + scholarshipPercent);
        }
        if (credits == 0) {
            return BigDecimal.ZERO.setScale(2);
        }
        BigDecimal base = credits >= FULL_TIME_CREDITS
                ? FULL_TIME_FLAT
                : PER_CREDIT.multiply(BigDecimal.valueOf(credits));
        BigDecimal discounted = base.multiply(BigDecimal.valueOf(100L - scholarshipPercent))
                .divide(HUNDRED, 2, RoundingMode.HALF_UP);
        return discounted.add(SERVICE_FEE).setScale(2, RoundingMode.HALF_UP);
    }
}
