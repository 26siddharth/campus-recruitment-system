package com.campus.recruitment.dto;

import com.campus.recruitment.entity.ApplicationStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApplicationDto {

    private Long id;
    private Long studentId;
    private String studentName;
    private String studentEmail;
    private String branch;
    private Double cgpa;
    private Long driveId;
    private String driveTitle;
    private String companyName;
    private ApplicationStatus status;
    private LocalDateTime appliedAt;
    private Double packageAmount;



}
