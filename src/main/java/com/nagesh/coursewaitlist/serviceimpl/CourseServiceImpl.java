package com.nagesh.coursewaitlist.serviceimpl;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import com.nagesh.coursewaitlist.service.CourseService;
import org.springframework.stereotype.Service;

@Service
public class CourseServiceImpl implements CourseService {
    private final int capacity;
    private final Set<String> enrolled = new LinkedHashSet<>();
    private final LinkedHashMap<String, Boolean> waitlisted = new LinkedHashMap<>();

    public CourseServiceImpl() {
        this(2);
    }

    public CourseServiceImpl(int capacity) {
        if (capacity < 1) {
            throw new IllegalArgumentException("capacity must be positive");
        }
        this.capacity = capacity;
    }

    private boolean valid(String learner) {
        return learner != null && !learner.isBlank();
    }

    @Override
    public synchronized Result enroll(String learner, boolean prerequisiteMet) {
        if (!valid(learner)) {
            return new Result("INVALID", "learnerId is required");
        }
        if (enrolled.contains(learner)) {
            return new Result("ALREADY_ENROLLED", "Learner already enrolled");
        }
        if (waitlisted.containsKey(learner)) {
            return new Result("ALREADY_WAITLISTED", "Learner already waitlisted");
        }
        if (!prerequisiteMet) {
            return new Result("INELIGIBLE", "Prerequisite not met");
        }
        if (enrolled.size() < capacity && waitlisted.isEmpty()) {
            enrolled.add(learner);
            return new Result("ENROLLED", "Seat assigned");
        }

        waitlisted.put(learner, true);
        promote();
        return enrolled.contains(learner)
                ? new Result("ENROLLED", "Seat assigned")
                : new Result("WAITLISTED", "Added to FIFO waitlist");
    }

    @Override
    public synchronized Result drop(String learner) {
        if (!valid(learner)) {
            return new Result("INVALID", "learnerId is required");
        }
        if (enrolled.remove(learner)) {
            promote();
            return new Result("DROPPED", "Enrollment removed; eligible learner promoted if available");
        }
        if (waitlisted.remove(learner) != null) {
            return new Result("REMOVED_FROM_WAITLIST", "Waitlist entry removed");
        }
        return new Result("NOT_FOUND", "Learner is neither enrolled nor waitlisted");
    }

    @Override
    public synchronized Result updateEligibility(String learner, boolean eligible) {
        if (!valid(learner)) {
            return new Result("INVALID", "learnerId is required");
        }
        if (!waitlisted.containsKey(learner)) {
            return new Result("NOT_FOUND", "Learner is not waitlisted");
        }

        waitlisted.put(learner, eligible);
        promote();
        return new Result("UPDATED", "Waitlist eligibility updated");
    }

    private void promote() {
        while (enrolled.size() < capacity) {
            String next = null;
            for (var entry : waitlisted.entrySet()) {
                if (entry.getValue()) {
                    next = entry.getKey();
                    break;
                }
            }
            if (next == null) {
                break;
            }
            waitlisted.remove(next);
            enrolled.add(next);
        }
    }

    @Override
    public synchronized Snapshot snapshot() {
        return new Snapshot(capacity, List.copyOf(enrolled), List.copyOf(waitlisted.keySet()));
    }
}
