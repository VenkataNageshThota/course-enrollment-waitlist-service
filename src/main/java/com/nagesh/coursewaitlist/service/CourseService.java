package com.nagesh.coursewaitlist.service;

import java.util.List;

public interface CourseService {
    record Result(String code, String message) {
    }

    record Snapshot(int capacity, List<String> enrolled, List<String> waitlisted) {
    }

    Result enroll(String learner, boolean prerequisiteMet);

    Result drop(String learner);

    Result updateEligibility(String learner, boolean eligible);

    Snapshot snapshot();
}
