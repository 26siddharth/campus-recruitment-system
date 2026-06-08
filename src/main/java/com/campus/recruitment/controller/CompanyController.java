package com.campus.recruitment.controller;

import com.campus.recruitment.dto.*;
import com.campus.recruitment.security.UserPrincipal;
import com.campus.recruitment.service.CompanyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import com.campus.recruitment.dto.StudentProfileForCompanyDto;
import java.util.List;

@RestController
@RequestMapping("/api/companies")
@RequiredArgsConstructor
public class CompanyController {

    private final CompanyService companyService;
    

    @PostMapping("/drives")
    public ResponseEntity<DriveDto> createDrive(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody DriveCreateDto dto) {
        Long userId = ((UserPrincipal) userDetails).getUserId();
        return ResponseEntity.status(HttpStatus.CREATED).body(companyService.createDrive(userId, dto));
    }

    @GetMapping("/drives")
    public ResponseEntity<List<DriveDto>> getMyDrives(@AuthenticationPrincipal UserDetails userDetails) {
        Long userId = ((UserPrincipal) userDetails).getUserId();
        return ResponseEntity.ok(companyService.getMyDrives(userId));
    }

    @GetMapping("/drives/{driveId}")
    public ResponseEntity<DriveDto> getDrive(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long driveId) {
        Long userId = ((UserPrincipal) userDetails).getUserId();
        return ResponseEntity.ok(companyService.getDrive(driveId, userId));
    }

    @GetMapping("/drives/{driveId}/applicants")
    public ResponseEntity<List<ApplicationDto>> getApplicants(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long driveId) {
        Long userId = ((UserPrincipal) userDetails).getUserId();
        return ResponseEntity.ok(companyService.getApplicants(driveId, userId));
    }

    @PutMapping("/applications/{applicationId}/status")
    public ResponseEntity<ApplicationDto> updateApplicationStatus(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long applicationId,
            @Valid @RequestBody ApplicationStatusUpdateDto dto) {
        Long userId = ((UserPrincipal) userDetails).getUserId();
        return ResponseEntity.ok(companyService.updateApplicationStatus(applicationId, userId, dto));
    }
    @GetMapping("/students/{studentId}")
public ResponseEntity<StudentProfileForCompanyDto> getStudentProfile(@PathVariable Long studentId) {
    return ResponseEntity.ok(companyService.getStudentProfile(studentId));
}
}
