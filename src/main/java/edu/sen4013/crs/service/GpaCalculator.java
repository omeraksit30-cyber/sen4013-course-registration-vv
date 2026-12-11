package edu.sen4013.crs.service;

import edu.sen4013.crs.domain.CompletedCourse;
import edu.sen4013.crs.domain.Course;
import edu.sen4013.crs.domain.Student;
import edu.sen4013.crs.repository.CourseCatalog;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * BR-18: GPA = sum(credits * points) / sum(credits) over the latest attempt of each course,
 * rounded to 2 decimals (HALF_UP). Empty transcript gives {@link Optional#empty()}.
 */
public final class GpaCalculator {

    public Optional<BigDecimal> calculate(List<CompletedCourse> completed, CourseCatalog catalog) {
        Student.requireUniqueAttempts(completed);                                    // INC-05
        Map<String, CompletedCourse> latest = new LinkedHashMap<>();                 // def(latest)
        for (CompletedCourse attempt : completed) {
            CompletedCourse previous = latest.get(attempt.courseCode());             // use(latest)
            if (previous == null || attempt.attempt() > previous.attempt()) {
                latest.put(attempt.courseCode(), attempt);                          // def(latest)
            }
        }
        if (latest.isEmpty()) {                                                      // use(latest)
            return Optional.empty();
        }
        BigDecimal totalPoints = BigDecimal.ZERO;                                    // def(totalPoints)
        int totalCredits = 0;                                                        // def(totalCredits)
        for (CompletedCourse attempt : latest.values()) {                            // use(latest)
            Course course = catalog.findByCode(attempt.courseCode())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "transcript contains a course that is not in the catalog: " + attempt.courseCode()));
            BigDecimal credits = BigDecimal.valueOf(course.credits());
            totalPoints = totalPoints.add(attempt.grade().points().multiply(credits)); // use+def(totalPoints)
            totalCredits += course.credits();                                          // use+def(totalCredits)
        }
        BigDecimal result = totalPoints.divide(BigDecimal.valueOf(totalCredits), 2, RoundingMode.HALF_UP);
        return Optional.of(result);                                                  // use(result)
    }
}
