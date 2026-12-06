package com.university.registration.service;

import com.university.registration.algorithm.KnapsackOptimizer;
import com.university.registration.model.Course;
import com.university.registration.model.OptimizationResult;

import java.util.List;

/** Application service: filters eligible courses, runs the optimizer and builds the result. */
public final class RegistrationService {

    private final KnapsackOptimizer optimizer;

    public RegistrationService() {
        this(new KnapsackOptimizer());
    }

    public RegistrationService(KnapsackOptimizer optimizer) {
        this.optimizer = optimizer;
    }

    public OptimizationResult optimize(List<Course> catalog, int maxCredits) {
        if (maxCredits <= 0) {
            throw new IllegalArgumentException("Maximum credit hours (W) must be greater than zero.");
        }
        List<Course> eligible = catalog.stream().filter(Course::isEligible).toList();
        List<Course> selected = optimizer.optimize(eligible, maxCredits);
        return new OptimizationResult(selected, maxCredits, eligible.size(),
                ConflictDetector.firstConflict(selected));
    }
}
