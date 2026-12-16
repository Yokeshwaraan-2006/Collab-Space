package com.collabspace.controller;

import com.collabspace.model.Employee;
import com.collabspace.repository.EmployeeRepository;
import com.collabspace.service.NotificationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {
    private final EmployeeRepository repository;
    private final NotificationService notifications;
    public EmployeeController(EmployeeRepository repository, NotificationService notifications) {
        this.repository = repository;
        this.notifications = notifications;
    }

    @GetMapping public List<Employee> all() { return repository.findAll(); }
    @GetMapping("/{id}") public ResponseEntity<Employee> one(@PathVariable Long id) {
        return repository.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
    @PostMapping public Employee create(@Valid @RequestBody Employee item) {
        item.setId(null);
        Employee saved = repository.save(item);
        notifications.notifyEmployeeName(saved.getName(), "Welcome to CollabSpace",
                "Your employee profile is ready. Check your assigned projects and tasks in CollabSpace.",
                "EMPLOYEE_WELCOME", "dashboard");
        return saved;
    }
    @PutMapping("/{id}") public ResponseEntity<Employee> update(@PathVariable Long id, @Valid @RequestBody Employee item) {
        Employee existing = repository.findById(id).orElse(null);
        if (existing == null) return ResponseEntity.notFound().build();
        item.setId(id);
        Employee saved = repository.save(item);
        if (!java.util.Objects.equals(existing.getStatus(), saved.getStatus())) {
            notifications.notifyEmployeeName(saved.getName(), "Employee status updated",
                    "Your employee profile status is now " + saved.getStatus() + ".",
                    "EMPLOYEE_STATUS", "dashboard");
        }
        return ResponseEntity.ok(saved);
    }
    @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!repository.existsById(id)) return ResponseEntity.notFound().build();
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
