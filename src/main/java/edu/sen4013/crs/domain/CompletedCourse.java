package edu.sen4013.crs.domain;

import java.util.Objects;

/** One attempt of a completed course. A higher attempt number is more recent (spec §3.3). */
public record CompletedCourse(String courseCode, LetterGrade grade, int attempt) {
    public CompletedCourse {
        if (courseCode == null || courseCode.isBlank()) {
            throw new IllegalArgumentException("courseCode must not be blank");
        }
        Objects.requireNonNull(grade, "grade must not be null");
        if (attempt < 1) {
            throw new IllegalArgumentException("attempt must be >= 1 but was " + attempt);
        }
    }

    public static CompletedCourse of(String courseCode, LetterGrade grade) {
        return new CompletedCourse(courseCode, grade, 1);
    }
}
