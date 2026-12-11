package edu.sen4013.crs.service;

import edu.sen4013.crs.domain.CompletedCourse;
import edu.sen4013.crs.domain.Course;
import edu.sen4013.crs.domain.Student;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** BR-07 (already passed) and BR-09 (prerequisites). Only the latest attempt of a course counts. */
public final class PrerequisiteChecker {

    /** Keeps, for every course code, the attempt with the highest attempt number. */
    public static Map<String, CompletedCourse> latestAttempts(List<CompletedCourse> completed) {
        Student.requireUniqueAttempts(completed);                                    // INC-05
        Map<String, CompletedCourse> latest = new LinkedHashMap<>();
        for (CompletedCourse attempt : completed) {
            CompletedCourse previous = latest.get(attempt.courseCode());
            if (previous == null || attempt.attempt() > previous.attempt()) {
                latest.put(attempt.courseCode(), attempt);
            }
        }
        return latest;
    }

    /** BR-09: every prerequisite's latest attempt is DD or better. */
    public boolean meetsPrerequisites(Student student, Course course) {
        Map<String, CompletedCourse> latest = latestAttempts(student.completedCourses());
        for (String prerequisite : course.prerequisites()) {
            CompletedCourse attempt = latest.get(prerequisite);
            if (attempt == null || !attempt.grade().isPassingForPrerequisite()) {
                return false;
            }
        }
        return true;
    }

    /** BR-07: the latest attempt of this course is CC or better, so it cannot be taken again. */
    public boolean hasAlreadyPassed(Student student, String courseCode) {
        CompletedCourse attempt = latestAttempts(student.completedCourses()).get(courseCode);
        return attempt != null && !attempt.grade().allowsRetake();
    }
}
