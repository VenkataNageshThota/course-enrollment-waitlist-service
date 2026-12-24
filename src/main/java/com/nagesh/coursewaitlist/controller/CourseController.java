package com.nagesh.coursewaitlist.controller;

import com.nagesh.coursewaitlist.service.CourseService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/course")
public class CourseController {
    private final CourseService service;

    public CourseController(CourseService service) {
        this.service = service;
    }

    public record EnrollmentRequest(String learnerId, Boolean prerequisiteMet) {
    }

    public record EligibilityRequest(Boolean eligible) {
    }

    @PostMapping("/enroll")
    public CourseService.Result enroll(@RequestBody EnrollmentRequest request) {
        if (request == null || request.prerequisiteMet() == null) {
            return new CourseService.Result("INVALID", "prerequisiteMet is required");
        }
        return service.enroll(request.learnerId(), request.prerequisiteMet());
    }

    @DeleteMapping("/learners/{learnerId}")
    public CourseService.Result drop(@PathVariable String learnerId) {
        return service.drop(learnerId);
    }

    @PatchMapping("/waitlist/{learnerId}/eligibility")
    public CourseService.Result eligibility(@PathVariable String learnerId,
                                           @RequestBody EligibilityRequest request) {
        if (request == null || request.eligible() == null) {
            return new CourseService.Result("INVALID", "eligible is required");
        }
        return service.updateEligibility(learnerId, request.eligible());
    }

    @GetMapping
    public CourseService.Snapshot status() {
        return service.snapshot();
    }
}
