package com.university.registration.model;

/**
 * An immutable candidate course.
 *
 * @param code             unique course code, e.g. "CS301"
 * @param title            course title
 * @param credits          credit hours (ci), must be > 0
 * @param prerequisitesMet whether the student satisfies the course prerequisites
 * @param slot             optional lecture slot, e.g. "Sun 10:00" (empty if unknown)
 */
public record Course(String code, String title, int credits, boolean prerequisitesMet, String slot) {

    public Course {
        code = requireText(code, "Course code");
        title = requireText(title, "Course title");
        if (credits <= 0) {
            throw new IllegalArgumentException("Credit hours must be greater than zero.");
        }
        slot = slot == null ? "" : slot.trim();
    }

    /** A course is eligible for registration only if its prerequisites are satisfied. */
    public boolean isEligible() {
        return prerequisitesMet;
    }

    public boolean hasSlot() {
        return !slot.isEmpty();
    }

    private static String requireText(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(name + " must not be empty.");
        }
        return value.trim();
    }
}
