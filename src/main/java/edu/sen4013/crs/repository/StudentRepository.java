package edu.sen4013.crs.repository;

import edu.sen4013.crs.domain.Student;
import java.util.Collection;
import java.util.Optional;

public interface StudentRepository {
    Optional<Student> findById(String id);

    /** Inserts or replaces the student with the same id. */
    void save(Student student);

    Collection<Student> findAll();
}
