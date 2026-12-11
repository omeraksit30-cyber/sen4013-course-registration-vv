package edu.sen4013.crs.demo;

import static edu.sen4013.crs.domain.LetterGrade.AA;
import static edu.sen4013.crs.domain.LetterGrade.BA;
import static edu.sen4013.crs.domain.LetterGrade.BB;
import static edu.sen4013.crs.domain.LetterGrade.CB;
import static edu.sen4013.crs.domain.LetterGrade.CC;
import static edu.sen4013.crs.domain.LetterGrade.DC;
import static edu.sen4013.crs.domain.LetterGrade.DD;
import static edu.sen4013.crs.domain.LetterGrade.FD;
import static edu.sen4013.crs.domain.LetterGrade.FF;
import static java.time.DayOfWeek.FRIDAY;
import static java.time.DayOfWeek.MONDAY;
import static java.time.DayOfWeek.THURSDAY;
import static java.time.DayOfWeek.TUESDAY;
import static java.time.DayOfWeek.WEDNESDAY;

import edu.sen4013.crs.domain.CompletedCourse;
import edu.sen4013.crs.domain.Course;
import edu.sen4013.crs.domain.Hold;
import edu.sen4013.crs.domain.HoldType;
import edu.sen4013.crs.domain.RegistrationPeriod;
import edu.sen4013.crs.domain.Section;
import edu.sen4013.crs.domain.Student;
import edu.sen4013.crs.domain.TimeSlot;
import edu.sen4013.crs.repository.InMemoryCourseCatalog;
import edu.sen4013.crs.repository.InMemorySectionRepository;
import edu.sen4013.crs.repository.InMemoryStudentRepository;
import edu.sen4013.crs.service.RegistrationService;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Set;

/** Seed data for the CLI demo and the acceptance scenarios (spec §6). All people are fictional. */
public final class SampleData {
    public static final ZoneId ZONE = ZoneId.of("Europe/Istanbul");
    public static final LocalDateTime OPEN_AT = LocalDateTime.of(2026, 12, 7, 9, 0);
    public static final LocalDateTime CLOSE_AT = LocalDateTime.of(2026, 12, 18, 17, 0);
    public static final LocalDateTime DROP_DEADLINE = LocalDateTime.of(2026, 12, 25, 17, 0);
    public static final LocalDateTime DEMO_NOW = LocalDateTime.of(2026, 12, 11, 10, 0);

    public static final String AYSE = "S1001";
    public static final String CAN = "S1002";
    public static final String ELIF = "S1003";
    public static final String MERT = "S1004";
    public static final String ZEYNEP = "S1005";
    public static final String DENIZ = "S1006";
    public static final String BURAK = "S1007";
    public static final String SELIN = "S1008";

    public final InMemoryStudentRepository students = new InMemoryStudentRepository();
    public final InMemoryCourseCatalog catalog = new InMemoryCourseCatalog();
    public final InMemorySectionRepository sections = new InMemorySectionRepository();
    public final RegistrationPeriod period = new RegistrationPeriod(OPEN_AT, CLOSE_AT, DROP_DEADLINE);

