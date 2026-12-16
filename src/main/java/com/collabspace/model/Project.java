package com.collabspace.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;

@Entity
@Table(name = "projects")
public class Project {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotBlank private String name;
    private String description;
    private String manager;
    private String team;
    private LocalDate startDate;
    private LocalDate dueDate;
    private int progress;
    private String status = "PLANNING";
    private boolean deadlineNotificationSent = false;
    private boolean overdueNotificationSent = false;

    public Project() {}
    public Long getId(){return id;} public void setId(Long v){id=v;}
    public String getName(){return name;} public void setName(String v){name=v;}
    public String getDescription(){return description;} public void setDescription(String v){description=v;}
    public String getManager(){return manager;} public void setManager(String v){manager=v;}
    public String getTeam(){return team;} public void setTeam(String v){team=v;}
    public LocalDate getStartDate(){return startDate;} public void setStartDate(LocalDate v){startDate=v;}
    public LocalDate getDueDate(){return dueDate;} public void setDueDate(LocalDate v){dueDate=v;}
    public int getProgress(){return progress;} public void setProgress(int v){progress=v;}
    public String getStatus(){return status;} public void setStatus(String v){status=v;}
    public boolean isDeadlineNotificationSent(){return deadlineNotificationSent;} public void setDeadlineNotificationSent(boolean v){deadlineNotificationSent=v;}
    public boolean isOverdueNotificationSent(){return overdueNotificationSent;} public void setOverdueNotificationSent(boolean v){overdueNotificationSent=v;}
}
