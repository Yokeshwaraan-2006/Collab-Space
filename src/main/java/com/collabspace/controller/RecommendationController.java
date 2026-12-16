package com.collabspace.controller;

import com.collabspace.model.Employee;
import com.collabspace.repository.EmployeeRepository;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/recommendations")
public class RecommendationController {
    private final EmployeeRepository employees;
    public RecommendationController(EmployeeRepository employees) { this.employees=employees; }

    @GetMapping("/smart")
    public List<Map<String,Object>> smartRecommend(
            @RequestParam(defaultValue="") String skills,
            @RequestParam(defaultValue="70") int maxWorkload) {
        int threshold = Math.max(1, Math.min(100, maxWorkload));
        List<String> required = Arrays.stream(skills.toLowerCase().split("[,;]"))
                .map(String::trim).filter(s -> !s.isBlank()).distinct().toList();
        return employees.findAll().stream()
            .filter(e -> "ACTIVE".equalsIgnoreCase(e.getStatus()))
            .filter(e -> e.getWorkload() < threshold)
            .map(e -> {
                Set<String> employeeSkills = Arrays.stream(Optional.ofNullable(e.getSkills()).orElse("").toLowerCase().split("[,;]"))
                        .map(String::trim).filter(v -> !v.isBlank()).collect(java.util.stream.Collectors.toSet());
                List<String> matched = required.stream().filter(employeeSkills::contains).toList();
                return Map.entry(e, matched);
            })
            .filter(entry -> required.isEmpty() || entry.getValue().size() == required.size())
            .sorted(Comparator.<Map.Entry<Employee,List<String>>>comparingInt(entry -> entry.getValue().size()).reversed()
                    .thenComparingInt(entry -> entry.getKey().getWorkload()))
            .map(entry -> {
                Employee e = entry.getKey();
                Map<String,Object> result = new LinkedHashMap<>();
                result.put("id", e.getId());
                result.put("name", e.getName());
                result.put("workload", e.getWorkload());
                result.put("skills", e.getSkills());
                result.put("matchedSkills", entry.getValue());
                result.put("recommendationScore", Math.round((entry.getValue().size() * 70.0 / Math.max(1, required.size())) + ((100 - e.getWorkload()) * 0.30)));
                result.put("reason", (required.isEmpty() ? "No specific skills required" : "All required skills match") + "; workload " + e.getWorkload() + "%");
                return result;
            }).toList();
    }

    @GetMapping
    public List<Map<String,Object>> recommend(@RequestParam(defaultValue="") String skills) {
        List<String> required = Arrays.stream(skills.toLowerCase().split(","))
                .map(String::trim).filter(s -> !s.isBlank()).toList();
        return employees.findAll().stream()
            .filter(e -> !"INACTIVE".equalsIgnoreCase(e.getStatus()))
            .map(e -> {
                String available = Optional.ofNullable(e.getSkills()).orElse("").toLowerCase();
                long matched = required.stream().filter(available::contains).count();
                int score = required.isEmpty() ? 0 : (int)Math.round(70.0 * matched / required.size());
                score += Math.max(0, 30 - e.getWorkload() * 3 / 10);
                score = Math.min(100, score);
                Map<String,Object> result = new LinkedHashMap<>();
                result.put("employee", e); result.put("matchedSkills", matched);
                result.put("totalRequiredSkills", required.size()); result.put("recommendationScore", score);
                result.put("reason", matched + " skill match(es); current workload " + e.getWorkload() + "%");
                return result;
            })
            .sorted((a,b) -> Integer.compare((int)b.get("recommendationScore"), (int)a.get("recommendationScore")))
            .toList();
    }
}
