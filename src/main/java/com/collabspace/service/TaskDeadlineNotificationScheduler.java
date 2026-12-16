package com.collabspace.service;

import com.collabspace.model.Project;
import com.collabspace.model.TaskItem;
import com.collabspace.repository.ProjectRepository;
import com.collabspace.repository.TaskRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Component
public class TaskDeadlineNotificationScheduler {
    private final TaskRepository tasks;
    private final ProjectRepository projects;
    private final NotificationService notifications;

    public TaskDeadlineNotificationScheduler(TaskRepository tasks, ProjectRepository projects,
                                             NotificationService notifications) {
        this.tasks = tasks;
        this.projects = projects;
        this.notifications = notifications;
    }

    // Runs every morning. Each reminder is sent once; changing a deadline resets its flags.
    @Scheduled(cron = "0 0 9 * * *")
    @Transactional
    public void notifyUpcomingDeadlines() {
        LocalDate today = LocalDate.now();
        LocalDate limit = today.plusDays(2);

        for (TaskItem task : tasks.findAll()) {
            if (task.getDueDate() == null) continue;
            String status = task.getStatus() == null ? "TODO" : task.getStatus().toUpperCase();
            if (status.equals("DONE") || status.equals("COMPLETED")) continue;

            if (task.getDueDate().isBefore(today) && !task.isOverdueNotificationSent()) {
                notifications.notifyEmployeeName(task.getAssignee(), "Task is overdue",
                        "Task '" + task.getTitle() + "' was due on " + task.getDueDate() + ". Please update its status.",
                        "TASK_OVERDUE", "tasks");
                notifications.notifyRole("MANAGER", "Overdue task",
                        "'" + task.getTitle() + "' assigned to " + task.getAssignee() + " is overdue.",
                        "TASK_OVERDUE", "tasks");
                task.setOverdueNotificationSent(true);
            } else if (!task.getDueDate().isBefore(today) && !task.getDueDate().isAfter(limit)
                    && !task.isDeadlineNotificationSent()) {
                notifications.notifyEmployeeName(task.getAssignee(), "Task deadline approaching",
                        "The deadline for '" + task.getTitle() + "' is " + task.getDueDate() + ".",
                        "DEADLINE", "tasks");
                notifications.notifyRole("MANAGER", "Task deadline approaching",
                        "Task '" + task.getTitle() + "' assigned to " + task.getAssignee() + " is due on " + task.getDueDate() + ".",
                        "DEADLINE", "tasks");
                task.setDeadlineNotificationSent(true);
            }
        }

        for (Project project : projects.findAll()) {
            if (project.getDueDate() == null) continue;
            String status = project.getStatus() == null ? "PLANNING" : project.getStatus().toUpperCase();
            if (status.equals("DONE") || status.equals("COMPLETED") || status.equals("CANCELLED")) continue;

            if (project.getDueDate().isBefore(today) && !project.isOverdueNotificationSent()) {
                notifications.notifyEmployeeNames(project.getTeam(), "Project is overdue",
                        "Project '" + project.getName() + "' passed its deadline of " + project.getDueDate() + ".",
                        "PROJECT_OVERDUE", "projects");
                notifications.notifyRole("MANAGER", "Overdue project",
                        "Project '" + project.getName() + "' passed its deadline.",
                        "PROJECT_OVERDUE", "projects");
                project.setOverdueNotificationSent(true);
            } else if (!project.getDueDate().isBefore(today) && !project.getDueDate().isAfter(limit)
                    && !project.isDeadlineNotificationSent()) {
                notifications.notifyEmployeeNames(project.getTeam(), "Project deadline approaching",
                        "Project '" + project.getName() + "' is due on " + project.getDueDate() + ".",
                        "PROJECT_DEADLINE", "projects");
                notifications.notifyRole("MANAGER", "Project deadline approaching",
                        "Project '" + project.getName() + "' is due on " + project.getDueDate() + ".",
                        "PROJECT_DEADLINE", "projects");
                project.setDeadlineNotificationSent(true);
            }
        }
    }
}
