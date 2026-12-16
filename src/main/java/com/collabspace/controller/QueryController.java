package com.collabspace.controller;

import com.collabspace.model.SalaryQuery;
import com.collabspace.repository.SalaryQueryRepository;
import com.collabspace.service.NotificationService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/queries")
public class QueryController {
    private final SalaryQueryRepository repository;
    private final NotificationService notifications;
    public QueryController(SalaryQueryRepository repository, NotificationService notifications) {
        this.repository = repository;
        this.notifications = notifications;
    }

    @GetMapping
    public List<SalaryQuery> all(HttpSession session) {
        String role = String.valueOf(session.getAttribute("userRole"));
        if ("MANAGER".equals(role)) return repository.findAll();
        String name = String.valueOf(session.getAttribute("userFullName"));
        return repository.findByEmployeeNameIgnoreCaseOrderByCreatedAtDesc(name);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> one(@PathVariable Long id, HttpSession session) {
        if (!"MANAGER".equals(session.getAttribute("userRole"))) {
            return ResponseEntity.status(403).body(Map.of("message", "Only managers can view individual queries."));
        }
        return repository.findById(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody SalaryQuery item, HttpSession session) {
        if ("EMPLOYEE".equals(session.getAttribute("userRole"))) {
            item.setEmployeeName(String.valueOf(session.getAttribute("userFullName")));
            item.setStatus("OPEN");
            item.setResponse(null);
        }
        item.setId(null);
        SalaryQuery saved = repository.save(item);
        notifications.notifyRole("MANAGER", "New HR / salary query",
                saved.getEmployeeName() + " submitted: " + saved.getSubject(),
                "QUERY", "queries");
        return ResponseEntity.ok(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @Valid @RequestBody SalaryQuery item,
                                    HttpSession session) {
        if (!"MANAGER".equals(session.getAttribute("userRole"))) {
            return ResponseEntity.status(403).body(Map.of("message","Only managers can update queries."));
        }
        SalaryQuery existing = repository.findById(id).orElse(null);
        if (existing == null) return ResponseEntity.notFound().build();

        String previousResponse = existing.getResponse();
        String previousStatus = existing.getStatus();
        String employeeName = existing.getEmployeeName();
        existing.setCategory(item.getCategory());
        existing.setSubject(item.getSubject());
        existing.setDescription(item.getDescription());
        existing.setStatus(item.getStatus());
        existing.setResponse(item.getResponse());
        // Keep ownership and creation time from the original employee submission.
        SalaryQuery saved = repository.save(existing);

        boolean responseAddedOrChanged = saved.getResponse() != null
                && !saved.getResponse().isBlank()
                && !saved.getResponse().trim().equals(previousResponse == null ? "" : previousResponse.trim());
        boolean statusChanged = !java.util.Objects.equals(previousStatus, saved.getStatus());
        if (responseAddedOrChanged || statusChanged) {
            String title = responseAddedOrChanged ? "HR has responded to your query" : "HR query status updated";
            String message = "Your query '" + saved.getSubject() + "' is now " + saved.getStatus() + "."
                    + (responseAddedOrChanged ? " HR response: " + saved.getResponse() : "");
            notifications.notifyEmployeeName(employeeName, title, message,
                    responseAddedOrChanged ? "QUERY_RESPONSE" : "QUERY_STATUS", "queries");
        }
        return ResponseEntity.ok(saved);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id, HttpSession session) {
        if (!"MANAGER".equals(session.getAttribute("userRole"))) {
            return ResponseEntity.status(403).body(Map.of("message","Only managers can delete queries."));
        }
        if (!repository.existsById(id)) return ResponseEntity.notFound().build();
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
