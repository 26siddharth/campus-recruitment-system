package com.campus.recruitment.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompanyListDto {

    private Long id;           // company_details.id
    private String companyName;
    private String email;      // user email
}
