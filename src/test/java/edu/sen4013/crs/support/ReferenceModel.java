package edu.sen4013.crs.support;

import edu.sen4013.crs.service.Outcome;
import edu.sen4013.crs.service.RejectionReason;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Independent reference model of ONE section for model-based testing: two FIFO lists and the capacity rules only
 * (no holds, prerequisites, conflicts or credit limits – the test configuration makes those irrelevant).
 */
public final class ReferenceModel {
    private final int capacity;
    private final int waitlistCapacity;
    private final List<String> enrolled = new ArrayList<>();
    private final List<String> waitlist = new ArrayList<>();

    public ReferenceModel(int capacity, int waitlistCapacity) {
        this.capacity = capacity;
        this.waitlistCapacity = waitlistCapacity;
    }

    /** Expected result of one operation. */
    public record Expected(Outcome outcome, RejectionReason reason, int waitlistPosition, Optional<String> promoted) { }

    public Expected register(String student) {
        if (enrolled.contains(student) || waitlist.contains(student)) {
            return new Expected(Outcome.REJECTED, RejectionReason.ALREADY_REGISTERED, 0, Optional.empty());
        }
        if (enrolled.size() < capacity) {
            enrolled.add(student);
            return new Expected(Outcome.ENROLLED, null, 0, Optional.empty());
        }
        if (waitlist.size() < waitlistCapacity) {
            waitlist.add(student);
            return new Expected(Outcome.WAITLISTED, null, waitlist.size(), Optional.empty());
        }
        return new Expected(Outcome.REJECTED, RejectionReason.SECTION_FULL, 0, Optional.empty());
    }

    public Expected drop(String student) {
        if (enrolled.remove(student)) {
            Optional<String> promoted = Optional.empty();
            if (!waitlist.isEmpty()) {
                String head = waitlist.remove(0);
                enrolled.add(head);
                promoted = Optional.of(head);
            }
            return new Expected(Outcome.DROPPED, null, 0, promoted);
        }
        if (waitlist.remove(student)) {
            return new Expected(Outcome.DROPPED, null, 0, Optional.empty());
        }
        return new Expected(Outcome.REJECTED, RejectionReason.NOT_REGISTERED, 0, Optional.empty());
    }

    public List<String> enrolled() {
        return List.copyOf(enrolled);
    }

    public List<String> waitlist() {
        return List.copyOf(waitlist);
    }
}
