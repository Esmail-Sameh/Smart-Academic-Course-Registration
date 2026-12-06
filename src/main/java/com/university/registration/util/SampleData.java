package com.university.registration.util;

import com.university.registration.model.Course;

import java.util.List;

/** Demo catalog used by the "Load sample data" button. */
public final class SampleData {

    private SampleData() {
    }

    public static List<Course> courses() {
        return List.of(
                new Course("CS101", "Programming Fundamentals", 3, true, "Sun 08:00"),
                new Course("CS201", "Data Structures", 3, true, "Sun 10:00"),
                new Course("CS301", "Algorithms", 3, true, "Mon 08:00"),
                new Course("CS320", "Database Systems", 4, true, "Mon 10:00"),
                new Course("CS340", "Operating Systems", 4, true, "Tue 08:00"),
                new Course("MA201", "Discrete Mathematics", 3, true, "Tue 10:00"),
                new Course("MA301", "Linear Algebra", 2, true, "Wed 08:00"),
                new Course("CS410", "Machine Learning", 3, false, "Wed 10:00"),
                new Course("EN102", "Technical Writing", 2, true, "Thu 08:00"),
                new Course("CS350", "Computer Networks", 3, true, "Thu 10:00"));
    }
}
