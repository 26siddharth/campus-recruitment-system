package com.campus.recruitment.service;

import com.campus.recruitment.dto.*;
import com.campus.recruitment.entity.*;
import com.campus.recruitment.exception.BadRequestException;
import com.campus.recruitment.exception.ResourceNotFoundException;
import com.campus.recruitment.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import java.io.IOException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final StudentDetailsRepository studentDetailsRepository;
    private final CompanyDetailsRepository companyDetailsRepository;
    private final DriveRepository driveRepository;
    private final ApplicationRepository applicationRepository;
    private final PlacementRepository placementRepository;
    private final PasswordEncoder passwordEncoder;
    private final StudentDocumentRepository studentDocumentRepository;
    private final EducationDetailsRepository educationDetailsRepository;

    public List<UserDto> getStudents() {
    List<StudentDetails> students = studentDetailsRepository.findAll();

    return students.stream().map(s -> {

        List<StudentDocument> docs = studentDocumentRepository.findByStudentId(s.getId());

        String verificationStatus = "PENDING";

        if (!docs.isEmpty()) {
            boolean allVerified = docs.stream().allMatch(d -> d.getStatus() == DocumentStatus.VERIFIED);
            boolean anyRejected = docs.stream().anyMatch(d -> d.getStatus() == DocumentStatus.REJECTED);

            if (anyRejected) verificationStatus = "REJECTED";
            else if (allVerified) verificationStatus = "VERIFIED";
        }

        return UserDto.builder()
                .id(s.getId())
                .name(s.getUser().getName())
                .email(s.getUser().getEmail())
                .approved(s.getUser().getApproved())
                .branch(s.getBranch())
                .batch(s.getBatch())
                .verificationStatus(verificationStatus)
                .build();

    }).collect(Collectors.toList());
}

    public List<CompanyListDto> getCompanies() {
        return companyDetailsRepository.findAll().stream()
                .map(cd -> CompanyListDto.builder()
                        .id(cd.getId())
                        .companyName(cd.getCompanyName() != null ? cd.getCompanyName() : cd.getUser().getName())
                        .email(cd.getUser().getEmail())
                        .build())
                .collect(Collectors.toList());
    }

    @Transactional
    public void publishDrive(Long driveId) {
        Drive drive = driveRepository.findById(driveId)
                .orElseThrow(() -> new ResourceNotFoundException("Drive", driveId));
        drive.setPublished(true);
        driveRepository.save(drive);
    }

    @Transactional
    public UserDto createCompany(AdminCompanyCreateDto dto) {
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new BadRequestException("Email already registered");
        }
        User user = User.builder()
                .name(dto.getName())
                .email(dto.getEmail())
                .password(passwordEncoder.encode(dto.getPassword()))
                .role(Role.COMPANY)
                .approved(true)
                .build();
        user = userRepository.save(user);
        CompanyDetails cd = CompanyDetails.builder()
                .user(user)
                .companyName(dto.getCompanyName() != null ? dto.getCompanyName() : dto.getName())
                .website(dto.getWebsite())
                .description(dto.getDescription())
                .build();
        companyDetailsRepository.save(cd);
        return UserDto.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole())
                .approved(user.getApproved())
                .build();
    }

    @Transactional
    public DriveDto createDrive(AdminDriveCreateDto dto) {
        CompanyDetails company = companyDetailsRepository.findById(dto.getCompanyId())
                .orElseThrow(() -> new ResourceNotFoundException("Company", dto.getCompanyId()));
        Drive drive = Drive.builder()
                .company(company)
                .jobTitle(dto.getJobTitle())
                .jobDescription(dto.getJobDescription())
                .requiredSkills(dto.getRequiredSkills())
                .minCgpa(dto.getMinCgpa())
                .eligibleBranches(dto.getEligibleBranches())
                .eligibleBatch(dto.getEligibleBatch())
                .maxBacklogs(dto.getMaxBacklogs() != null ? dto.getMaxBacklogs() : 0)
                .packageOffered(dto.getPackageOffered())
                .driveDate(dto.getDriveDate())
                .published(true)
                .build();
        drive = driveRepository.save(drive);
        return DriveDto.builder()
                .id(drive.getId())
                .companyId(drive.getCompany().getId())
                .companyName(drive.getCompany().getCompanyName())
                .jobTitle(drive.getJobTitle())
                .jobDescription(drive.getJobDescription())
                .requiredSkills(drive.getRequiredSkills())
                .minCgpa(drive.getMinCgpa())
                .eligibleBranches(drive.getEligibleBranches())
                .maxBacklogs(drive.getMaxBacklogs())
                .packageOffered(drive.getPackageOffered())
                .driveDate(drive.getDriveDate())
                .published(drive.getPublished())
                .build();
    }

    public List<UserDto> getPendingApprovals(Role role) {
        List<User> users = role != null
                ? userRepository.findByRoleAndApproved(role, false)
                : userRepository.findByApprovedFalseAndRoleNot(Role.ADMIN);
        return users.stream().map(u -> UserDto.builder()
                .id(u.getId())
                .name(u.getName())
                .email(u.getEmail())
                .role(u.getRole())
                .approved(u.getApproved())
                .build()).collect(Collectors.toList());
    }

    @Transactional
    public UserDto approveUser(Long userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("User", userId));
        user.setApproved(true);
        userRepository.save(user);
        return UserDto.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole())
                .approved(user.getApproved())
                .build();
    }

    public List<DriveDto> getAllDrives() {
        return driveRepository.findAll(Sort.by(Sort.Direction.DESC, "driveDate")).stream()
                .map(d -> DriveDto.builder()
                        .id(d.getId())
                        .companyId(d.getCompany().getId())
                        .companyName(d.getCompany().getCompanyName())
                        .jobTitle(d.getJobTitle())
                        .jobDescription(d.getJobDescription())
                        .requiredSkills(d.getRequiredSkills())
                        .minCgpa(d.getMinCgpa())
                        .eligibleBranches(d.getEligibleBranches())
                        .maxBacklogs(d.getMaxBacklogs())
                        .packageOffered(d.getPackageOffered())
                        .driveDate(d.getDriveDate())
                        .published(d.getPublished())
                        .appliedCount(applicationRepository.findAll().stream()
                        .filter(a -> a.getDrive().getId().equals(d.getId()))
                        .count())
                        .selectedCount(applicationRepository.findAll().stream()
                        .filter(a -> a.getDrive().getId().equals(d.getId()) && a.getStatus() == ApplicationStatus.SELECTED)
                        .count())
                        .build())
                .collect(Collectors.toList());
    }

