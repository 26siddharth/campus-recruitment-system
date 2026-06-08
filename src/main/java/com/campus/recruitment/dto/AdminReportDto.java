package com.campus.recruitment.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminReportDto {

    private Long totalStudents;
    private Long totalPlaced;
    private Long totalCompanies;
    private Long totalDrives;
    private BigDecimal highestPackage;
    private Map<String, Double> branchWisePlacementPercent;
    private List<DriveDto> recentDrives;
    private Map<String, Long> yearWisePlacements;
}
