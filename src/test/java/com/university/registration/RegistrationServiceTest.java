package com.university.registration;

import com.university.registration.model.Course;
import com.university.registration.model.OptimizationResult;
import com.university.registration.service.RegistrationService;
import com.university.registration.util.SampleData;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RegistrationServiceTest {

    private final RegistrationService service = new RegistrationService();

    @Test
    void ineligibleCoursesAreNeverSelected() {
        OptimizationResult result = service.optimize(SampleData.courses(), 18);
        assertFalse(result.selectedCourses().stream().anyMatch(c -> c.code().equals("CS410")));
        assertEquals(9, result.eligibleCount());
    }

    @Test
    void utilizationIsComputedFromSelectedHours() {
        OptimizationResult result = service.optimize(SampleData.courses(), 18);
        assertEquals(18, result.totalCredits());
        assertEquals(100.0, result.utilizationPercent(), 1e-9);
        assertEquals(0, result.unusedCredits());
    }

    @Test
    void detectsSlotConflictsIgnoringCase() {
        List<Course> catalog = List.of(
                new Course("A1", "A", 3, true, "Sun 08:00"),
                new Course("B1", "B", 3, true, "sun 08:00"));
        OptimizationResult result = service.optimize(catalog, 6);
        assertTrue(result.slotConflict().isPresent());
    }

    @Test
    void noConflictWhenSlotsAreEmptyOrDifferent() {
        List<Course> catalog = List.of(
                new Course("A1", "A", 3, true, ""),
                new Course("B1", "B", 3, true, ""));
        assertTrue(service.optimize(catalog, 6).slotConflict().isEmpty());
    }

    @Test
    void invalidLimitIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> service.optimize(SampleData.courses(), 0));
    }

    @Test
    void courseValidation() {
        assertThrows(IllegalArgumentException.class, () -> new Course("", "T", 3, true, ""));
        assertThrows(IllegalArgumentException.class, () -> new Course("C", "T", 0, true, ""));
    }
}
