package com.collabspace.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;

@Entity
@Table(name = "tasks")
public class TaskItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotBlank private String title;
    private String description;
    private String projectName;
    private String assignee;
    private String requiredSkills;
    private String priority = "MEDIUM";
    private String status = "TODO";
    private LocalDate dueDate;
    private int progress;
    private boolean deadlineNotificationSent = false;
    private boolean overdueNotificationSent = false;

    public TaskItem() {}
    public Long getId(){return id;} public void setId(Long v){id=v;}
    public String getTitle(){return title;} public void setTitle(String v){title=v;}
    public String getDescription(){return description;} public void setDescription(String v){description=v;}
    public String getProjectName(){return projectName;} public void setProjectName(String v){projectName=v;}
    public String getAssignee(){return assignee;} public void setAssignee(String v){assignee=v;}
    public String getRequiredSkills(){return requiredSkills;} public void setRequiredSkills(String v){requiredSkills=v;}
    public String getPriority(){return priority;} public void setPriority(String v){priority=v;}
    public String getStatus(){return status;} public void setStatus(String v){status=v;}
    public LocalDate getDueDate(){return dueDate;} public void setDueDate(LocalDate v){dueDate=v;}
    public int getProgress(){return progress;} public void setProgress(int v){progress=v;}
    public boolean isDeadlineNotificationSent(){return deadlineNotificationSent;} public void setDeadlineNotificationSent(boolean v){deadlineNotificationSent=v;}
    public boolean isOverdueNotificationSent(){return overdueNotificationSent;} public void setOverdueNotificationSent(boolean v){overdueNotificationSent=v;}
}
