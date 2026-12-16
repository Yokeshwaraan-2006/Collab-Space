    package com.collabspace.model;

    import jakarta.persistence.*;
    import jakarta.validation.constraints.*;
    import java.time.LocalDateTime;

    @Entity
    @Table(name = "employees")
    public class Employee {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;
        @NotBlank private String name;
        @Email @NotBlank @Column(unique = true) private String email;
        private String department;
        private String designation;
        @Column(length = 1000) private String skills;
        @Min(0) private int experienceYears;
        @Min(0) @Max(100) private int workload;
        private String status = "ACTIVE";
        private LocalDateTime createdAt = LocalDateTime.now();

        public Employee() {}
        public Long getId(){return id;} public void setId(Long v){id=v;}
        public String getName(){return name;} public void setName(String v){name=v;}
        public String getEmail(){return email;} public void setEmail(String v){email=v;}
        public String getDepartment(){return department;} public void setDepartment(String v){department=v;}
        public String getDesignation(){return designation;} public void setDesignation(String v){designation=v;}
        public String getSkills(){return skills;} public void setSkills(String v){skills=v;}
        public int getExperienceYears(){return experienceYears;} public void setExperienceYears(int v){experienceYears=v;}
        public int getWorkload(){return workload;} public void setWorkload(int v){workload=v;}
        public String getStatus(){return status;} public void setStatus(String v){status=v;}
        public LocalDateTime getCreatedAt(){return createdAt;} public void setCreatedAt(LocalDateTime v){createdAt=v;}
    }
