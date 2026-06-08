package com.campus.recruitment.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentProfileDto {

    private Long id;
    private Long userId;
    private String name;
    private String email;
    private String branch;
    private Double cgpa;
    private String skills;
    private Integer backlogs;
    private String resumePath;
    private Boolean approved;
    private String aadhaarNumber;
    private String panNumber;
    private String religion;
    private String caste;
    private String country;
    private String state;
    private String city;
    private String addressLine;
    private String pincode;
    private Integer batch;
    
    
    

}
