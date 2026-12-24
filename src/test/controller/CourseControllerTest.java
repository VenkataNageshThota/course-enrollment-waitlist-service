package com.nagesh.coursewaitlist.controller;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import com.nagesh.coursewaitlist.service.CourseService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class CourseControllerTest {
    private CourseService service;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        service = Mockito.mock(CourseService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new CourseController(service)).build();
    }

    @Test
    void enrollReturnsResultAndCallsService() throws Exception {
        when(service.enroll("A", true))
                .thenReturn(new CourseService.Result("ENROLLED", "Seat assigned"));

        mockMvc.perform(post("/api/course/enroll")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"learnerId\":\"A\",\"prerequisiteMet\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("ENROLLED"))
                .andExpect(jsonPath("$.message").value("Seat assigned"));

        verify(service).enroll(eq("A"), eq(true));
    }

    @Test
    void enrollRejectsMissingPrerequisite() throws Exception {
        mockMvc.perform(post("/api/course/enroll")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"learnerId\":\"A\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("INVALID"))
                .andExpect(jsonPath("$.message").value("prerequisiteMet is required"));
    }

    @Test
    void dropReturnsResultAndCallsService() throws Exception {
        when(service.drop("A"))
                .thenReturn(new CourseService.Result("DROPPED", "Enrollment removed"));

        mockMvc.perform(delete("/api/course/learners/A"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("DROPPED"))
                .andExpect(jsonPath("$.message").value("Enrollment removed"));

        verify(service).drop("A");
    }

    @Test
    void eligibilityUpdateReturnsResultAndCallsService() throws Exception {
        when(service.updateEligibility("B", false))
                .thenReturn(new CourseService.Result("UPDATED", "Waitlist eligibility updated"));

        mockMvc.perform(patch("/api/course/waitlist/B/eligibility")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"eligible\":false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("UPDATED"))
                .andExpect(jsonPath("$.message").value("Waitlist eligibility updated"));

        verify(service).updateEligibility("B", false);
    }

    @Test
    void eligibilityUpdateRejectsMissingEligibleFlag() throws Exception {
        mockMvc.perform(patch("/api/course/waitlist/B/eligibility")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("INVALID"))
                .andExpect(jsonPath("$.message").value("eligible is required"));
    }

    @Test
    void statusReturnsSnapshot() throws Exception {
        when(service.snapshot())
                .thenReturn(new CourseService.Snapshot(2, List.of("A", "B"), List.of("C")));

        mockMvc.perform(get("/api/course"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.capacity").value(2))
                .andExpect(jsonPath("$.enrolled[0]").value("A"))
                .andExpect(jsonPath("$.waitlisted[0]").value("C"));
    }
}
