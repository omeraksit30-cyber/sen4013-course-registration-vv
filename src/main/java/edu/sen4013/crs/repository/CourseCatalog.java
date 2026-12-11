package edu.sen4013.crs.repository;

import edu.sen4013.crs.domain.Course;
import java.util.Collection;
import java.util.Optional;

public interface CourseCatalog {
    Optional<Course> findByCode(String code);

    void add(Course course);

    Collection<Course> findAll();
}
