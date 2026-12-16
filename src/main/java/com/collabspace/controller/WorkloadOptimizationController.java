
package com.collabspace.controller;

import com.collabspace.model.WorkloadRecommendation;
import com.collabspace.service.WorkloadOptimizationService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recommendations")
public class WorkloadOptimizationController {

    private final WorkloadOptimizationService service;

    public WorkloadOptimizationController(
            WorkloadOptimizationService service) {
        this.service = service;
    }

    @GetMapping("/workload")
    public List<WorkloadRecommendation> recommend(
            @RequestParam(defaultValue = "") String skills) {

        return service.recommend(skills);
    }
}
