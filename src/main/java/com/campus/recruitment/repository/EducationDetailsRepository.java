package com.campus.recruitment.repository;

import com.campus.recruitment.entity.EducationDetails;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EducationDetailsRepository extends JpaRepository<EducationDetails, Long> {

    List<EducationDetails> findByStudentId(Long studentId);

}