public List<ApplicationDto> getAllApplications() {
    return applicationRepository.findAll().stream()
            .map(a -> {
                boolean isPlacedForThisDrive = placementRepository.findAll().stream()
                        .anyMatch(p ->
                                p.getStudent().getId().equals(a.getStudent().getId()) &&
                                p.getDrive().getId().equals(a.getDrive().getId())
                        );

                ApplicationStatus finalStatus = isPlacedForThisDrive
                        ? ApplicationStatus.SELECTED
                        : a.getStatus();

                return ApplicationDto.builder()
                        .id(a.getId())
                        .studentId(a.getStudent().getId())
                        .studentName(a.getStudent().getUser().getName())
                        .studentEmail(a.getStudent().getUser().getEmail())
                        .branch(a.getStudent().getBranch())
                        .cgpa(a.getStudent().getCgpa())
                        .driveId(a.getDrive().getId())
                        .driveTitle(a.getDrive().getJobTitle())
                        .companyName(a.getDrive().getCompany().getCompanyName())
                        .packageAmount(a.getDrive().getPackageOffered() != null
                                ? a.getDrive().getPackageOffered().doubleValue()
                                : null)
                        .status(finalStatus)
                        .appliedAt(a.getAppliedAt())
                        .build();
            })
            .collect(Collectors.toList());
}

    public AdminReportDto getReport() {
        long totalStudents = userRepository.findByRole(Role.STUDENT).stream().filter(User::getApproved).count();
        long totalPlaced = placementRepository.count();
        long totalCompanies = userRepository.findByRole(Role.COMPANY).stream().filter(User::getApproved).count();
        long totalDrives = driveRepository.count();
        BigDecimal highest = placementRepository.findAllByOrderByPackageAmountDesc().stream()
                .map(Placement::getPackageAmount)
                .filter(Objects::nonNull)
                .max(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);

        Map<String, Double> branchWise = new HashMap<>();
        List<StudentDetails> allStudents = studentDetailsRepository.findAll();
        for (StudentDetails s : allStudents) {
            if (s.getUser().getApproved()) {
                String branch = s.getBranch() != null ? s.getBranch().trim().toUpperCase() : "OTHER";
                branchWise.putIfAbsent(branch, 0.0);
                long count = branchWise.get(branch).longValue();
                branchWise.put(branch, count + 1.0);
            }
        }
        List<Placement> placements = placementRepository.findAll();
        for (Placement p : placements) {
            String branch = p.getStudent().getBranch() != null ? p.getStudent().getBranch().trim().toUpperCase() : "OTHER";
            if (branchWise.containsKey(branch)) {
                double total = branchWise.get(branch);
                double placed = placements.stream().filter(pl -> (pl.getStudent().getBranch() != null ? pl.getStudent().getBranch().trim().toUpperCase() : "OTHER").equals(branch)).count();
                branchWise.put(branch, total > 0 ? (placed / total) * 100 : 0);
            }
        }
        // Fix: branch-wise % = placed in branch / total in branch * 100
        Map<String, Double> branchPercent = new HashMap<>();
        for (StudentDetails s : allStudents) {
            if (!s.getUser().getApproved()) continue;
            String branch = s.getBranch() != null ? s.getBranch().trim().toUpperCase() : "OTHER";
        long totalInBranch = allStudents.stream()
                .filter(st -> st.getUser().getApproved()
                && (st.getBranch() != null ? st.getBranch().trim().toUpperCase() : "OTHER").equals(branch))
                .count();
        long placedInBranch = placements.stream()
        .filter(pl -> (pl.getStudent().getBranch() != null ? pl.getStudent().getBranch().trim().toUpperCase() : "OTHER").equals(branch))
        .count();            
        branchPercent.put(branch, totalInBranch > 0 ? (placedInBranch * 100.0 / totalInBranch) : 0.0);
        }

        List<DriveDto> recentDrives = driveRepository.findAll(PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "driveDate"))).stream()
                .map(d -> DriveDto.builder()
                        .id(d.getId())
                        .companyName(d.getCompany().getCompanyName())
                        .jobTitle(d.getJobTitle())
                        .packageOffered(d.getPackageOffered())
                        .driveDate(d.getDriveDate())
                        .build())
                .collect(Collectors.toList());
        

        Map<String, Long> yearWisePlacements = placementRepository.findAll().stream()
        .collect(Collectors.groupingBy(
                p -> String.valueOf(p.getStudent().getBatch()),
                Collectors.counting()
        ));

        
        return AdminReportDto.builder()
                .totalStudents(totalStudents)
                .totalPlaced(totalPlaced)
                .totalCompanies(totalCompanies)
                .totalDrives(totalDrives)
                .highestPackage(highest)
                .branchWisePlacementPercent(branchPercent)
                .yearWisePlacements(yearWisePlacements)
                .recentDrives(recentDrives)
                .build();
    }

    public List<UserDto> getUsersByRole(Role role) {
        List<User> users = role != null ? userRepository.findByRole(role) : userRepository.findAll();
        return users.stream()
                .map(u -> UserDto.builder()
                        .id(u.getId())
                        .name(u.getName())
                        .email(u.getEmail())
                        .role(u.getRole())
                        .approved(u.getApproved())
                        .build())
                .collect(Collectors.toList());
    }

