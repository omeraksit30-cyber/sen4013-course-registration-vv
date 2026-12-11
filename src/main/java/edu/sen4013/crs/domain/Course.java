package edu.sen4013.crs.domain;

import java.util.Set;

/** A catalog course (spec §3.4). All prerequisites are required (AND semantics). */
public record Course(String code, String title, int credits, Set<String> prerequisites, int minYear) {
    public Course {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("course code must not be blank");
        }
        if (title == null) {
            title = code;
        }
        if (credits < 1 || credits > 8) {
            throw new IllegalArgumentException("credits must be in 1..8 but was " + credits);
        }
        prerequisites = prerequisites == null ? Set.of() : Set.copyOf(prerequisites);
        if (minYear < 1 || minYear > 4) {
            throw new IllegalArgumentException("minYear must be in 1..4 but was " + minYear);
        }
    }

    public Course(String code, String title, int credits) {
        this(code, title, credits, Set.of(), 1);
    }
}
