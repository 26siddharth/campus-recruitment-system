package com.campus.recruitment.dto;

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
public class PlacementDto {

    private Long id;
    private Long studentId;
    private String studentName;
    private String companyName;
    private String jobTitle;
    private BigDecimal packageAmount;
    private LocalDate placementDate;
}
