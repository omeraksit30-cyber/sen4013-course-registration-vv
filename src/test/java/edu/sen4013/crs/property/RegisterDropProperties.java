package edu.sen4013.crs.property;

import static org.assertj.core.api.Assertions.assertThat;

import edu.sen4013.crs.domain.Enrollment;
import edu.sen4013.crs.domain.Section;
import edu.sen4013.crs.service.RegistrationResult;
import edu.sen4013.crs.service.RegistrationService;
import edu.sen4013.crs.support.TestWorld;
import java.util.ArrayList;
import java.util.List;
import net.jqwik.api.Arbitrary;
import net.jqwik.api.Assume;
import net.jqwik.api.ForAll;
import net.jqwik.api.Label;
import net.jqwik.api.Property;
import net.jqwik.api.Provide;
import net.jqwik.api.constraints.IntRange;

/** Register immediately followed by drop leaves every other student's state unchanged (spec §8.7). */
class RegisterDropProperties {

    @Property(tries = 200)
    @Label("TC-PBT-02: register then drop (inside the window) does not change other students' state")
    void registerThenDropIsInvisibleToOthers(@ForAll("worlds") SmallWorlds.WorldSpec spec,
                                             @ForAll("operations") List<SmallWorlds.Op> history,
                                             @ForAll @IntRange(min = 0, max = 3) int who,
                                             @ForAll @IntRange(min = 0, max = 3) int where) {
        TestWorld w = spec.build();
        RegistrationService svc = w.service();
        for (SmallWorlds.Op op : history) {
            String s = SmallWorlds.studentId(op.student() % spec.standings().size());
            String sec = SmallWorlds.sectionId(op.section() % spec.sections().size());
            if (op.register()) {
                svc.register(s, sec);
            } else {
                svc.drop(s, sec);
            }
        }
        String x = SmallWorlds.studentId(who % spec.standings().size());
        String target = SmallWorlds.sectionId(where % spec.sections().size());
        String course = w.sections.findById(target).orElseThrow().courseCode();
        // Precondition: x has no active entry in the target course (otherwise "register" would not add anything).
        Assume.that(svc.enrollmentsOf(x).stream()
                .noneMatch(e -> w.sections.findById(e.sectionId()).orElseThrow().courseCode().equals(course)));

        List<String> before = snapshotWithout(x, w, svc);
        RegistrationResult r = svc.register(x, target);
        if (!r.isRejected()) {
            svc.drop(x, target);
        }
        assertThat(snapshotWithout(x, w, svc)).isEqualTo(before);
    }

    private static List<String> snapshotWithout(String x, TestWorld w, RegistrationService svc) {
        List<String> snapshot = new ArrayList<>();
        for (Section section : w.sections.findAll()) {
            snapshot.add(section.id() + " E" + svc.enrolledStudents(section.id()) + " W" + svc.waitlist(section.id()));
        }
        for (var student : w.students.findAll()) {
            if (!student.id().equals(x)) {
                for (Enrollment e : svc.enrollmentsOf(student.id())) {
                    snapshot.add(e.toString());
                }
                snapshot.add(student.id() + " credits=" + svc.enrolledCredits(student.id()));
            }
        }
        return snapshot;
    }

    @Provide
    Arbitrary<SmallWorlds.WorldSpec> worlds() {
        return SmallWorlds.worlds();
    }

    @Provide
    Arbitrary<List<SmallWorlds.Op>> operations() {
        return SmallWorlds.operations();
    }
}
