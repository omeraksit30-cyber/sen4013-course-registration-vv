package edu.sen4013.crs.repository;

import edu.sen4013.crs.domain.Student;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class InMemoryStudentRepository implements StudentRepository {
    private final Map<String, Student> students = new LinkedHashMap<>();

    @Override
    public Optional<Student> findById(String id) {
        return Optional.ofNullable(id == null ? null : students.get(id));
    }

    @Override
    public void save(Student student) {
        students.put(student.id(), student);
    }

    @Override
    public Collection<Student> findAll() {
        return List.copyOf(students.values());
    }
}
