package com.nagesh.coursewaitlist.serviceimpl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;

import org.junit.jupiter.api.Test;

class CourseServiceImplTest {
    @Test
    void availableAndFullAndFifo() {
        var s = new CourseServiceImpl(2);
        assertEquals("ENROLLED", s.enroll("A", true).code());
        s.enroll("B", true);
        assertEquals("WAITLISTED", s.enroll("C", true).code());
        s.enroll("D", true);
        assertEquals("ALREADY_WAITLISTED", s.enroll("C", true).code());
        assertEquals("ALREADY_ENROLLED", s.enroll("A", true).code());
        s.drop("A");
        assertEquals(List.of("B", "C"), s.snapshot().enrolled());
        s.drop("B");
        assertEquals(List.of("C", "D"), s.snapshot().enrolled());
    }

    @Test
    void invalidAndRepeatedDrops() {
        var s = new CourseServiceImpl(1);
        assertEquals("INVALID", s.enroll(" ", true).code());
        assertEquals("INELIGIBLE", s.enroll("A", false).code());
        assertEquals("NOT_FOUND", s.drop("A").code());
        s.enroll("A", true);
        assertEquals("DROPPED", s.drop("A").code());
        assertEquals("NOT_FOUND", s.drop("A").code());
        assertEquals(0, s.snapshot().enrolled().size());
    }

    @Test
    void ineligibleInitialRequestIsRejectedAndNotQueued() {
        var s = new CourseServiceImpl(1);

        assertEquals("INELIGIBLE", s.enroll("A", false).code());
        assertEquals(List.of(), s.snapshot().enrolled());
        assertEquals(List.of(), s.snapshot().waitlisted());
        assertEquals("INVALID", s.updateEligibility("", true).code());
        assertEquals("NOT_FOUND", s.updateEligibility("A", true).code());
    }

    @Test
    void eligibilityRetentionAndWaitlistRemoval() {
        var s = new CourseServiceImpl(1);
        s.enroll("A", true);
        s.enroll("B", true);
        s.enroll("C", true);

        s.updateEligibility("B", false);
        s.drop("A");

        assertEquals(List.of("C"), s.snapshot().enrolled());
        assertEquals(List.of("B"), s.snapshot().waitlisted());
        assertEquals("REMOVED_FROM_WAITLIST", s.drop("B").code());
    }

    @Test
    void nullBlankAndCapacityValidationReturnSafeResults() {
        var s = new CourseServiceImpl(1);

        assertEquals("INVALID", s.enroll(null, true).code());
        assertEquals("INVALID", s.enroll("  ", true).code());
        assertEquals("INVALID", s.drop(null).code());
        assertEquals("INVALID", s.drop(" ").code());
        assertThrows(IllegalArgumentException.class, () -> new CourseServiceImpl(0));
        assertEquals(List.of(), s.snapshot().enrolled());
        assertEquals(List.of(), s.snapshot().waitlisted());
    }

    @Test
    void duplicateWaitlistRequestsAndWaitlistDropsAreIdempotent() {
        var s = new CourseServiceImpl(1);

        s.enroll("A", true);
        assertEquals("WAITLISTED", s.enroll("B", true).code());
        assertEquals("ALREADY_WAITLISTED", s.enroll("B", true).code());
        assertEquals(List.of("B"), s.snapshot().waitlisted());
        assertEquals("REMOVED_FROM_WAITLIST", s.drop("B").code());
        assertEquals("NOT_FOUND", s.drop("B").code());
        assertEquals(List.of("A"), s.snapshot().enrolled());
        assertEquals(List.of(), s.snapshot().waitlisted());
    }

    @Test
    void promotionSkipsIneligibleLearnerAndKeepsQueueOrder() {
        var s = new CourseServiceImpl(1);

        s.enroll("A", true);
        s.enroll("B", true);
        s.enroll("C", true);
        s.enroll("D", true);

        assertEquals("UPDATED", s.updateEligibility("B", false).code());
        assertEquals("UPDATED", s.updateEligibility("C", false).code());
        assertEquals("UPDATED", s.updateEligibility("D", true).code());
        assertEquals("DROPPED", s.drop("A").code());

        assertEquals(List.of("D"), s.snapshot().enrolled());
        assertEquals(List.of("B", "C"), s.snapshot().waitlisted());
    }

    @Test
    void learnerBecomingEligibleCanPromoteAtOriginalQueuePosition() {
        var s = new CourseServiceImpl(1);

        s.enroll("A", true);
        s.enroll("B", true);
        s.enroll("C", true);

        s.updateEligibility("B", false);
        s.drop("A");
        assertEquals(List.of("C"), s.snapshot().enrolled());
        assertEquals(List.of("B"), s.snapshot().waitlisted());

        s.updateEligibility("B", true);
        s.drop("C");

        assertEquals(List.of("B"), s.snapshot().enrolled());
        assertEquals(List.of(), s.snapshot().waitlisted());
    }

    @Test
    void snapshotPreservesCapacityAndCollectionsRemainDisjoint() {
        var s = new CourseServiceImpl(2);

        s.enroll("A", true);
        s.enroll("B", true);
        s.enroll("C", true);

        var snapshot = s.snapshot();
        assertEquals(2, snapshot.capacity());
        assertTrue(snapshot.enrolled().size() <= snapshot.capacity());
        assertEquals(List.of("A", "B"), snapshot.enrolled());
        assertEquals(List.of("C"), snapshot.waitlisted());
        assertTrue(snapshot.waitlisted().stream().noneMatch(snapshot.enrolled()::contains));
    }

    @Test
    void concurrentEnrollmentNeverExceedsCapacity() throws Exception {
        var s = new CourseServiceImpl(3);
        var pool = Executors.newFixedThreadPool(8);

        try {
            var tasks = new ArrayList<Callable<Void>>();
            for (int i = 0; i < 100; i++) {
                final String id = "L" + i;
                tasks.add(() -> {
                    s.enroll(id, true);
                    return null;
                });
            }

            for (var future : pool.invokeAll(tasks)) {
                future.get();
            }

            assertEquals(3, s.snapshot().enrolled().size());
            assertEquals(97, s.snapshot().waitlisted().size());
        } finally {
            pool.shutdownNow();
        }
    }
}
