package com.campus.recruitment.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentProfileForCompanyDto {

    private Long id;
    private String fullName;
    private String email;
    //private String phone;
    private String branch;
    private Double cgpa;
    private Integer backlogs;
    private String resumePath;
    private List<StudentDocumentDto> documents;
}