@Transactional
public ApplicationDto updateApplicationStatus(Long applicationId, ApplicationStatus status) {
    Application app = applicationRepository.findById(applicationId)
            .orElseThrow(() -> new ResourceNotFoundException("Application", applicationId));

    Long studentId = app.getStudent().getId();
    Long driveId = app.getDrive().getId();

  if (status != ApplicationStatus.SELECTED) {
    placementRepository.findByStudentId(studentId)
            .ifPresent(placementRepository::delete);

        placementRepository.flush();
}

    app.setStatus(status);
    Application savedApp = applicationRepository.save(app);

    return ApplicationDto.builder()
            .id(savedApp.getId())
            .studentId(savedApp.getStudent().getId())
            .studentName(savedApp.getStudent().getUser().getName())
            .studentEmail(savedApp.getStudent().getUser().getEmail())
            .branch(savedApp.getStudent().getBranch())
            .cgpa(savedApp.getStudent().getCgpa())
            .driveId(savedApp.getDrive().getId())
            .driveTitle(savedApp.getDrive().getJobTitle())
            .companyName(savedApp.getDrive().getCompany().getCompanyName())
            .packageAmount(savedApp.getDrive().getPackageOffered() != null
                    ? savedApp.getDrive().getPackageOffered().doubleValue()
                    : null)
            .status(savedApp.getStatus())
            .appliedAt(savedApp.getAppliedAt())
            .build();
}


    @Transactional
