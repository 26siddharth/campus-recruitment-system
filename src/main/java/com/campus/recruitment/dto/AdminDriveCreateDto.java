package com.campus.recruitment.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminDriveCreateDto {

    @NotNull(message = "Company ID is required")
    private Long companyId;

    @NotBlank(message = "Job title is required")
    private String jobTitle;

    private String jobDescription;
    
    private String requiredSkills;

    @DecimalMin("0.0") @DecimalMax("10.0")
    private Double minCgpa;

    private String eligibleBranches;

    private Integer maxBacklogs = 0;

    @NotNull
    private BigDecimal packageOffered;

    @NotNull
    private LocalDate driveDate;

    private String eligibleBatch;
}
