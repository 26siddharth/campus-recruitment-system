package com.campus.recruitment.controller;

import com.campus.recruitment.dto.*;
import com.campus.recruitment.entity.ApplicationStatus;
import com.campus.recruitment.entity.Role;
import com.campus.recruitment.service.AdminService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/students")
    public ResponseEntity<List<UserDto>> getStudents() {
        return ResponseEntity.ok(adminService.getStudents());
    }

    @GetMapping("/companies")
    public ResponseEntity<List<CompanyListDto>> getCompanies() {
        return ResponseEntity.ok(adminService.getCompanies());
    }

    @PutMapping("/drives/{id}/publish")
    public ResponseEntity<Void> publishDrive(@PathVariable Long id) {
        adminService.publishDrive(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/companies")
    public ResponseEntity<UserDto> createCompany(@Valid @RequestBody AdminCompanyCreateDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.createCompany(dto));
    }

    @PostMapping("/drives")
    public ResponseEntity<DriveDto> createDrive(@Valid @RequestBody AdminDriveCreateDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.createDrive(dto));
    }

    @GetMapping("/pending-approvals")
    public ResponseEntity<List<UserDto>> getPendingApprovals(@RequestParam(required = false) Role role) {
        return ResponseEntity.ok(adminService.getPendingApprovals(role));
    }

    @PostMapping("/users/{userId}/approve")
    public ResponseEntity<UserDto> approveUser(@PathVariable Long userId) {
        return ResponseEntity.ok(adminService.approveUser(userId));
    }

    @GetMapping("/drives")
    public ResponseEntity<List<DriveDto>> getAllDrives() {
        return ResponseEntity.ok(adminService.getAllDrives());
    }

    @GetMapping("/applications")
    public ResponseEntity<List<ApplicationDto>> getAllApplications() {
        return ResponseEntity.ok(adminService.getAllApplications());
    }

    @GetMapping("/report")
    public ResponseEntity<AdminReportDto> getReport() {
        return ResponseEntity.ok(adminService.getReport());
    }

    @GetMapping("/users")
    public ResponseEntity<List<UserDto>> getUsersByRole(@RequestParam(required = false) Role role) {
        return ResponseEntity.ok(adminService.getUsersByRole(role));
        
    }


    @PutMapping("/applications/{applicationId}/status")
    public ResponseEntity<ApplicationDto> updateApplicationStatus(
        @PathVariable Long applicationId,
        @RequestParam ApplicationStatus status) {
    return ResponseEntity.ok(adminService.updateApplicationStatus(applicationId, status));
    }

    @PostMapping("/applications/{applicationId}/place")
    public ResponseEntity<PlacementDto> markPlaced(@PathVariable Long applicationId) {
    return ResponseEntity.ok(adminService.markPlaced(applicationId));
    }

    @GetMapping("/students/{id}")
    public ResponseEntity<?> getStudentById(@PathVariable Long id) {
    return ResponseEntity.ok(adminService.getStudentDetails(id));
    }

    @PutMapping("/documents/{id}/verify")
    public ResponseEntity<?> verifyDocument(@PathVariable Long id) {
    adminService.verifyDocument(id);
    return ResponseEntity.ok("Document verified");
    }

    @PutMapping("/documents/{id}/reject")
    public ResponseEntity<?> rejectDocument(
        @PathVariable Long id,
        @RequestParam String remark) {
    adminService.rejectDocument(id, remark);
    return ResponseEntity.ok("Document rejected");
}

    @DeleteMapping("/drives/{id}")
public ResponseEntity<?> deleteDrive(@PathVariable Long id) {
    adminService.deleteDrive(id);
    return ResponseEntity.ok("Drive deleted successfully");
}
   @DeleteMapping("/students/{id}")
public ResponseEntity<?> deleteStudent(@PathVariable Long id) {
    adminService.deleteStudent(id);
    return ResponseEntity.ok("Student deleted successfully");
}

@GetMapping("/report/export")
public ResponseEntity<byte[]> exportReport() throws IOException {
    return adminService.exportReport();
}
}
