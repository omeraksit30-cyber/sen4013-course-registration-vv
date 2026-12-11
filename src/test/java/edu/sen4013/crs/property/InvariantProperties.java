package edu.sen4013.crs.property;

import edu.sen4013.crs.service.RegistrationService;
import edu.sen4013.crs.support.InvariantChecker;
import edu.sen4013.crs.support.TestWorld;
import java.util.List;
import java.util.Map;
import net.jqwik.api.Arbitrary;
import net.jqwik.api.ForAll;
import net.jqwik.api.Label;
import net.jqwik.api.Property;
import net.jqwik.api.Provide;
import net.jqwik.api.Tag;

/** Stateful property: random register/drop sequences on random small worlds keep INV-1..INV-7 (spec §8.7). */
@Tag("slow")
class InvariantProperties {

    @Property(tries = 200)
    @Label("TC-PBT-01: random register/drop sequences on generated worlds always keep INV-1..INV-7")
    void invariantsAlwaysHold(@ForAll("worlds") SmallWorlds.WorldSpec spec,
                              @ForAll("operations") List<SmallWorlds.Op> ops) {
        TestWorld w = spec.build();
        RegistrationService svc = w.service();
        for (SmallWorlds.Op op : ops) {
            String student = SmallWorlds.studentId(op.student() % spec.standings().size());
            String section = SmallWorlds.sectionId(op.section() % spec.sections().size());
            Map<String, List<String>> before = InvariantChecker.waitlists(svc, w.sections);
            if (op.register()) {
                svc.register(student, section);
            } else {
                svc.drop(student, section);
            }
            InvariantChecker.checkState(svc, w.students, w.sections);
            InvariantChecker.checkFifo(before, InvariantChecker.waitlists(svc, w.sections));
        }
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
