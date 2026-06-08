package com.campus.recruitment.repository;

import com.campus.recruitment.entity.Application;
import com.campus.recruitment.entity.ApplicationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ApplicationRepository extends JpaRepository<Application, Long> {

    List<Application> findByStudentId(Long studentId);

    List<Application> findByDriveId(Long driveId);

    Optional<Application> findByStudentIdAndDriveId(Long studentId, Long driveId);

    boolean existsByStudentIdAndDriveId(Long studentId, Long driveId);

    List<Application> findByDriveIdAndStatus(Long driveId, ApplicationStatus status);
}
