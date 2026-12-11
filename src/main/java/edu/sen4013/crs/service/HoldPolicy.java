package edu.sen4013.crs.service;

import edu.sen4013.crs.domain.HoldType;
import edu.sen4013.crs.domain.Student;

/**
 * BR-05: {@code blocked = F || R || (A && !approval)}. Only active holds count. Holds never block a drop.
 */
public final class HoldPolicy {
    public boolean isBlocked(Student student) {
        boolean financial = student.hasActiveHold(HoldType.FINANCIAL);
        boolean registrar = student.hasActiveHold(HoldType.REGISTRAR);
        boolean advisor = student.hasActiveHold(HoldType.ADVISOR);
        return financial || registrar || (advisor && !student.advisorApproval());
    }
}
