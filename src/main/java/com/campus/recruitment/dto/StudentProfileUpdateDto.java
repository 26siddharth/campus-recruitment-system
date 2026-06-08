package com.campus.recruitment.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentProfileUpdateDto {

    @Size(min = 2, max = 100)
    private String name;

    private String branch;

    @DecimalMin("0.0") @DecimalMax("10.0")
    private Double cgpa;

    @Size(max = 1000)
    private String skills;

    private Integer backlogs;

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
