package com.collabspace.controller;

import com.collabspace.model.Project;
import com.collabspace.repository.ProjectRepository;
import com.collabspace.repository.EmployeeRepository;
import com.collabspace.service.NotificationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {
    private final ProjectRepository repository;
    private final EmployeeRepository employees;
    private final NotificationService notifications;

    public ProjectController(ProjectRepository repository, EmployeeRepository employees,
                             NotificationService notifications) {
        this.repository = repository;
        this.employees = employees;
        this.notifications = notifications;
    }

    @GetMapping public List<Project> all() { return repository.findAll(); }

    @GetMapping("/assignees")
    public List<java.util.Map<String,Object>> assignees() {
        return employees.findAll().stream()
                .filter(e -> "ACTIVE".equalsIgnoreCase(e.getStatus()))
                .map(e -> java.util.Map.<String,Object>of(
                        "id", e.getId(), "name", e.getName(),
                        "department", e.getDepartment()==null ? "" : e.getDepartment(),
                        "designation", e.getDesignation()==null ? "" : e.getDesignation(),
                        "workload", e.getWorkload()))
                .toList();
    }

    @GetMapping("/{id}") public ResponseEntity<Project> one(@PathVariable Long id) {
        return repository.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping public Project create(@Valid @RequestBody Project item) {
        item.setId(null);
        Project saved = repository.save(item);
        notifications.notifyEmployeeNames(saved.getTeam(), "New project assigned",
                "You have been assigned to project: " + saved.getName(),
                "PROJECT", "projects");
        return saved;
    }

    @PutMapping("/{id}") public ResponseEntity<Project> update(@PathVariable Long id, @Valid @RequestBody Project item) {
        Project existing = repository.findById(id).orElse(null);
        if (existing == null) return ResponseEntity.notFound().build();
        item.setId(id);
        boolean sameDueDate = java.util.Objects.equals(existing.getDueDate(), item.getDueDate());
        item.setDeadlineNotificationSent(sameDueDate && existing.isDeadlineNotificationSent());
        item.setOverdueNotificationSent(sameDueDate && existing.isOverdueNotificationSent());
        Project saved = repository.save(item);
        if (saved.getTeam()!=null && !saved.getTeam().equalsIgnoreCase(existing.getTeam()==null?"":existing.getTeam())) {
            notifications.notifyEmployeeNames(existing.getTeam(), "Project team changed",
                    "Your team assignment for project '" + saved.getName() + "' has changed.",
                    "PROJECT_UPDATED", "projects");
            notifications.notifyEmployeeNames(saved.getTeam(), "Project assignment updated",
                    "You have been assigned to project: " + saved.getName(),
                    "PROJECT", "projects");
        }
        if (!java.util.Objects.equals(existing.getStatus(), saved.getStatus())) {
            notifications.notifyEmployeeNames(saved.getTeam(), "Project status updated",
                    "Project '" + saved.getName() + "' is now " + saved.getStatus() + ".",
                    "PROJECT_STATUS", "projects");
        }
        if (existing.getProgress() != saved.getProgress()) {
            notifications.notifyEmployeeNames(saved.getTeam(), "Project progress updated",
                    "Progress for project '" + saved.getName() + "' is now " + saved.getProgress() + "%. ",
                    "PROJECT_PROGRESS", "projects");
        }
        if (!java.util.Objects.equals(existing.getDueDate(), saved.getDueDate())) {
            notifications.notifyEmployeeNames(saved.getTeam(), "Project deadline changed",
                    "The deadline for project '" + saved.getName() + "' is now " + saved.getDueDate() + ".",
                    "PROJECT_UPDATED", "projects");
        }
        if (!java.util.Objects.equals(existing.getStatus(), saved.getStatus())
                && ("COMPLETED".equalsIgnoreCase(saved.getStatus()) || "DONE".equalsIgnoreCase(saved.getStatus()))) {
            notifications.notifyEmployeeNames(saved.getTeam(), "Project completed",
                    "Project '" + saved.getName() + "' has been marked completed.",
                    "PROJECT_COMPLETED", "projects");
        }
        return ResponseEntity.ok(saved);
    }

    @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!repository.existsById(id)) return ResponseEntity.notFound().build();
        Project existing = repository.findById(id).orElse(null);
        if (existing != null) {
            notifications.notifyEmployeeNames(existing.getTeam(), "Project cancelled or removed",
                    "Project '" + existing.getName() + "' has been removed.",
                    "PROJECT_REMOVED", "projects");
        }
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
