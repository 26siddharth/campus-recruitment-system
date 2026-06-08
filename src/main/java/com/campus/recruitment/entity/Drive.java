package com.campus.recruitment.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "drives")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Drive {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    private CompanyDetails company;

    @Column(name = "job_title", nullable = false)
    private String jobTitle;

    @Column(name = "job_description", length = 2000)
    private String jobDescription;

    @Column(name = "required_skills", length = 500)
    private String requiredSkills;

    @Column(name = "min_cgpa")
    private Double minCgpa;

    @Column(name = "eligible_branches", length = 500)
    private String eligibleBranches; // comma-separated e.g. "CSE,ECE,IT"

    @Column(name = "max_backlogs")
    private Integer maxBacklogs = 0;

    @Column(name = "package_offered", precision = 10, scale = 2)
    private BigDecimal packageOffered;

    @Column(name = "drive_date")
    private LocalDate driveDate;

    @Column(name = "published")
    private Boolean published = true;

    @OneToMany(mappedBy = "drive", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Application> applications = new ArrayList<>();

    @Column(name = "eligible_batch")
    private String eligibleBatch; // e.g. "2024,2025,2026"


    //@Column(name = "eligible_batch")
    //private String eligibleBatch;
}
