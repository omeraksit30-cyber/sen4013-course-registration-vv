package edu.sen4013.crs.model;

import static edu.sen4013.crs.support.StudentBuilder.aStudent;
import static org.assertj.core.api.Assertions.assertThat;

import edu.sen4013.crs.service.RegistrationResult;
import edu.sen4013.crs.service.RegistrationService;
import edu.sen4013.crs.support.InvariantChecker;
import edu.sen4013.crs.support.ReferenceModel;
import edu.sen4013.crs.support.TestWorld;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.TreeMap;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Seeded random walks against an independent reference model (spec §8.5 item 2): 4 students, one section with
 * capacity 2 and waitlist 2, no holds/prerequisites/conflicts, enough credit room. 200 walks x 30 steps with
 * fixed seeds 1..200. After every step the SUT result, enrolled list and waitlist must equal the model and
 * INV-1..INV-7 must hold. The seed and step are in every assertion message.
 */
class RandomWalkModelTest {
    static final int WALKS = 200;
    static final int STEPS = 30;
    static final List<String> STUDENTS = List.of("A", "B", "C", "D");

    @Test
    @DisplayName("TC-MBT-22: 200 seeded random walks x 30 steps agree with the reference model and keep INV-1..7")
    void randomWalks() throws IOException {
        Map<String, Integer> outcomeCounts = new TreeMap<>();
        int promotions = 0;
        for (long seed = 1; seed <= WALKS; seed++) {
            Random random = new Random(seed);
            TestWorld w = TestWorld.world().courseWithSection("TGT", 3, 2, 2);
            STUDENTS.forEach(id -> w.student(aStudent().id(id).build()));
            RegistrationService svc = w.service();
            ReferenceModel model = new ReferenceModel(2, 2);
            for (int step = 1; step <= STEPS; step++) {
                String student = STUDENTS.get(random.nextInt(STUDENTS.size()));
                boolean register = random.nextBoolean();
                Map<String, List<String>> before = InvariantChecker.waitlists(svc, w.sections);
                RegistrationResult actual = register ? svc.register(student, "TGT-01") : svc.drop(student, "TGT-01");
                ReferenceModel.Expected expected = register ? model.register(student) : model.drop(student);
                String where = "seed=" + seed + " step=" + step + " " + (register ? "register " : "drop ") + student;

                assertThat(actual.outcome()).as(where).isEqualTo(expected.outcome());
                assertThat(actual.reason()).as(where).isEqualTo(expected.reason());
                assertThat(actual.waitlistPosition()).as(where).isEqualTo(expected.waitlistPosition());
                assertThat(actual.promotedStudentId()).as(where).isEqualTo(expected.promoted());
                assertThat(svc.enrolledStudents("TGT-01")).as(where).containsExactlyElementsOf(model.enrolled());
                assertThat(svc.waitlist("TGT-01")).as(where).containsExactlyElementsOf(model.waitlist());
                InvariantChecker.checkState(svc, w.students, w.sections);
                InvariantChecker.checkFifo(before, InvariantChecker.waitlists(svc, w.sections));

                String key = actual.isRejected() ? actual.reason().name() : actual.outcome().name();
                outcomeCounts.merge(key, 1, Integer::sum);
                if (actual.promotedStudentId().isPresent()) {
                    promotions++;
                }
            }
        }
        writeStats(outcomeCounts, promotions);
        // 4 students and 2 + 2 places: SECTION_FULL is unreachable in this configuration (INC-03); it is covered by
        // BoundedStateExplorationTest (3 students, 1 + 1 places) and the BVA/state-machine tests.
        assertThat(outcomeCounts).containsKeys("ENROLLED", "WAITLISTED", "DROPPED", "ALREADY_REGISTERED",
                "NOT_REGISTERED").doesNotContainKey("SECTION_FULL");
        assertThat(promotions).isPositive();
    }

    private static void writeStats(Map<String, Integer> counts, int promotions) throws IOException {
        Path dir = Path.of("target", "mbt");
        Files.createDirectories(dir);
        StringBuilder sb = new StringBuilder();
        sb.append("walks=").append(WALKS).append('\n').append("stepsPerWalk=").append(STEPS).append('\n')
                .append("totalSteps=").append(WALKS * STEPS).append('\n').append("promotions=").append(promotions)
                .append('\n');
        counts.forEach((k, v) -> sb.append("outcome.").append(k).append('=').append(v).append('\n'));
        Files.writeString(dir.resolve("random-walk-stats.properties"), sb.toString());
    }
}