    public SampleData() {
        catalog.add(new Course("SEN1001", "Introduction to Programming", 4, Set.of(), 1));
        catalog.add(new Course("MATH1001", "Calculus I", 3, Set.of(), 1));
        catalog.add(new Course("PHYS1001", "Physics I", 3, Set.of(), 1));
        catalog.add(new Course("SEN2001", "Data Structures", 4, Set.of("SEN1001"), 2));
        catalog.add(new Course("MATH2001", "Linear Algebra", 3, Set.of("MATH1001"), 2));
        catalog.add(new Course("SEN3005", "Software Engineering", 3, Set.of("SEN2001"), 3));
        catalog.add(new Course("SEN4013", "Software Verification and Validation", 3, Set.of("SEN3005"), 4));
        catalog.add(new Course("SEN4999", "Capstone Seminar", 2, Set.of(), 4));

        sections.save(section("SEN1001-01", "SEN1001", 40, 5, "Dr. Kara",
                TimeSlot.of(TUESDAY, "09:00", "10:50"), TimeSlot.of(THURSDAY, "09:00", "10:50")));
        sections.save(section("MATH1001-01", "MATH1001", 40, 5, "Dr. Ozturk", TimeSlot.of(WEDNESDAY, "13:00", "14:50")));
        sections.save(section("PHYS1001-01", "PHYS1001", 40, 5, "Dr. Celik", TimeSlot.of(THURSDAY, "13:00", "14:50")));
        sections.save(section("SEN2001-01", "SEN2001", 2, 2, "Dr. Aydin",
                TimeSlot.of(MONDAY, "09:00", "10:50"), TimeSlot.of(WEDNESDAY, "09:00", "10:50")));
        sections.save(section("MATH2001-01", "MATH2001", 30, 5, "Dr. Polat", TimeSlot.of(MONDAY, "10:00", "11:50")));
        sections.save(section("MATH2001-02", "MATH2001", 30, 5, "Dr. Polat", TimeSlot.of(TUESDAY, "13:00", "14:50")));
        sections.save(section("SEN3005-01", "SEN3005", 25, 5, "Dr. Yildiz", TimeSlot.of(THURSDAY, "10:00", "12:50")));
        sections.save(section("SEN4013-01", "SEN4013", 1, 1, "Dr. Bodur", TimeSlot.of(FRIDAY, "08:30", "11:20")));
        sections.save(section("SEN4999-01", "SEN4999", 20, 0, "Dr. Erdem", TimeSlot.of(FRIDAY, "13:00", "14:50")));

        // GPA 3.70 -> HONOR (27 cr), 100% scholarship
        students.save(new Student(AYSE, "Ayşe Demir", 4, true, Set.of(), false, List.of(
                CompletedCourse.of("SEN1001", AA), CompletedCourse.of("MATH1001", AA),
                CompletedCourse.of("PHYS1001", BA), CompletedCourse.of("SEN2001", AA),
                CompletedCourse.of("MATH2001", BA), CompletedCourse.of("SEN3005", BB)), 100));
        // GPA (4 + 4.5 + 0) / 10 = 0.85 -> PROBATION (15 cr)
        students.save(new Student(CAN, "Can Yılmaz", 2, true, Set.of(), false, List.of(
                CompletedCourse.of("SEN1001", DD), CompletedCourse.of("MATH1001", DC),
                CompletedCourse.of("PHYS1001", FF)), 0));
        // GPA 3.32 -> HIGH, but an active FINANCIAL hold
        students.save(new Student(ELIF, "Elif Kaya", 4, true, Set.of(Hold.active(HoldType.FINANCIAL)), false, List.of(
                CompletedCourse.of("SEN1001", BA), CompletedCourse.of("MATH1001", BB),
                CompletedCourse.of("PHYS1001", BB), CompletedCourse.of("SEN2001", BA),
                CompletedCourse.of("SEN3005", BA)), 0));
        // GPA 2.65 -> NORMAL; ADVISOR hold overridden by advisor approval; 50% scholarship
        students.save(new Student(MERT, "Mert Şahin", 4, true, Set.of(Hold.active(HoldType.ADVISOR)), true, List.of(
                CompletedCourse.of("SEN1001", BB), CompletedCourse.of("MATH1001", CB),
                CompletedCourse.of("PHYS1001", CC), CompletedCourse.of("SEN2001", BB),
                CompletedCourse.of("SEN3005", CB)), 50));
        // New student: no GPA -> 21 cr; 25% scholarship
        students.save(new Student(ZEYNEP, "Zeynep Arslan", 1, true, Set.of(), false, List.of(), 25));
        // Inactive student
        students.save(new Student(DENIZ, "Deniz Koç", 3, false, Set.of(), false, List.of(
                CompletedCourse.of("SEN1001", CC), CompletedCourse.of("MATH1001", CC)), 0));
        // GPA (14 + 1.5 + 10.5) / 10 = 2.60 -> NORMAL; MATH1001 FD fails the MATH2001 prerequisite
        students.save(new Student(BURAK, "Burak Çelik", 2, true, Set.of(), false, List.of(
                CompletedCourse.of("SEN1001", BA), CompletedCourse.of("MATH1001", FD),
                CompletedCourse.of("PHYS1001", BA)), 0));
        // GPA 2.71 -> NORMAL; eligible for SEN4013
        students.save(new Student(SELIN, "Selin Aydın", 4, true, Set.of(), false, List.of(
                CompletedCourse.of("SEN1001", BB), CompletedCourse.of("MATH1001", BB),
                CompletedCourse.of("PHYS1001", BB), CompletedCourse.of("SEN2001", CB),
                CompletedCourse.of("SEN3005", CC)), 0));
    }

    public static Clock demoClock() {
        return Clock.fixed(DEMO_NOW.atZone(ZONE).toInstant(), ZONE);
    }

    public RegistrationService newService(Clock clock) {
        return new RegistrationService(students, catalog, sections, period, clock);
    }

    private static Section section(String id, String course, int cap, int wl, String instructor, TimeSlot... slots) {
        return new Section(id, course, cap, wl, List.of(slots), instructor);
    }

    /** One step of the scripted demo story. */
    public record Step(String action, String studentId, String sectionId, String note) { }

    /** The scripted demo story (spec §6). */
    public static List<Step> story() {
        return List.of(
                new Step("register", AYSE, "SEN4013-01", "honor student takes the last seat"),
                new Step("register", AYSE, "SEN4999-01", "second course, no conflict"),
                new Step("register", MERT, "SEN4013-01", "advisor hold overridden by approval; section full"),
                new Step("register", SELIN, "SEN4013-01", "section and waitlist are full"),
                new Step("register", ELIF, "SEN4013-01", "financial hold"),
                new Step("register", MERT, "SEN4013-01", "already on the waitlist"),
                new Step("register", AYSE, "SEN3005-01", "course already passed with BB"),
                new Step("register", CAN, "SEN2001-01", "probation student, prerequisite DD passes"),
                new Step("register", CAN, "MATH2001-01", "Monday 10:00 overlaps SEN2001-01"),
                new Step("register", CAN, "MATH2001-02", "other section, no conflict"),
                new Step("register", BURAK, "SEN2001-01", "takes the second seat"),
                new Step("register", BURAK, "MATH2001-02", "MATH1001 grade FD < DD"),
                new Step("register", ZEYNEP, "SEN2001-01", "year 1 < minYear 2"),
                new Step("register", ZEYNEP, "SEN1001-01", "new student"),
                new Step("register", DENIZ, "SEN1001-01", "inactive student"),
                new Step("register", CAN, "PHYS1001-01", "retake of an FF course"),
                new Step("register", CAN, "MATH1001-01", "retake of a DC course (13 cr)"),
                new Step("register", CAN, "SEN1001-01", "13 + 4 = 17 > 15 (probation)"),
                new Step("drop", AYSE, "SEN4013-01", "frees the seat -> automatic promotion"),
                new Step("drop", ELIF, "SEN4013-01", "never registered"));
    }
}
