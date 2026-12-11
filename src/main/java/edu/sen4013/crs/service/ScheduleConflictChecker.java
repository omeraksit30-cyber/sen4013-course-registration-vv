package edu.sen4013.crs.service;

import edu.sen4013.crs.domain.Section;
import java.util.List;

/** BR-10: a candidate section must not overlap any section the student is ENROLLED in. */
public final class ScheduleConflictChecker {
    public boolean conflicts(List<Section> enrolledSections, Section candidate) {
        for (Section enrolled : enrolledSections) {
            if (enrolled.overlaps(candidate)) {
                return true;
            }
        }
        return false;
    }
}
