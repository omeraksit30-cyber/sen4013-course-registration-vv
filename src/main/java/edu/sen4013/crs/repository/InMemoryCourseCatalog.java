package edu.sen4013.crs.repository;

import edu.sen4013.crs.domain.Course;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class InMemoryCourseCatalog implements CourseCatalog {
    private final Map<String, Course> courses = new LinkedHashMap<>();

    @Override
    public Optional<Course> findByCode(String code) {
        return Optional.ofNullable(code == null ? null : courses.get(code));
    }

    @Override
    public void add(Course course) {
        courses.put(course.code(), course);
    }

    @Override
    public Collection<Course> findAll() {
        return List.copyOf(courses.values());
    }
}
