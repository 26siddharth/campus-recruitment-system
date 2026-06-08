package com.campus.recruitment.repository;

import com.campus.recruitment.entity.Drive;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface DriveRepository extends JpaRepository<Drive, Long> {

    List<Drive> findByCompanyId(Long companyId);

    Page<Drive> findByPublishedTrue(Pageable pageable);

    @Query("SELECT d FROM Drive d WHERE d.published = true AND " +
            "(:search IS NULL OR LOWER(d.jobTitle) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(d.company.companyName) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Drive> searchPublished(@Param("search") String search, Pageable pageable);
}
