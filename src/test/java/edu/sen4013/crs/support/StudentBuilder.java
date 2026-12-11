package edu.sen4013.crs.support;

import edu.sen4013.crs.domain.CompletedCourse;
import edu.sen4013.crs.domain.Hold;
import edu.sen4013.crs.domain.HoldType;
import edu.sen4013.crs.domain.LetterGrade;
import edu.sen4013.crs.domain.Student;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Readable student construction: {@code aStudent().year(4).withPassed("SEN1001", BB).build()}. */
public final class StudentBuilder {
    private String id = "S1";
    private String name = "Test Student";
    private int year = 4;
    private boolean active = true;
    private final Set<Hold> holds = new HashSet<>();
    private boolean advisorApproval;
    private final List<CompletedCourse> completed = new ArrayList<>();
    private int scholarship;

    public static StudentBuilder aStudent() {
        return new StudentBuilder();
    }

    public StudentBuilder id(String value) {
        this.id = value;
        this.name = "Student " + value;
        return this;
    }

    public StudentBuilder year(int value) {
        this.year = value;
        return this;
    }

    public StudentBuilder inactive() {
        this.active = false;
        return this;
    }

    public StudentBuilder withHold(HoldType type) {
        holds.add(Hold.active(type));
        return this;
    }

    public StudentBuilder withInactiveHold(HoldType type) {
        holds.add(Hold.inactive(type));
        return this;
    }

    public StudentBuilder advisorApproval() {
        this.advisorApproval = true;
        return this;
    }

    public StudentBuilder withPassed(String courseCode, LetterGrade grade) {
        completed.add(CompletedCourse.of(courseCode, grade));
        return this;
    }

    public StudentBuilder withAttempt(String courseCode, LetterGrade grade, int attempt) {
        completed.add(new CompletedCourse(courseCode, grade, attempt));
        return this;
    }

    public StudentBuilder withTranscript(List<CompletedCourse> courses) {
        completed.addAll(courses);
        return this;
    }

    public StudentBuilder scholarship(int percent) {
        this.scholarship = percent;
        return this;
    }

    public Student build() {
        return new Student(id, name, year, active, holds, advisorApproval, completed, scholarship);
    }
}
