package edu.sen4013.crs.service;

import java.util.ArrayList;
import java.util.List;

/** Enrolled list and FIFO waitlist of one section (the "waitlist manager"). */
final class SectionRoster {
    private final List<String> enrolled = new ArrayList<>();
    private final List<String> waitlist = new ArrayList<>();

    int enrolledCount() {
        return enrolled.size();
    }

    int waitlistSize() {
        return waitlist.size();
    }

    void enroll(String studentId) {
        enrolled.add(studentId);
    }

    /** Appends to the end of the waitlist and returns the new 1-based position. */
    int addToWaitlist(String studentId) {
        waitlist.add(studentId);
        return waitlist.size();
    }

    boolean removeEnrolled(String studentId) {
        return enrolled.remove(studentId);
    }

    boolean removeFromWaitlist(String studentId) {
        return waitlist.remove(studentId);
    }

    /** Removes and returns the head of the waitlist (FIFO). */
    String pollWaitlist() {
        return waitlist.remove(0);
    }

    boolean hasWaitlist() {
        return !waitlist.isEmpty();
    }

    int positionOf(String studentId) {
        return waitlist.indexOf(studentId) + 1;
    }

    List<String> enrolled() {
        return List.copyOf(enrolled);
    }

    List<String> waitlist() {
        return List.copyOf(waitlist);
    }
}
