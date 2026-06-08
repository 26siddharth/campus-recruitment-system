package com.campus.recruitment.dto;

import com.campus.recruitment.entity.DocumentStatus;
import com.campus.recruitment.entity.DocumentType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentDocumentDto {
    private Long id;
    private DocumentType documentType;
    private String fileName;
    private String filePath;
    private DocumentStatus status;
    private String adminRemark;
    private LocalDateTime uploadedAt;
}