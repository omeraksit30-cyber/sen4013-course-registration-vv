package edu.sen4013.crs.property;

import static edu.sen4013.crs.support.StudentBuilder.aStudent;

import edu.sen4013.crs.domain.LetterGrade;
import edu.sen4013.crs.domain.TimeSlot;
import edu.sen4013.crs.support.TestWorld;
import java.time.DayOfWeek;
import java.util.List;
import net.jqwik.api.Arbitraries;
import net.jqwik.api.Arbitrary;
import net.jqwik.api.Combinators;

/** Generators of small random worlds and operation sequences for the jqwik properties. */
final class SmallWorlds {
    /** Slot 0 overlaps 1; 1 overlaps 3; 0 and 3 only touch; 2 is on another day. */
    static final List<TimeSlot> SLOTS = List.of(
            TimeSlot.of(DayOfWeek.MONDAY, "09:00", "10:50"),
            TimeSlot.of(DayOfWeek.MONDAY, "10:00", "11:50"),
            TimeSlot.of(DayOfWeek.TUESDAY, "09:00", "10:50"),
            TimeSlot.of(DayOfWeek.MONDAY, "10:50", "12:00"));

    record SectionSpec(int capacity, int waitlist, int credits, int slot, int course) { }

    record Op(boolean register, int student, int section) { }

    /** Standing 0 = new student (21), 1 = probation (15), 2 = normal (21), 3 = high (24), 4 = honor (27). */
    record WorldSpec(List<SectionSpec> sections, List<Integer> standings) {
        TestWorld build() {
            TestWorld w = TestWorld.world();
            for (int i = 0; i < sections.size(); i++) {
                SectionSpec s = sections.get(i);
                w.course("C" + s.course(), s.credits());
                w.section(sectionId(i), "C" + s.course(), s.capacity(), s.waitlist(), SLOTS.get(s.slot()));
            }
            for (int i = 0; i < standings.size(); i++) {
                int standing = standings.get(i);
                var transcript = standing == 0 ? List.<edu.sen4013.crs.domain.CompletedCourse>of()
                        : w.transcript(GRADES.get(standing), 10);
                w.student(aStudent().id(studentId(i)).withTranscript(transcript).build());
            }
            return w;
        }
    }

    static final List<LetterGrade> GRADES = List.of(LetterGrade.AA, LetterGrade.DD, LetterGrade.CC,
            LetterGrade.BB, LetterGrade.AA);

    static String sectionId(int i) {
        return "SEC" + i;
    }

    static String studentId(int i) {
        return "P" + i;
    }

    static Arbitrary<WorldSpec> worlds() {
        Arbitrary<SectionSpec> section = Combinators.combine(
                Arbitraries.integers().between(1, 2), Arbitraries.integers().between(0, 2),
                Arbitraries.integers().between(1, 8), Arbitraries.integers().between(0, SLOTS.size() - 1),
                Arbitraries.integers().between(0, 2)).as(SectionSpec::new);
        return Combinators.combine(section.list().ofMinSize(2).ofMaxSize(4),
                Arbitraries.integers().between(0, 4).list().ofMinSize(2).ofMaxSize(4)).as(WorldSpec::new);
    }

    static Arbitrary<List<Op>> operations() {
        return Combinators.combine(Arbitraries.of(true, false), Arbitraries.integers().between(0, 3),
                Arbitraries.integers().between(0, 3)).as(Op::new).list().ofMinSize(1).ofMaxSize(40);
    }

    private SmallWorlds() { }
}
