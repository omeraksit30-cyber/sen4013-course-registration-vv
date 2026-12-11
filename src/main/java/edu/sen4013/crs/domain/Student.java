package edu.sen4013.crs.domain;

import java.util.List;
import java.util.Set;

/** A student (spec §3.2). Immutable: a changed student is saved again in the repository. */
public record Student(String id, String fullName, int year, boolean active, Set<Hold> holds,
                      boolean advisorApproval, List<CompletedCourse> completedCourses, int scholarshipPercent) {
    public Student {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("student id must not be blank");
        }
        if (fullName == null) {
            fullName = id;
        }
        if (year < 1 || year > 4) {
            throw new IllegalArgumentException("year must be in 1..4 but was " + year);
        }
        holds = holds == null ? Set.of() : Set.copyOf(holds);
        completedCourses = completedCourses == null ? List.of() : List.copyOf(completedCourses);
        requireUniqueAttempts(completedCourses);
        if (scholarshipPercent < 0 || scholarshipPercent > 100) {
            throw new IllegalArgumentException("scholarshipPercent must be in 0..100 but was " + scholarshipPercent);
        }
    }

    /**
     * DV-08 (INC-05): two records of the same course with the same attempt number are ambiguous – "the highest
     * attempt counts" cannot choose between them – so they are rejected.
     */
    public static void requireUniqueAttempts(List<CompletedCourse> courses) {
        java.util.Set<String> seen = new java.util.HashSet<>();
        for (CompletedCourse c : courses) {
            if (!seen.add(c.courseCode() + "#" + c.attempt())) {
                throw new IllegalArgumentException(
                        "duplicate attempt " + c.attempt() + " for course " + c.courseCode());
            }
        }
    }

    /** True if the student has at least one <em>active</em> hold of the given type. */
    public boolean hasActiveHold(HoldType type) {
        for (Hold hold : holds) {
            if (hold.type() == type && hold.active()) {
                return true;
            }
        }
        return false;
    }

    public Student withHolds(Set<Hold> newHolds) {
        return new Student(id, fullName, year, active, newHolds, advisorApproval, completedCourses, scholarshipPercent);
    }

    public Student withAdvisorApproval(boolean approval) {
        return new Student(id, fullName, year, active, holds, approval, completedCourses, scholarshipPercent);
    }

    public Student withActive(boolean isActive) {
        return new Student(id, fullName, year, isActive, holds, advisorApproval, completedCourses, scholarshipPercent);
    }
}
