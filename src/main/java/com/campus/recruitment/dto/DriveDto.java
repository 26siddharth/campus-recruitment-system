package com.campus.recruitment.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DriveDto {

    private Long id;
    private Long companyId;
    private String companyName;
    private String jobTitle;
    private String jobDescription;
    private Double minCgpa;
    private String eligibleBranches;
    private Integer maxBacklogs;
    private BigDecimal packageOffered;
    private LocalDate driveDate;
    private Boolean published;
    private Boolean eligible; // for student: whether they can apply
    private boolean applied;
    private String requiredSkills;
    private String eligibilityReason;
    private List<String> eligibilityChecks;
    private String eligibleBatch;
    private long appliedCount;
    private long selectedCount;
    
}
