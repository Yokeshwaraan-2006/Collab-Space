package com.collabspace.service;

import com.collabspace.model.*;
import com.collabspace.repository.*;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class NotificationService {
    private final NotificationRepository notifications;
    private final AppUserRepository users;
    private final EmployeeRepository employees;

    public NotificationService(NotificationRepository notifications,
                               AppUserRepository users,
                               EmployeeRepository employees) {
        this.notifications = notifications;
        this.users = users;
        this.employees = employees;
    }

    public void notifyRole(String role, String title, String message, String type, String page) {
        List<AppUser> recipients = users.findAll().stream()
                .filter(u -> role.equalsIgnoreCase(u.getRole())).toList();
        for (AppUser user : recipients) {
            save(user.getId(), null, title, message, type, page);
        }
    }

    public void notifyEmployeeName(String employeeName, String title, String message,
                                   String type, String page) {
        if (employeeName == null || employeeName.isBlank()) return;
        // Prefer the employee profile's email mapping; fall back to the login
        // account's full name so notifications still reach employees whose
        // profile record has not been linked by email yet.
        var recipient = employees.findAllByNameIgnoreCase(employeeName.trim()).stream().findFirst()
                .flatMap(employee -> users.findByEmailIgnoreCase(employee.getEmail()));
        if (recipient.isEmpty()) {
            recipient = users.findByFullNameIgnoreCase(employeeName.trim());
        }
        recipient.ifPresent(user -> save(user.getId(), null, title, message, type, page));
    }

    public void notifyEmployeeNames(String employeeNames, String title, String message,
                                    String type, String page) {
        if (employeeNames == null || employeeNames.isBlank()) return;
        for (String name : employeeNames.split("[,;]")) {
            notifyEmployeeName(name.trim(), title, message, type, page);
        }
    }

    private void save(Long userId, String role, String title, String message,
                      String type, String page) {
        Notification n = new Notification();
        n.setRecipientUserId(userId);
        n.setRecipientRole(role);
        n.setTitle(title);
        n.setMessage(message);
        n.setType(type);
        n.setTargetPage(page);
        n.setRead(false);
        notifications.save(n);
    }
}
