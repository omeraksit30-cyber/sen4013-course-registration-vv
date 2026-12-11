package edu.sen4013.crs.support;

import static org.assertj.core.api.Assertions.assertThat;

import edu.sen4013.crs.domain.Enrollment;
import edu.sen4013.crs.domain.EnrollmentStatus;
import edu.sen4013.crs.domain.Section;
import edu.sen4013.crs.domain.Student;
import edu.sen4013.crs.repository.SectionRepository;
import edu.sen4013.crs.repository.StudentRepository;
import edu.sen4013.crs.service.RegistrationService;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Checks the system invariants INV-1..INV-7 (spec §4.8) through the public API only. */
public final class InvariantChecker {
    private InvariantChecker() { }

    /** INV-1..INV-6 plus roster/enrollment consistency. */
    public static void checkState(RegistrationService service, StudentRepository students, SectionRepository sections) {
        for (Section section : sections.findAll()) {
            List<String> enrolled = service.enrolledStudents(section.id());
            List<String> waitlist = service.waitlist(section.id());
            assertThat(enrolled.size()).as("INV-1 enrolled <= capacity in %s", section.id())
                    .isLessThanOrEqualTo(section.capacity());
            assertThat(waitlist.size()).as("INV-2 waitlist <= waitlistCapacity in %s", section.id())
                    .isLessThanOrEqualTo(section.waitlistCapacity());
            if (!waitlist.isEmpty()) {
                assertThat(enrolled).as("INV-4 waitlist non-empty => section full (%s)", section.id())
                        .hasSize(section.capacity());
            }
            assertThat(new HashSet<>(enrolled)).as("no student twice in %s", section.id()).hasSize(enrolled.size());
            assertThat(enrolled).as("enrolled and waitlist are disjoint in %s", section.id())
                    .doesNotContainAnyElementsOf(waitlist);
            for (int i = 0; i < waitlist.size(); i++) {
                assertThat(service.waitlistPosition(waitlist.get(i), section.id())).hasValue(i + 1);
            }
        }
        for (Student student : students.findAll()) {
            List<Enrollment> active = service.enrollmentsOf(student.id());
            Set<String> courses = new HashSet<>();
            List<Section> enrolledSections = new ArrayList<>();
            int credits = 0;
            for (Enrollment e : active) {
                Section section = sections.findById(e.sectionId()).orElseThrow();
                assertThat(courses.add(section.courseCode()))
                        .as("INV-3 one active entry per course for %s (%s)", student.id(), section.courseCode()).isTrue();
                if (e.status() == EnrollmentStatus.ENROLLED) {
                    assertThat(service.enrolledStudents(section.id())).contains(student.id());
                    enrolledSections.add(section);
                } else {
                    assertThat(service.waitlist(section.id())).contains(student.id());
                }
            }
            for (int i = 0; i < enrolledSections.size(); i++) {
                for (int j = i + 1; j < enrolledSections.size(); j++) {
                    assertThat(enrolledSections.get(i).overlaps(enrolledSections.get(j)))
                            .as("INV-5 no overlap for %s: %s vs %s", student.id(),
                                    enrolledSections.get(i).id(), enrolledSections.get(j).id()).isFalse();
                }
            }
            credits = service.enrolledCredits(student.id());
            assertThat(credits).as("INV-6 credits <= limit for %s", student.id())
                    .isLessThanOrEqualTo(service.creditLimitOf(student.id()));
        }
    }

    public static Map<String, List<String>> waitlists(RegistrationService service, SectionRepository sections) {
        Map<String, List<String>> result = new LinkedHashMap<>();
        for (Section section : sections.findAll()) {
            result.put(section.id(), service.waitlist(section.id()));
        }
        return result;
    }

    /** INV-7: after = (before without removed entries, same relative order) followed by newly appended entries. */
    public static void checkFifo(Map<String, List<String>> before, Map<String, List<String>> after) {
        for (Map.Entry<String, List<String>> entry : after.entrySet()) {
            List<String> old = before.getOrDefault(entry.getKey(), List.of());
            List<String> now = entry.getValue();
            List<String> kept = new ArrayList<>();
            for (String id : old) {
                if (now.contains(id)) {
                    kept.add(id);
                }
            }
            assertThat(now.subList(0, kept.size())).as("INV-7 FIFO order kept in %s", entry.getKey())
                    .containsExactlyElementsOf(kept);
            assertThat(now.subList(kept.size(), now.size())).as("INV-7 new entries are appended in %s", entry.getKey())
                    .doesNotContainAnyElementsOf(old);
        }
    }
}