public PlacementDto markPlaced(Long applicationId) {
    Application app = applicationRepository.findById(applicationId)
            .orElseThrow(() -> new ResourceNotFoundException("Application", applicationId));

    StudentDetails student = app.getStudent();
    Drive drive = app.getDrive();

    Optional<Placement> existingPlacement = placementRepository.findByStudentId(student.getId());

    if (existingPlacement.isPresent()) {
        double oldPackage = existingPlacement.get().getPackageAmount().doubleValue();
        double newPackage = drive.getPackageOffered().doubleValue();

        if (newPackage < oldPackage * 2) {
            throw new BadRequestException("Student already placed and new package is not double the previous package");
        }

        placementRepository.delete(existingPlacement.get());
    }

    // update current application status to SELECTED
    app.setStatus(ApplicationStatus.SELECTED);
    applicationRepository.save(app);

    Placement placement = Placement.builder()
            .student(student)
            .drive(drive)
            .packageAmount(drive.getPackageOffered())
            .placementDate(LocalDate.now())
            .build();

    placement = placementRepository.save(placement);

    return PlacementDto.builder()
            .id(placement.getId())
            .studentId(student.getId())
            .studentName(student.getUser().getName())
            .companyName(drive.getCompany().getCompanyName())
            .jobTitle(drive.getJobTitle())
            .packageAmount(placement.getPackageAmount())
            .placementDate(placement.getPlacementDate())
            .build();
}

public Map<String, Object> getStudentDetails(Long studentId) {

    StudentDetails student = studentDetailsRepository.findById(studentId)
            .orElseThrow(() -> new ResourceNotFoundException("Student", studentId));

    Map<String, Object> result = new HashMap<>();

    result.put("name", student.getUser().getName());
    result.put("email", student.getUser().getEmail());
    result.put("branch", student.getBranch());
    result.put("batch", student.getBatch());
    result.put("cgpa", student.getCgpa());
    result.put("backlogs", student.getBacklogs());
    result.put("resumePath", student.getResumePath() != null ? "/uploads/resumes/" + student.getResumePath() : null);

    // 🔥 Fetch documents
    List<StudentDocument> documents = studentDocumentRepository.findByStudentId(studentId);

    List<Map<String, Object>> docList = new ArrayList<>();

    for (StudentDocument d : documents) {
        Map<String, Object> docMap = new HashMap<>();
        docMap.put("id", d.getId());
        docMap.put("documentType", d.getDocumentType());
        docMap.put("filePath", d.getFilePath());
        docMap.put("status", d.getStatus());
        docMap.put("adminRemark", d.getAdminRemark());
        docList.add(docMap);
    }

    result.put("documents", docList);
    result.put("education", educationDetailsRepository.findByStudentId(studentId));
    return result;
}
   @Transactional
