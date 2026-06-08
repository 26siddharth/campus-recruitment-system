package com.campus.recruitment.repository;

import com.campus.recruitment.entity.Placement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PlacementRepository extends JpaRepository<Placement, Long> {

    Optional<Placement> findByStudentId(Long studentId);

    boolean existsByStudentId(Long studentId);

    List<Placement> findAllByOrderByPackageAmountDesc();

    List<Placement> findAllByStudentIdAndDriveId(Long studentId, Long driveId);

    long deleteByStudentIdAndDriveId(Long studentId, Long driveId);

    long deleteByStudentId(Long studentId);

}
