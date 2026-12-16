package com.collabspace.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "notifications")
public class Notification {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long recipientUserId;
    private String recipientRole;
    private String title;
    @Column(length = 1000) private String message;
    private String type;
    private String targetPage;
    private boolean isRead = false;
    private LocalDateTime createdAt = LocalDateTime.now();

    public Notification() {}
    public Long getId(){ return id; }
    public void setId(Long v){ id=v; }
    public Long getRecipientUserId(){ return recipientUserId; }
    public void setRecipientUserId(Long v){ recipientUserId=v; }
    public String getRecipientRole(){ return recipientRole; }
    public void setRecipientRole(String v){ recipientRole=v; }
    public String getTitle(){ return title; }
    public void setTitle(String v){ title=v; }
    public String getMessage(){ return message; }
    public void setMessage(String v){ message=v; }
    public String getType(){ return type; }
    public void setType(String v){ type=v; }
    public String getTargetPage(){ return targetPage; }
    public void setTargetPage(String v){ targetPage=v; }
    public boolean isRead(){ return isRead; }
    public void setRead(boolean v){ isRead=v; }
    public LocalDateTime getCreatedAt(){ return createdAt; }
    public void setCreatedAt(LocalDateTime v){ createdAt=v; }
}