public void verifyDocument(Long documentId) {
    StudentDocument document = studentDocumentRepository.findById(documentId)
            .orElseThrow(() -> new ResourceNotFoundException("Document", documentId));

    document.setStatus(DocumentStatus.VERIFIED);
    studentDocumentRepository.save(document);
}

@Transactional
public void rejectDocument(Long documentId, String remark) {
    StudentDocument document = studentDocumentRepository.findById(documentId)
            .orElseThrow(() -> new ResourceNotFoundException("Document", documentId));

    document.setStatus(DocumentStatus.REJECTED);
    document.setAdminRemark(remark);
    studentDocumentRepository.save(document);
}

public boolean areAllDocumentsVerified(Long studentId) {
    List<StudentDocument> docs = studentDocumentRepository.findByStudentId(studentId);

    if (docs.isEmpty()) return false;

    return docs.stream()
            .allMatch(d -> d.getStatus() == DocumentStatus.VERIFIED);
}
  
     @Transactional
public void deleteDrive(Long driveId) {
    Drive drive = driveRepository.findById(driveId)
            .orElseThrow(() -> new ResourceNotFoundException("Drive", driveId));

    driveRepository.delete(drive);
}

     @Transactional
public void deleteStudent(Long studentId) {

    StudentDetails student = studentDetailsRepository.findById(studentId)
            .orElseThrow(() -> new ResourceNotFoundException("Student", studentId));

    // 1. delete placements
    placementRepository.deleteByStudentId(studentId);

    // 2. delete applications
    applicationRepository.deleteAll(
            applicationRepository.findAll().stream()
                    .filter(a -> a.getStudent().getId().equals(studentId))
                    .collect(Collectors.toList())
    );

    // 3. delete documents
    studentDocumentRepository.deleteAll(
            studentDocumentRepository.findByStudentId(studentId)
    );

    // 4. delete education details
    educationDetailsRepository.deleteAll(
            educationDetailsRepository.findByStudentId(studentId)
    );

    // 5. delete student details
    studentDetailsRepository.delete(student);

    // 6. delete user (login)
    userRepository.delete(student.getUser());
}


public ResponseEntity<byte[]> exportReport() throws IOException {
    AdminReportDto report = getReport();

    StringBuilder sb = new StringBuilder();

    sb.append("Campus Recruitment Report\n");
    sb.append("========================\n\n");

    sb.append("Total Students,").append(report.getTotalStudents()).append("\n");
    sb.append("Total Placed,").append(report.getTotalPlaced()).append("\n");
    sb.append("Total Companies,").append(report.getTotalCompanies()).append("\n");
    sb.append("Total Drives,").append(report.getTotalDrives()).append("\n");
    sb.append("Highest Package,").append(report.getHighestPackage()).append("\n\n");

    sb.append("Branch-wise Placement Percentage\n");
    sb.append("Branch,Percentage\n");
    if (report.getBranchWisePlacementPercent() != null) {
        report.getBranchWisePlacementPercent().forEach((branch, percent) ->
                sb.append(branch).append(",").append(percent).append("\n"));
    }

    sb.append("\nYear-wise Placements\n");
    sb.append("Year,Placed Count\n");
    if (report.getYearWisePlacements() != null) {
        report.getYearWisePlacements().forEach((year, count) ->
                sb.append(year).append(",").append(count).append("\n"));
    }

    byte[] data = sb.toString().getBytes();

    return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=placement_report.csv")
            .contentType(MediaType.APPLICATION_OCTET_STREAM)
            .body(data);
}


}
