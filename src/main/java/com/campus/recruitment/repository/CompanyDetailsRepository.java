package com.campus.recruitment.repository;

import com.campus.recruitment.entity.CompanyDetails;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CompanyDetailsRepository extends JpaRepository<CompanyDetails, Long> {

    Optional<CompanyDetails> findByUserId(Long userId);
}
