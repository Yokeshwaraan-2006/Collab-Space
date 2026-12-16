package com.collabspace.controller;

import com.collabspace.model.Notification;
import com.collabspace.repository.NotificationRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    private final NotificationRepository repository;

    public NotificationController(NotificationRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public Map<String,Object> all(HttpSession session) {
        Long userId = ((Number) session.getAttribute("userId")).longValue();
        String role = String.valueOf(session.getAttribute("userRole"));
        List<Notification> items = new ArrayList<>(
                repository.findByRecipientUserIdOrderByCreatedAtDesc(userId));
        items.addAll(repository.findByRecipientRoleOrderByCreatedAtDesc(role));
        items.sort(Comparator.comparing(Notification::getCreatedAt).reversed());
        long unread = items.stream().filter(n -> !n.isRead()).count();
        return Map.of("items", items, "unreadCount", unread);
    }

    @PutMapping("/{id}/read")
    public ResponseEntity<Map<String,String>> markRead(@PathVariable Long id, HttpSession session) {
        Long userId = ((Number) session.getAttribute("userId")).longValue();
        String role = String.valueOf(session.getAttribute("userRole"));
        Notification n = repository.findById(id).orElse(null);
        if (n == null) return ResponseEntity.notFound().build();
        boolean owned = (n.getRecipientUserId()!=null && n.getRecipientUserId().equals(userId))
                || (n.getRecipientRole()!=null && n.getRecipientRole().equals(role));
        if (!owned) return ResponseEntity.status(403).body(Map.of("message","Not allowed."));
        n.setRead(true);
        repository.save(n);
        return ResponseEntity.ok(Map.of("message","Notification marked as read."));
    }

    @PutMapping("/read-all")
    public Map<String,String> markAllRead(HttpSession session) {
        Long userId = ((Number) session.getAttribute("userId")).longValue();
        String role = String.valueOf(session.getAttribute("userRole"));
        List<Notification> mine = repository.findByRecipientUserIdOrderByCreatedAtDesc(userId);
        List<Notification> roleItems = repository.findByRecipientRoleOrderByCreatedAtDesc(role);
        mine.forEach(n -> n.setRead(true));
        roleItems.forEach(n -> n.setRead(true));
        repository.saveAll(mine);
        repository.saveAll(roleItems);
        return Map.of("message","All notifications marked as read.");
    }
}
