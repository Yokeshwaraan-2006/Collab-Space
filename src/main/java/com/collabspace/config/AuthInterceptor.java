
package com.collabspace.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Map;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(
            HttpServletRequest request,
            HttpServletResponse response,
            Object handler) throws Exception {

        String path = request.getRequestURI();
        String method = request.getMethod();

        if ("OPTIONS".equalsIgnoreCase(method)) {
            return true;
        }

        if (path.equals("/api/auth/login")
                || path.equals("/api/auth/register")
                || path.equals("/api/auth/logout")
                || path.equals("/api/health")) {
            return true;
        }

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("userId") == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.getWriter().write(
                    "{\"message\":\"Please sign in to continue.\"}");
            return false;
        }

        String role = String.valueOf(session.getAttribute("userRole"));

        boolean managerOnly =
            path.equals("/api/auth/create-employee")
                || path.startsWith("/api/employees")
                || path.startsWith("/api/projects")
                || path.startsWith("/api/recommendations");

        if (managerOnly && !"MANAGER".equals(role)) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.setContentType("application/json");
            response.getWriter().write(
                    "{\"message\":\"Manager access required.\"}");
            return false;
        }

        if (path.startsWith("/api/tasks")) {

            if ("EMPLOYEE".equals(role)) {
                if ("POST".equals(method) || "DELETE".equals(method)) {
                    response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                    response.setContentType("application/json");
                    response.getWriter().write(
                            "{\"message\":\"Employees cannot create or delete tasks.\"}");
                    return false;
                }
            }
        }

        return true;
    }
}
