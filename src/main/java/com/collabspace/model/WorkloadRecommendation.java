
package com.collabspace.model;

import java.util.List;

public record WorkloadRecommendation(
        Long employeeId,
        String employeeName,
        String skills,
        double currentWorkload,
        double availableCapacity,
        List<String> matchingSkills,
        List<String> missingSkills,
        double recommendationScore
) {}
