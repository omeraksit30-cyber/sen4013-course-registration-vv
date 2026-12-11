package edu.sen4013.crs.service;

import edu.sen4013.crs.domain.AcademicStanding;
import edu.sen4013.crs.domain.Course;
import edu.sen4013.crs.domain.Enrollment;
import edu.sen4013.crs.domain.EnrollmentStatus;
import edu.sen4013.crs.domain.RegistrationPeriod;
import edu.sen4013.crs.domain.Section;
import edu.sen4013.crs.domain.Student;
import edu.sen4013.crs.repository.CourseCatalog;
import edu.sen4013.crs.repository.SectionRepository;
import edu.sen4013.crs.repository.StudentRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalInt;

/**
 * Facade of the Course Registration System. Implements the register rules BR-01..BR-12 in the exact order of
 * spec §4.2, the drop rules BR-13..BR-16 and automatic waitlist promotion BR-17.
 */
public final class RegistrationService {
    private final StudentRepository students;
    private final CourseCatalog catalog;
    private final SectionRepository sections;
    private final RegistrationPeriod period;
    private final Clock clock;

    private final HoldPolicy holdPolicy = new HoldPolicy();
    private final PrerequisiteChecker prerequisiteChecker = new PrerequisiteChecker();
    private final ScheduleConflictChecker conflictChecker = new ScheduleConflictChecker();
    private final GpaCalculator gpaCalculator = new GpaCalculator();
    private final CreditLimitPolicy creditLimitPolicy = new CreditLimitPolicy();
    private final TuitionCalculator tuitionCalculator = new TuitionCalculator();

    /** Key "studentId|sectionId" -> life cycle of that pair (insertion order is kept). */
    private final Map<String, Enrollment> entries = new LinkedHashMap<>();
    private final Map<String, SectionRoster> rosters = new HashMap<>();

    public RegistrationService(StudentRepository students, CourseCatalog catalog, SectionRepository sections,
                               RegistrationPeriod period, Clock clock) {
        this.students = Objects.requireNonNull(students);
        this.catalog = Objects.requireNonNull(catalog);
        this.sections = Objects.requireNonNull(sections);
        this.period = Objects.requireNonNull(period);
        this.clock = Objects.requireNonNull(clock);
    }

    // ------------------------------------------------------------------ commands

    /** FR-01: register a student for a section. The first failing rule (spec §4.2 order) is returned. */
    public RegistrationResult register(String studentId, String sectionId) {
        Optional<Student> maybeStudent = students.findById(studentId);
        if (maybeStudent.isEmpty()) {                                                         // BR-01
            return RegistrationResult.rejected(RejectionReason.UNKNOWN_STUDENT, "Unknown student " + studentId);
        }
        Optional<Section> maybeSection = sections.findById(sectionId);
        if (maybeSection.isEmpty()) {                                                         // BR-02
            return RegistrationResult.rejected(RejectionReason.UNKNOWN_SECTION, "Unknown section " + sectionId);
        }
        Student student = maybeStudent.get();
        Section section = maybeSection.get();
        Course course = courseOf(section);

        if (!period.isRegistrationOpen(now())) {                                              // BR-03
            return RegistrationResult.rejected(RejectionReason.REGISTRATION_CLOSED, "Registration period is closed");
        }
        if (!student.active()) {                                                              // BR-04
            return RegistrationResult.rejected(RejectionReason.STUDENT_INACTIVE, "Student is not active");
        }
        if (holdPolicy.isBlocked(student)) {                                                  // BR-05
            return RegistrationResult.rejected(RejectionReason.HOLD_ACTIVE, "An active hold blocks registration");
        }
        if (hasActiveEntryForCourse(studentId, course.code())) {                              // BR-06
            return RegistrationResult.rejected(RejectionReason.ALREADY_REGISTERED,
                    "Already enrolled or waitlisted in a section of " + course.code());
        }
        if (prerequisiteChecker.hasAlreadyPassed(student, course.code())) {                   // BR-07
            return RegistrationResult.rejected(RejectionReason.ALREADY_PASSED,
                    course.code() + " was already passed with CC or better");
        }
        if (student.year() < course.minYear()) {                                              // BR-08
            return RegistrationResult.rejected(RejectionReason.CLASS_STANDING_NOT_MET,
                    "Requires year " + course.minYear() + " or higher");
        }
        if (!prerequisiteChecker.meetsPrerequisites(student, course)) {                       // BR-09
            return RegistrationResult.rejected(RejectionReason.PREREQUISITE_NOT_MET,
                    "Prerequisites not met: " + course.prerequisites());
        }
        if (conflictChecker.conflicts(enrolledSectionsOf(studentId), section)) {              // BR-10
            return RegistrationResult.rejected(RejectionReason.TIME_CONFLICT, "Time conflict with an enrolled section");
        }
        int limit = creditLimitOf(student);
        if (enrolledCredits(studentId) + course.credits() > limit) {                          // BR-11
            return RegistrationResult.rejected(RejectionReason.CREDIT_LIMIT_EXCEEDED,
                    "Credit limit " + limit + " would be exceeded");
        }
        SectionRoster roster = rosterOf(sectionId);                                           // BR-12
        if (roster.enrolledCount() < section.capacity()) {
            roster.enroll(studentId);
            record(studentId, sectionId, EnrollmentStatus.ENROLLED, 0);
            return RegistrationResult.enrolled("Enrolled in " + sectionId);
        }
        if (roster.waitlistSize() < section.waitlistCapacity()) {
            int position = roster.addToWaitlist(studentId);
            record(studentId, sectionId, EnrollmentStatus.WAITLISTED, position);
            return RegistrationResult.waitlisted(position, "Waitlisted at position " + position);
        }
        return RegistrationResult.rejected(RejectionReason.SECTION_FULL, "Section and waitlist are full");
    }

