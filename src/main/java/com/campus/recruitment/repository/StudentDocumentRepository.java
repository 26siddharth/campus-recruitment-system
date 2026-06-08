package com.campus.recruitment.repository;

import com.campus.recruitment.entity.DocumentType;
import com.campus.recruitment.entity.StudentDocument;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StudentDocumentRepository extends JpaRepository<StudentDocument, Long> {

    List<StudentDocument> findByStudentId(Long studentId);

    Optional<StudentDocument> findByStudentIdAndDocumentType(Long studentId, DocumentType documentType);
}