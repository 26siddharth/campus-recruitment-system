package com.campus.recruitment.controller;

import com.campus.recruitment.dto.*;
import com.campus.recruitment.service.StudentService;
import com.campus.recruitment.security.UserPrincipal;
import com.campus.recruitment.entity.DocumentType;
import com.campus.recruitment.entity.EducationLevel;

import java.io.IOException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/students")
@RequiredArgsConstructor
public class StudentController {

    private final StudentService studentService;

    @GetMapping("/profile")
    public ResponseEntity<StudentProfileDto> getProfile(@AuthenticationPrincipal UserDetails userDetails) {
        Long userId = getUserId(userDetails);
        return ResponseEntity.ok(studentService.getProfile(userId));
    }

    @PutMapping("/profile")
    public ResponseEntity<StudentProfileDto> updateProfile(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody StudentProfileUpdateDto dto) {
        Long userId = getUserId(userDetails);
        return ResponseEntity.ok(studentService.updateProfile(userId, dto));
    }

    @PostMapping("/resume")
    public ResponseEntity<String> uploadResume(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam("file") MultipartFile file) throws IOException {
        Long userId = getUserId(userDetails);
        String path = studentService.uploadResume(userId, file);
        return ResponseEntity.ok(path);
    }

    @PostMapping("/documents/upload")
    public ResponseEntity<StudentDocumentDto> uploadDocument(
        @AuthenticationPrincipal UserDetails userDetails,
        @RequestParam("type") DocumentType type,
        @RequestParam("file") MultipartFile file) throws IOException {

    Long userId = getUserId(userDetails);
    return ResponseEntity.ok(studentService.uploadDocument(userId, type, file));
    }

    @GetMapping("/documents")
    public ResponseEntity<List<StudentDocumentDto>> getMyDocuments(
    @AuthenticationPrincipal UserDetails userDetails) {
    Long userId = getUserId(userDetails);
    return ResponseEntity.ok(studentService.getMyDocuments(userId));
}


    @DeleteMapping("/documents/{documentId}")
    public ResponseEntity<String> deleteMyDocument(
        @AuthenticationPrincipal UserDetails userDetails,
        @PathVariable Long documentId) {
    Long userId = getUserId(userDetails);
    studentService.deleteMyDocument(userId, documentId);
    return ResponseEntity.ok("Document deleted successfully");
}

    @GetMapping("/drives")
    public ResponseEntity<Page<DriveDto>> getEligibleDrives(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) String sortDir,
            @RequestParam(required = false) String search) {
        Long userId = getUserId(userDetails);
        return ResponseEntity.ok(studentService.getEligibleDrives(userId, page, size, sortBy, sortDir, search));
    }

    @PostMapping("/drives/{driveId}/apply")
    public ResponseEntity<ApplicationDto> applyForDrive(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long driveId) {
        Long userId = getUserId(userDetails);
        return ResponseEntity.ok(studentService.applyForDrive(userId, driveId));
    }

    @GetMapping("/applications")
    public ResponseEntity<List<ApplicationDto>> getMyApplications(@AuthenticationPrincipal UserDetails userDetails) {
        Long userId = getUserId(userDetails);
        return ResponseEntity.ok(studentService.getMyApplications(userId));
    }

    @GetMapping("/placements")
    public ResponseEntity<List<PlacementDto>> getPlacementHistory(@AuthenticationPrincipal UserDetails userDetails) {
        Long userId = getUserId(userDetails);
        return ResponseEntity.ok(studentService.getPlacementHistory(userId));
    }

    private Long getUserId(UserDetails userDetails) {
        return ((UserPrincipal) userDetails).getUserId();
    }
 
      
    @PostMapping("/education")
    public ResponseEntity<?> addEducation(
        @AuthenticationPrincipal UserDetails userDetails,
        @RequestBody EducationRequestDto dto) {

    Long userId = getUserId(userDetails);

    var edu = studentService.addEducation(
            userId,
            dto.getLevel(),
            dto.getInstitute(),
            dto.getCourseName(),
            dto.getScoreType(),
            dto.getScoreValue(),
            dto.getYear()
    );

    return ResponseEntity.ok(edu);
}



     @GetMapping("/education")
public ResponseEntity<?> getEducation(@AuthenticationPrincipal UserDetails userDetails) {
    Long userId = getUserId(userDetails);
    return ResponseEntity.ok(studentService.getMyEducation(userId));
}

    @DeleteMapping("/education/{educationId}")
public ResponseEntity<String> deleteEducation(
        @AuthenticationPrincipal UserDetails userDetails,
        @PathVariable Long educationId) {

    Long userId = getUserId(userDetails);
    studentService.deleteEducation(userId, educationId);

    return ResponseEntity.ok("Education deleted successfully");
}





}