    /** FR-02: drop an ENROLLED or WAITLISTED entry. Holds never block a drop. */
    public RegistrationResult drop(String studentId, String sectionId) {
        if (students.findById(studentId).isEmpty()) {                                         // BR-13
            return RegistrationResult.rejected(RejectionReason.UNKNOWN_STUDENT, "Unknown student " + studentId);
        }
        Optional<Section> maybeSection = sections.findById(sectionId);
        if (maybeSection.isEmpty()) {                                                         // BR-14
            return RegistrationResult.rejected(RejectionReason.UNKNOWN_SECTION, "Unknown section " + sectionId);
        }
        if (!period.isDropOpen(now())) {                                                      // BR-15
            return RegistrationResult.rejected(RejectionReason.DROP_PERIOD_CLOSED, "Drop period is closed");
        }
        Enrollment entry = entries.get(key(studentId, sectionId));
        if (entry == null || !entry.status().isActive()) {                                    // BR-16
            return RegistrationResult.rejected(RejectionReason.NOT_REGISTERED,
                    "Not enrolled or waitlisted in " + sectionId);
        }
        Section section = maybeSection.get();
        SectionRoster roster = rosterOf(sectionId);
        Optional<String> promoted = Optional.empty();
        if (entry.status() == EnrollmentStatus.ENROLLED) {
            roster.removeEnrolled(studentId);
            entry.transitionTo(EnrollmentStatus.DROPPED, 0);
            promoted = promoteFromWaitlist(section, roster);                                  // BR-17
        } else {
            roster.removeFromWaitlist(studentId);
            entry.transitionTo(EnrollmentStatus.DROPPED, 0);
        }
        renumberWaitlist(sectionId, roster);
        return RegistrationResult.dropped(promoted, promoted
                .map(id -> "Dropped; " + id + " promoted from the waitlist")
                .orElse("Dropped"));
    }

    /**
     * BR-17: walk the waitlist in FIFO order. Each candidate is re-checked for time conflict (BR-10) and credit
     * limit (BR-11). The first eligible candidate is enrolled; ineligible ones are removed from the waitlist.
     */
    private Optional<String> promoteFromWaitlist(Section section, SectionRoster roster) {
        int credits = courseOf(section).credits();
        while (roster.enrolledCount() < section.capacity() && roster.hasWaitlist()) {
            String candidateId = roster.pollWaitlist();
            Enrollment candidate = entries.get(key(candidateId, section.id()));
            Student student = students.findById(candidateId).orElseThrow();
            boolean conflict = conflictChecker.conflicts(enrolledSectionsOf(candidateId), section);
            boolean overLimit = enrolledCredits(candidateId) + credits > creditLimitOf(student);
            if (!conflict && !overLimit) {
                roster.enroll(candidateId);
                candidate.transitionTo(EnrollmentStatus.ENROLLED, 0);
                return Optional.of(candidateId);
            }
            candidate.transitionTo(EnrollmentStatus.REMOVED_FROM_WAITLIST, 0);
        }
        return Optional.empty();
    }

    // ------------------------------------------------------------------ queries (FR-05, FR-06)

