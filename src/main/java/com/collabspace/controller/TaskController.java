
package com.collabspace.controller;

import com.collabspace.model.Employee;
import com.collabspace.model.TaskItem;
import com.collabspace.repository.EmployeeRepository;
import com.collabspace.repository.TaskRepository;
import com.collabspace.service.NotificationService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskRepository repository;
    private final EmployeeRepository employeeRepository;
    private final NotificationService notifications;

    public TaskController(
            TaskRepository repository,
            EmployeeRepository employeeRepository,
            NotificationService notifications) {
        this.repository = repository;
        this.employeeRepository = employeeRepository;
        this.notifications = notifications;
    }

    @GetMapping
    public List<TaskItem> all() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<TaskItem> one(@PathVariable Long id) {
        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @Transactional
    public TaskItem create(@Valid @RequestBody TaskItem item) {

        System.out.println("CREATE TASK STARTED");
        System.out.println("Assignee: " + item.getAssignee());

        item.setId(null);

        TaskItem saved = repository.saveAndFlush(item);

        System.out.println("Task saved: " + saved.getId());

        recalculateWorkload(saved.getAssignee());
        notifications.notifyEmployeeName(saved.getAssignee(), "New task assigned",
                "You have been assigned task: " + saved.getTitle(), "TASK", "tasks");

        System.out.println("CREATE TASK COMPLETED");

        return saved;
    }

    @PutMapping("/{id}")
    @Transactional
    public ResponseEntity<TaskItem> update(
            @PathVariable Long id,
            @Valid @RequestBody TaskItem item,
            HttpSession session) {

        TaskItem existing = repository.findById(id).orElse(null);

        if (existing == null) {
            return ResponseEntity.notFound().build();
        }

        String oldAssignee = existing.getAssignee();
        String oldStatus = existing.getStatus();
        String oldTitle = existing.getTitle();
        String oldPriority = existing.getPriority();
        String oldDescription = existing.getDescription();
        String oldRequiredSkills = existing.getRequiredSkills();
        java.time.LocalDate oldDueDate = existing.getDueDate();
        int oldProgress = existing.getProgress();
        boolean sameDeadline = java.util.Objects.equals(existing.getDueDate(), item.getDueDate())
                && sameName(oldAssignee, item.getAssignee());
        item.setDeadlineNotificationSent(sameDeadline && existing.isDeadlineNotificationSent());
        item.setOverdueNotificationSent(sameDeadline && existing.isOverdueNotificationSent());

        // Accept progress reductions as well as increases; keep it in the valid range.
        item.setProgress(Math.max(0, Math.min(100, item.getProgress())));
        item.setId(id);

        TaskItem updated = repository.saveAndFlush(item);

        recalculateWorkload(oldAssignee);

        if (!sameName(oldAssignee, updated.getAssignee())) {
            recalculateWorkload(updated.getAssignee());
            notifications.notifyEmployeeName(oldAssignee, "Task reassigned",
                    "The task '" + oldTitle + "' is no longer assigned to you.", "TASK_REASSIGNED", "tasks");
            notifications.notifyEmployeeName(updated.getAssignee(), "New task assigned",
                    "You have been assigned task: " + updated.getTitle(), "TASK", "tasks");
        } else {
            boolean detailsChanged = !java.util.Objects.equals(oldTitle, updated.getTitle())
                    || !java.util.Objects.equals(oldPriority, updated.getPriority())
                    || !java.util.Objects.equals(oldDescription, updated.getDescription())
                    || !java.util.Objects.equals(oldRequiredSkills, updated.getRequiredSkills())
                    || !java.util.Objects.equals(oldDueDate, updated.getDueDate());
            if (detailsChanged) {
                notifications.notifyEmployeeName(updated.getAssignee(), "Task details updated",
                        "The details, priority or deadline for '" + updated.getTitle() + "' have changed.",
                        "TASK_UPDATED", "tasks");
            }
        }

        if (!java.util.Objects.equals(oldStatus, updated.getStatus())) {
            String status = updated.getStatus() == null ? "updated" : updated.getStatus().replace('_', ' ').toLowerCase();
            boolean completed = "DONE".equalsIgnoreCase(updated.getStatus()) || "COMPLETED".equalsIgnoreCase(updated.getStatus());
            if ("EMPLOYEE".equals(session.getAttribute("userRole")) && !completed) {
                notifications.notifyRole("MANAGER", "Task status changed",
                        updated.getAssignee() + " moved '" + updated.getTitle() + "' to " + status + ".",
                        "TASK_STATUS", "tasks");
            }
            if (completed && "EMPLOYEE".equals(session.getAttribute("userRole"))) {
                notifications.notifyRole("MANAGER", "Task completed",
                        updated.getAssignee() + " completed task: " + updated.getTitle(),
                        "TASK_COMPLETED", "tasks");
            } else if (!completed && "MANAGER".equals(session.getAttribute("userRole"))) {
                notifications.notifyEmployeeName(updated.getAssignee(), "Task status updated",
                        "The status of '" + updated.getTitle() + "' is now " + status + ".",
                        "TASK_STATUS", "tasks");
            }
        }
        if (oldProgress != updated.getProgress() && "EMPLOYEE".equals(session.getAttribute("userRole"))) {
            notifications.notifyRole("MANAGER", "Task progress updated",
                    updated.getAssignee() + " updated progress on '" + updated.getTitle() + "' to " + updated.getProgress() + "%.",
                    "TASK_PROGRESS", "tasks");
        }

        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<Void> delete(@PathVariable Long id) {

        TaskItem existing = repository.findById(id).orElse(null);

        if (existing == null) {
            return ResponseEntity.notFound().build();
        }

        String assignee = existing.getAssignee();

        repository.deleteById(id);
        repository.flush();

        notifications.notifyEmployeeName(assignee, "Task removed",
                "The task '" + existing.getTitle() + "' has been removed from your task list.",
                "TASK_REMOVED", "tasks");
        recalculateWorkload(assignee);

        return ResponseEntity.noContent().build();
    }

    private void recalculateWorkload(String employeeName) {

        System.out.println("RECALCULATE WORKLOAD ENTERED");

        if (employeeName == null || employeeName.isBlank()) {
            System.out.println("Employee name is empty");
            return;
        }

        List<TaskItem> tasks =
                repository.findByAssigneeIgnoreCase(employeeName.trim());

        int totalWorkload = 0;

        for (TaskItem task : tasks) {

            String status = task.getStatus() == null
                    ? "TODO"
                    : task.getStatus().trim().toUpperCase();

            if (status.equals("DONE") || status.equals("COMPLETED")) {
                continue;
            }

            String priority = task.getPriority() == null
                    ? "MEDIUM"
                    : task.getPriority().trim().toUpperCase();

            switch (priority) {
                case "HIGH":
                    totalWorkload += 30;
                    break;
                case "LOW":
                    totalWorkload += 10;
                    break;
                default:
                    totalWorkload += 20;
                    break;
            }
        }

        int finalWorkload = Math.min(totalWorkload, 100);

        Employee employee = employeeRepository.findAllByNameIgnoreCase(employeeName.trim()).stream().findFirst().orElse(null);
        int previousWorkload = employee == null ? 0 : employee.getWorkload();
        int updatedRows = employeeRepository.updateWorkload(
                employeeName.trim(),
                finalWorkload
        );
        if (employee != null) {
            if (previousWorkload < 90 && finalWorkload >= 90) {
                notifications.notifyEmployeeName(employeeName, "Critical workload alert",
                        "Your workload has reached " + finalWorkload + "%. Please coordinate with your manager.",
                        "WORKLOAD_CRITICAL", "tasks");
                notifications.notifyRole("MANAGER", "Critical employee workload",
                        employeeName + " has reached " + finalWorkload + "% workload.",
                        "WORKLOAD_CRITICAL", "employees");
            } else if (previousWorkload < 70 && finalWorkload >= 70) {
                notifications.notifyEmployeeName(employeeName, "High workload alert",
                        "Your workload has reached " + finalWorkload + "%. New tasks may be assigned to other team members.",
                        "WORKLOAD_HIGH", "tasks");
                notifications.notifyRole("MANAGER", "Employee workload is high",
                        employeeName + " has reached " + finalWorkload + "% workload.",
                        "WORKLOAD_HIGH", "employees");
            } else if (previousWorkload >= 70 && finalWorkload < 70) {
                notifications.notifyEmployeeName(employeeName, "Workload is balanced",
                        "Your workload is now " + finalWorkload + "%. You are available for suitable tasks.",
                        "WORKLOAD_NORMAL", "tasks");
                notifications.notifyRole("MANAGER", "Employee workload reduced",
                        employeeName + " is now at " + finalWorkload + "% workload.",
                        "WORKLOAD_NORMAL", "employees");
            }
        }

        System.out.println("Employee: " + employeeName);
        System.out.println("Tasks found: " + tasks.size());
        System.out.println("Total points: " + totalWorkload);
        System.out.println("Updated employee rows: " + updatedRows);
        System.out.println("Final workload: " + finalWorkload);
    }

    private boolean sameName(String first, String second) {

        if (first == null && second == null) {
            return true;
        }

        if (first == null || second == null) {
            return false;
        }

        return first.trim().equalsIgnoreCase(second.trim());
    }
}
    