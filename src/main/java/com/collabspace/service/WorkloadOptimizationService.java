
package com.collabspace.service;

import com.collabspace.model.Employee;
import com.collabspace.model.WorkloadRecommendation;
import com.collabspace.repository.EmployeeRepository;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class WorkloadOptimizationService {

    private final EmployeeRepository employeeRepository;

    public WorkloadOptimizationService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    public List<WorkloadRecommendation> recommend(String requiredSkills) {

        Set<String> required = parseSkills(requiredSkills);

        return employeeRepository.findAll().stream()
                .filter(e -> !"INACTIVE".equalsIgnoreCase(e.getStatus()))
                .map(employee -> calculate(employee, required))
                .sorted(Comparator.comparingDouble(
                        WorkloadRecommendation::recommendationScore
                ).reversed())
                .collect(Collectors.toList());
    }

    private WorkloadRecommendation calculate(
            Employee employee, Set<String> required) {

        Set<String> employeeSkills = parseSkills(employee.getSkills());

        List<String> matching = required.stream()
                .filter(employeeSkills::contains)
                .sorted()
                .toList();

        List<String> missing = required.stream()
                .filter(skill -> !employeeSkills.contains(skill))
                .sorted()
                .toList();

        double workload = Math.max(0,
                Math.min(100, employee.getWorkload()));

        double capacity = 100 - workload;

        double skillMatch = required.isEmpty()
                ? 100
                : (matching.size() * 100.0 / required.size());

        // 70% skill match + 30% available capacity
        double score = (skillMatch * 0.70) + (capacity * 0.30);

        return new WorkloadRecommendation(
                employee.getId(),
                employee.getName(),
                employee.getSkills(),
                workload,
                capacity,
                matching,
                missing,
                Math.round(score * 100.0) / 100.0
        );
    }

    private Set<String> parseSkills(String value) {
        if (value == null || value.isBlank()) {
            return Collections.emptySet();
        }

        return Arrays.stream(value.split("[,;]"))
                .map(String::trim)
                .map(String::toLowerCase)
                .filter(s -> !s.isBlank())
                .collect(Collectors.toSet());
    }
}