    /** Active (ENROLLED or WAITLISTED) entries of a student, in registration order. */
    public List<Enrollment> enrollmentsOf(String studentId) {
        List<Enrollment> result = new ArrayList<>();
        for (Enrollment entry : entries.values()) {
            if (entry.studentId().equals(studentId) && entry.status().isActive()) {
                result.add(entry);
            }
        }
        return List.copyOf(result);
    }

    /** Status of a (student, section) pair, including DROPPED and REMOVED_FROM_WAITLIST; empty if never registered. */
    public Optional<EnrollmentStatus> statusOf(String studentId, String sectionId) {
        return Optional.ofNullable(entries.get(key(studentId, sectionId))).map(Enrollment::status);
    }

    /** Full status history of a (student, section) pair (for the demo and debugging). */
    public List<EnrollmentStatus> historyOf(String studentId, String sectionId) {
        Enrollment entry = entries.get(key(studentId, sectionId));
        return entry == null ? List.of() : entry.history();
    }

    public int enrolledCredits(String studentId) {
        int total = 0;
        for (Section section : enrolledSectionsOf(studentId)) {
            total += courseOf(section).credits();
        }
        return total;
    }

    public Optional<BigDecimal> gpaOf(String studentId) {
        return gpaCalculator.calculate(requireStudent(studentId).completedCourses(), catalog);
    }

    public AcademicStanding standingOf(String studentId) {
        return creditLimitPolicy.standingFor(gpaOf(studentId));
    }

    public int creditLimitOf(String studentId) {
        return creditLimitOf(requireStudent(studentId));
    }

    public List<String> enrolledStudents(String sectionId) {
        requireSection(sectionId);
        return rosterOf(sectionId).enrolled();
    }

    /** Waitlist of a section in FIFO order (head first). */
    public List<String> waitlist(String sectionId) {
        requireSection(sectionId);
        return rosterOf(sectionId).waitlist();
    }

    public OptionalInt waitlistPosition(String studentId, String sectionId) {
        requireSection(sectionId);
        int position = rosterOf(sectionId).positionOf(studentId);
        return position > 0 ? OptionalInt.of(position) : OptionalInt.empty();
    }

    public BigDecimal tuitionOf(String studentId) {
        Student student = requireStudent(studentId);
        return tuitionCalculator.calculate(enrolledCredits(studentId), student.scholarshipPercent());
    }

    // ------------------------------------------------------------------ helpers

    private int creditLimitOf(Student student) {
        return creditLimitPolicy.limitFor(gpaCalculator.calculate(student.completedCourses(), catalog));
    }

    private List<Section> enrolledSectionsOf(String studentId) {
        List<Section> result = new ArrayList<>();
        for (Enrollment entry : entries.values()) {
            if (entry.studentId().equals(studentId) && entry.status() == EnrollmentStatus.ENROLLED) {
                result.add(requireSection(entry.sectionId()));
            }
        }
        return result;
    }

    private boolean hasActiveEntryForCourse(String studentId, String courseCode) {
        for (Enrollment entry : entries.values()) {
            if (entry.studentId().equals(studentId) && entry.status().isActive()
                    && requireSection(entry.sectionId()).courseCode().equals(courseCode)) {
                return true;
            }
        }
        return false;
    }

    private void record(String studentId, String sectionId, EnrollmentStatus status, int position) {
        Enrollment existing = entries.get(key(studentId, sectionId));
        if (existing == null) {
            entries.put(key(studentId, sectionId), new Enrollment(studentId, sectionId, status, position));
        } else {
            existing.transitionTo(status, position);
        }
    }

    private void renumberWaitlist(String sectionId, SectionRoster roster) {
        List<String> waiting = roster.waitlist();
        for (int i = 0; i < waiting.size(); i++) {
            entries.get(key(waiting.get(i), sectionId)).updateWaitlistPosition(i + 1);
        }
    }

    private Course courseOf(Section section) {
        return catalog.findByCode(section.courseCode()).orElseThrow(() -> new IllegalStateException(
                "section " + section.id() + " refers to unknown course " + section.courseCode()));
    }

    private Student requireStudent(String studentId) {
        return students.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("unknown student " + studentId));
    }

    private Section requireSection(String sectionId) {
        return sections.findById(sectionId)
                .orElseThrow(() -> new IllegalArgumentException("unknown section " + sectionId));
    }

    private SectionRoster rosterOf(String sectionId) {
        return rosters.computeIfAbsent(sectionId, id -> new SectionRoster());
    }

    private LocalDateTime now() {
        return LocalDateTime.now(clock);
    }

    private static String key(String studentId, String sectionId) {
        return studentId + "|" + sectionId;
    }
}
