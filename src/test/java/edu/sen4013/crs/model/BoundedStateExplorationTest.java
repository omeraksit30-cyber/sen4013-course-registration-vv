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
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * Bounded exhaustive state exploration – lightweight explicit-state "model checking" (spec §8.5 item 3).
 * 3 students, 1 section with capacity 1 and waitlist 1. Alphabet = {register, drop} x 3 students = 6 actions.
 * EVERY action sequence of length 1..6 is executed (6 + 36 + ... + 6^6 = 55,986 sequences, 46,656 of them of
 * length 6). INV-1..INV-7 and agreement with the reference model are checked in every reached state.
 */
@Tag("slow")
class BoundedStateExplorationTest {
    static final int DEPTH = 6;
    static final List<String> STUDENTS = List.of("A", "B", "C");

    private long sequences;
    private long operations;
    private final Set<String> distinctStates = new HashSet<>();

    @Test
    @DisplayName("TC-MBT-23: all action sequences up to depth 6 keep INV-1..7 (bounded exhaustive exploration)")
    void exploreAllSequences() throws IOException {
        explore(new ArrayList<>());
        long expectedSequences = 0;
        for (int d = 1; d <= DEPTH; d++) {
            expectedSequences += (long) Math.pow(6, d);
        }
        assertThat(sequences).isEqualTo(expectedSequences);
        writeStats();
        // Capacity 1 + waitlist 1 with 3 students: reachable abstract states are a small finite set.
        assertThat(distinctStates).hasSizeGreaterThan(10);
    }

    private void explore(List<Integer> prefix) {
        if (prefix.size() == DEPTH) {
            return;
        }
        for (int action = 0; action < 6; action++) {
            prefix.add(action);
            replayAndCheck(prefix);
            explore(prefix);
            prefix.remove(prefix.size() - 1);
        }
    }

    /** Replays the whole sequence on a fresh SUT; checks the last step against the model and the invariants. */
    private void replayAndCheck(List<Integer> sequence) {
        sequences++;
        TestWorld w = TestWorld.world().courseWithSection("TGT", 3, 1, 1);
        STUDENTS.forEach(id -> w.student(aStudent().id(id).build()));
        RegistrationService svc = w.service();
        ReferenceModel model = new ReferenceModel(1, 1);
        Map<String, List<String>> before = null;
        for (int i = 0; i < sequence.size(); i++) {
            int action = sequence.get(i);
            String student = STUDENTS.get(action % 3);
            boolean register = action < 3;
            boolean last = i == sequence.size() - 1;
            if (last) {
                before = InvariantChecker.waitlists(svc, w.sections);
            }
            RegistrationResult actual = register ? svc.register(student, "TGT-01") : svc.drop(student, "TGT-01");
            ReferenceModel.Expected expected = register ? model.register(student) : model.drop(student);
            operations++;
            if (last) {
                assertThat(actual.outcome()).as("sequence %s", sequence).isEqualTo(expected.outcome());
                assertThat(actual.reason()).as("sequence %s", sequence).isEqualTo(expected.reason());
                assertThat(actual.promotedStudentId()).as("sequence %s", sequence).isEqualTo(expected.promoted());
            }
        }
        assertThat(svc.enrolledStudents("TGT-01")).as("sequence %s", sequence).containsExactlyElementsOf(model.enrolled());
        assertThat(svc.waitlist("TGT-01")).as("sequence %s", sequence).containsExactlyElementsOf(model.waitlist());
        InvariantChecker.checkState(svc, w.students, w.sections);
        InvariantChecker.checkFifo(before, InvariantChecker.waitlists(svc, w.sections));
        StringBuilder state = new StringBuilder(svc.enrolledStudents("TGT-01") + "|" + svc.waitlist("TGT-01"));
        for (String s : STUDENTS) {
            state.append('|').append(svc.statusOf(s, "TGT-01").map(Enum::name).orElse("NONE"));
        }
        distinctStates.add(state.toString());
    }

    private void writeStats() throws IOException {
        Path dir = Path.of("target", "mbt");
        Files.createDirectories(dir);
        Files.writeString(dir.resolve("bounded-exploration-stats.properties"),
                "depth=" + DEPTH + "\nactions=6\nsequencesExplored=" + sequences + "\nsequencesOfMaxDepth="
                        + (long) Math.pow(6, DEPTH) + "\noperationsExecuted=" + operations
                        + "\ndistinctStates=" + distinctStates.size() + "\n");
    }
}
