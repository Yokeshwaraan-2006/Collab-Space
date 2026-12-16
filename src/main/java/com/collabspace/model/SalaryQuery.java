package com.collabspace.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;

@Entity
@Table(name = "salary_queries")
public class SalaryQuery {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotBlank private String employeeName;
    private String category;
    @NotBlank private String subject;
    @Column(length = 2000) private String description;
    private String status = "OPEN";
    private String response;
    private LocalDateTime createdAt = LocalDateTime.now();

    public SalaryQuery() {}
    public Long getId(){return id;} public void setId(Long v){id=v;}
    public String getEmployeeName(){return employeeName;} public void setEmployeeName(String v){employeeName=v;}
    public String getCategory(){return category;} public void setCategory(String v){category=v;}
    public String getSubject(){return subject;} public void setSubject(String v){subject=v;}
    public String getDescription(){return description;} public void setDescription(String v){description=v;}
    public String getStatus(){return status;} public void setStatus(String v){status=v;}
    public String getResponse(){return response;} public void setResponse(String v){response=v;}
    public LocalDateTime getCreatedAt(){return createdAt;} public void setCreatedAt(LocalDateTime v){createdAt=v;}
}
