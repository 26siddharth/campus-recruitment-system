package com.campus.recruitment.dto;

import com.campus.recruitment.entity.EducationLevel;
import com.campus.recruitment.entity.ScoreType;
import com.campus.recruitment.entity.ScoreType;

import lombok.Data;

@Data
public class EducationRequestDto {
    private EducationLevel level;
    private String institute;
    private Double percentage;
    private Integer year;

    private ScoreType scoreType;
    private Double scoreValue;
     private String courseName; 
}