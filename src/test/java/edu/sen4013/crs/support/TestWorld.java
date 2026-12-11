package edu.sen4013.crs.support;

import edu.sen4013.crs.domain.CompletedCourse;
import edu.sen4013.crs.domain.Course;
import edu.sen4013.crs.domain.LetterGrade;
import edu.sen4013.crs.domain.RegistrationPeriod;
import edu.sen4013.crs.domain.Section;
import edu.sen4013.crs.domain.Student;
import edu.sen4013.crs.domain.TimeSlot;
import edu.sen4013.crs.repository.InMemoryCourseCatalog;
import edu.sen4013.crs.repository.InMemorySectionRepository;
import edu.sen4013.crs.repository.InMemoryStudentRepository;
import edu.sen4013.crs.service.RegistrationService;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** A small, fully controlled world (repositories + period + mutable clock) for one test. */
public final class TestWorld {
    public final InMemoryStudentRepository students = new InMemoryStudentRepository();
    public final InMemoryCourseCatalog catalog = new InMemoryCourseCatalog();
    public final InMemorySectionRepository sections = new InMemorySectionRepository();
    public final RegistrationPeriod period =
            new RegistrationPeriod(FixedClocks.OPEN_AT, FixedClocks.CLOSE_AT, FixedClocks.DROP_DEADLINE);
    public final MutableClock clock = new MutableClock(FixedClocks.MID);
    private RegistrationService service;
    private int fillerCounter;
    private int slotCounter;

    public static TestWorld world() {
        return new TestWorld();
    }

    public TestWorld course(String code, int credits) {
        return course(code, credits, 1);
    }

    public TestWorld course(String code, int credits, int minYear, String... prerequisites) {
        catalog.add(new Course(code, code + " title", credits, Set.of(prerequisites), minYear));
        return this;
    }

    public TestWorld section(String id, String courseCode, int capacity, int waitlistCapacity, TimeSlot... slots) {
        sections.save(new Section(id, courseCode, capacity, waitlistCapacity, List.of(slots), "Instructor"));
        return this;
    }

    /** Course + one section with a fresh, non-overlapping time slot. Section id = code + "-01". */
    public TestWorld courseWithSection(String code, int credits, int capacity, int waitlistCapacity) {
        course(code, credits);
        return section(code + "-01", code, capacity, waitlistCapacity, nextFreeSlot());
    }

    /** Distinct one-hour Saturday/Sunday slots that never overlap each other or weekday slots. */
    public TimeSlot nextFreeSlot() {
        int index = slotCounter++;
        DayOfWeek day = index % 2 == 0 ? DayOfWeek.SATURDAY : DayOfWeek.SUNDAY;
        LocalTime start = LocalTime.of(0, 0).plusMinutes(70L * (index / 2));
        return new TimeSlot(day, start, start.plusMinutes(60));
    }

    public TestWorld student(Student student) {
        students.save(student);
        return this;
    }

    public TestWorld at(LocalDateTime time) {
        clock.set(time);
        return this;
    }

    public RegistrationService service() {
        if (service == null) {
            service = new RegistrationService(students, catalog, sections, period, clock);
        }
        return service;
    }

    /**
     * Adds filler courses to the catalog and returns a transcript with {@code majorCredits} credits of
     * {@code major} and {@code minorCredits} credits of {@code minor}. Used to build exact GPA values.
     */
    public List<CompletedCourse> transcript(LetterGrade major, int majorCredits, LetterGrade minor, int minorCredits) {
        List<CompletedCourse> result = new ArrayList<>();
        addFiller(result, major, majorCredits);
        addFiller(result, minor, minorCredits);
        return result;
    }

    public List<CompletedCourse> transcript(LetterGrade grade, int credits) {
        return transcript(grade, credits, grade, 0);
    }

    /**
     * Enrolls the student (through the SUT, at the current clock) in new non-overlapping "load" courses that add up
     * to {@code credits}. Fails fast if any of those set-up registrations is not ENROLLED.
     */
    public List<String> enrollLoad(String studentId, int credits) {
        List<String> sectionIds = new ArrayList<>();
        int remaining = credits;
        while (remaining > 0) {
            int chunk = Math.min(8, remaining);
            String code = "LOAD" + (++fillerCounter);
            courseWithSection(code, chunk, 50, 0);
            var result = service().register(studentId, code + "-01");
            if (result.outcome() != edu.sen4013.crs.service.Outcome.ENROLLED) {
                throw new IllegalStateException("set-up registration failed: " + result);
            }
            sectionIds.add(code + "-01");
            remaining -= chunk;
        }
        return sectionIds;
    }

    private void addFiller(List<CompletedCourse> into, LetterGrade grade, int credits) {
        int remaining = credits;
        while (remaining > 0) {
            int chunk = Math.min(8, remaining);
            String code = "FILL" + (++fillerCounter);
            catalog.add(new Course(code, "Filler", chunk, Set.of(), 1));
            into.add(CompletedCourse.of(code, grade));
            remaining -= chunk;
        }
    }
}
