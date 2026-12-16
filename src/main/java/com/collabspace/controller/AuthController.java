
package com.collabspace.controller;

import com.collabspace.model.AppUser;
import com.collabspace.repository.AppUserRepository;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AppUserRepository users;
    private final BCryptPasswordEncoder encoder =
            new BCryptPasswordEncoder();

    public AuthController(AppUserRepository users) {
        this.users = users;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(
            @RequestBody Map<String, String> body) {

        String name = body.getOrDefault("fullName", "").trim();
        String email = body.getOrDefault("email", "").trim().toLowerCase();
        String password = body.getOrDefault("password", "");

        if (name.isBlank() || email.isBlank() || password.length() < 6) {
            return ResponseEntity.badRequest().body(
                    Map.of("message", "Name, email and password (minimum 6 characters) are required."));
        }

        if (users.existsByEmail(email)) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(
                    Map.of("message", "Email is already registered."));
        }

        AppUser user = new AppUser();
        user.setFullName(name);
        user.setEmail(email);
        user.setPasswordHash(encoder.encode(password));
        user.setRole("EMPLOYEE");

        users.save(user);

        return ResponseEntity.status(HttpStatus.CREATED).body(
                Map.of("message", "Account created. Please sign in."));
    }

    @PostMapping("/create-employee")
    public ResponseEntity<?> createEmployeeAccount(
            @RequestBody Map<String, String> body,
            HttpSession session) {

        String name = body.getOrDefault("fullName", "").trim();
        String email = body.getOrDefault("email", "").trim().toLowerCase();
        String password = body.getOrDefault("password", "");

        if (name.isBlank() || email.isBlank() || password.length() < 8) {
            return ResponseEntity.badRequest().body(
                    Map.of("message", "Name, email and temporary password (minimum 8 characters) are required."));
        }

        if (users.existsByEmail(email)) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(
                    Map.of("message", "An account already exists for this email."));
        }

        AppUser employee = new AppUser();
        employee.setFullName(name);
        employee.setEmail(email);
        employee.setPasswordHash(encoder.encode(password));
        employee.setRole("EMPLOYEE");

        users.save(employee);

        return ResponseEntity.status(HttpStatus.CREATED).body(
                Map.of(
                        "message", "Employee login created successfully.",
                        "email", email,
                        "role", "EMPLOYEE"
                ));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(
            @RequestBody Map<String, String> body,
            HttpServletRequest request) {

        String email = body.getOrDefault("email", "").trim().toLowerCase();
        String password = body.getOrDefault("password", "");

        var found = users.findByEmail(email);

        if (found.isPresent()
                && encoder.matches(password, found.get().getPasswordHash())) {

            AppUser user = found.get();

            if (user.getRole() == null
                    || (!user.getRole().equals("MANAGER")
                    && !user.getRole().equals("EMPLOYEE"))) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("message", "Invalid account role."));
            }

            HttpSession oldSession = request.getSession(false);

            if (oldSession != null) {
                oldSession.invalidate();
            }

            HttpSession session = request.getSession(true);
            session.setAttribute("userId", user.getId());
            session.setAttribute("userEmail", user.getEmail());
            session.setAttribute("userFullName", user.getFullName());
            session.setAttribute("userRole", user.getRole());

            return ResponseEntity.ok(Map.of(
                    "id", user.getId(),
                    "fullName", user.getFullName(),
                    "email", user.getEmail(),
                    "role", user.getRole()
            ));
        }

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("message", "Invalid email or password."));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletRequest request) {

        HttpSession session = request.getSession(false);

        if (session != null) {
            session.invalidate();
        }

        return ResponseEntity.ok(
                Map.of("message", "Logged out successfully."));
    }
    @GetMapping("/me")
    public ResponseEntity<?> currentUser(HttpSession session) {

        Object userId = session.getAttribute("userId");

        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Not logged in."));
        }

        return ResponseEntity.ok(Map.of(
                "id", userId,
                "fullName", session.getAttribute("userFullName"),
                "email", session.getAttribute("userEmail"),
                "role", session.getAttribute("userRole")
        ));
    }
}
