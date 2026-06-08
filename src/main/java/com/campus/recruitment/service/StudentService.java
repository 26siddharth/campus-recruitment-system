package com.campus.recruitment.service;

import com.campus.recruitment.dto.*;
import com.campus.recruitment.entity.*;
import com.campus.recruitment.exception.BadRequestException;
import com.campus.recruitment.exception.ResourceNotFoundException;
import com.campus.recruitment.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class StudentService {

    private final UserRepository userRepository;
    private final StudentDetailsRepository studentDetailsRepository;
    private final DriveRepository driveRepository;
    private final ApplicationRepository applicationRepository;
    private final PlacementRepository placementRepository;
    private final StudentDocumentRepository studentDocumentRepository;
    private final EducationDetailsRepository educationDetailsRepository;
    private final AdminService adminService;

    @Value("${file.upload-dir:uploads/resumes}")
    private String uploadDir;
    
    @Value("${file.upload-dir-docs:uploads/documents}")
    private String documentUploadDir;

    
    public StudentProfileDto getProfile(Long userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("User", userId));
        if (user.getRole() != Role.STUDENT) throw new BadRequestException("Not a student");
        StudentDetails sd = studentDetailsRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));
        return toProfileDto(user, sd);
    }

    @Transactional
    public StudentProfileDto updateProfile(Long userId, StudentProfileUpdateDto dto) {
        StudentDetails sd = studentDetailsRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));
        User user = sd.getUser();

        if (dto.getAadhaarNumber() != null && !dto.getAadhaarNumber().matches("\\d{12}")) {
         throw new BadRequestException("Aadhaar must be exactly 12 digits");
        }

        if (dto.getPanNumber() != null && !dto.getPanNumber().matches("^[A-Z]{5}[0-9]{4}[A-Z]{1}$")) {
        throw new BadRequestException("PAN format is invalid");
        }
        if (dto.getName() != null) user.setName(dto.getName());
        if (dto.getBranch() != null) sd.setBranch(dto.getBranch().trim().toUpperCase());
        if (dto.getCgpa() != null) sd.setCgpa(dto.getCgpa());
        if (dto.getSkills() != null) sd.setSkills(dto.getSkills());
        if (dto.getBacklogs() != null) sd.setBacklogs(dto.getBacklogs());
        if (dto.getAadhaarNumber() != null) sd.setAadhaarNumber(dto.getAadhaarNumber());
        if (dto.getPanNumber() != null) sd.setPanNumber(dto.getPanNumber());
        if (dto.getReligion() != null) sd.setReligion(dto.getReligion());
        if (dto.getCaste() != null) sd.setCaste(dto.getCaste());
        if (dto.getCountry() != null) sd.setCountry(dto.getCountry());
        if (dto.getState() != null) sd.setState(dto.getState());
        if (dto.getCity() != null) sd.setCity(dto.getCity());
        if (dto.getAddressLine() != null) sd.setAddressLine(dto.getAddressLine());
        if (dto.getPincode() != null) sd.setPincode(dto.getPincode());
        if (dto.getBatch() != null) sd.setBatch(dto.getBatch());



        userRepository.save(user);
        studentDetailsRepository.save(sd);
        return toProfileDto(user, sd);
    }

    public String uploadResume(Long userId, MultipartFile file) throws IOException {
        if (file.isEmpty()) {
    throw new BadRequestException("Please select a resume file");
}

String contentType = file.getContentType();
if (contentType == null || !contentType.equalsIgnoreCase("application/pdf")) {
    throw new BadRequestException("Only PDF resume is allowed");
}

if (file.getSize() > 2 * 1024 * 1024) {
    throw new BadRequestException("Resume size must be less than 2 MB");
}
        StudentDetails sd = studentDetailsRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));
        Path dir = Paths.get(uploadDir);
        if (!Files.exists(dir)) Files.createDirectories(dir);
        String filename = "resume_" + userId + "_" + System.currentTimeMillis() + "_" + file.getOriginalFilename();
        Path path = dir.resolve(filename);
        file.transferTo(path.toFile());
        sd.setResumePath(filename);
        studentDetailsRepository.save(sd);
return "/uploads/resumes/" + filename;    }
     
    public StudentDocumentDto uploadDocument(Long userId, DocumentType type, MultipartFile file) throws IOException {

    StudentDetails student = studentDetailsRepository.findByUserId(userId)
            .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));

    Path dir = Paths.get(documentUploadDir);
    if (!Files.exists(dir)) Files.createDirectories(dir);

    String filename = type.name() + "_" + userId + "_" + System.currentTimeMillis() + "_" + file.getOriginalFilename();

    Path path = dir.resolve(filename);
    file.transferTo(path.toFile());

    StudentDocument document = studentDocumentRepository
            .findByStudentIdAndDocumentType(student.getId(), type)
            .orElse(null);

    if (document == null) {
        document = StudentDocument.builder()
                .student(student)
                .documentType(type)
                .status(DocumentStatus.PENDING)
                .uploadedAt(LocalDateTime.now())
                .build();
    }

    document.setFileName(file.getOriginalFilename());
    document.setFilePath("/uploads/documents/" + filename);
    document.setStatus(DocumentStatus.PENDING);

    studentDocumentRepository.save(document);

    return StudentDocumentDto.builder()
            .id(document.getId())
            .documentType(document.getDocumentType())
            .fileName(document.getFileName())
            .filePath(document.getFilePath())
            .status(document.getStatus())
            .adminRemark(document.getAdminRemark())
            .uploadedAt(document.getUploadedAt())
            .build();
}

    public Page<DriveDto> getEligibleDrives(Long userId, int page, int size, String sortBy, String sortDir, String search) {
        StudentDetails student = studentDetailsRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));
        if (!student.getUser().getApproved()) {
            throw new BadRequestException("Account not approved yet");
        }
        // 🔥 check documents verified
        if (!adminService.areAllDocumentsVerified(student.getId())) {
           throw new BadRequestException("Documents not verified. You cannot apply.");
        }
        Sort sort = Sort.by(Sort.Direction.fromString(sortDir != null ? sortDir : "desc"), sortBy != null ? sortBy : "driveDate");
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Drive> drives = search != null && !search.trim().isEmpty()
                ? driveRepository.searchPublished(search.trim(), pageable)
                : driveRepository.findByPublishedTrue(pageable);
        return drives.map(d -> toDriveDto(d, student));
    }

    @Transactional
    public ApplicationDto applyForDrive(Long userId, Long driveId) {
        StudentDetails student = studentDetailsRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));
        if (!student.getUser().getApproved()) {
            throw new BadRequestException("Account not approved yet");
        }
        Drive drive = driveRepository.findById(driveId).orElseThrow(() -> new ResourceNotFoundException("Drive", driveId));
        if (applicationRepository.existsByStudentIdAndDriveId(student.getId(), driveId)) {
            throw new BadRequestException("Already applied for this drive");
        }
        var existingPlacement = placementRepository.findByStudentId(student.getId());

if (existingPlacement.isPresent()) {
    double oldPackage = existingPlacement.get().getPackageAmount().doubleValue();
    double newPackage = drive.getPackageOffered().doubleValue();

    if (newPackage < oldPackage * 2) {
        throw new BadRequestException(
            "Already placed. You can apply only if the new package is at least double your current package."
        );
    }
}
        // Eligibility
        if (student.getCgpa() == null || drive.getMinCgpa() != null && student.getCgpa() < drive.getMinCgpa()) {
            throw new BadRequestException("CGPA criteria not met. Required: " + drive.getMinCgpa());
        }
        if (student.getBacklogs() != null && drive.getMaxBacklogs() != null && student.getBacklogs() > drive.getMaxBacklogs()) {
            throw new BadRequestException("Backlogs exceed limit. Max allowed: " + drive.getMaxBacklogs());
        }
        if (drive.getEligibleBranches() != null && !drive.getEligibleBranches().trim().isEmpty()) {
            List<String> branches = Arrays.stream(drive.getEligibleBranches().split(","))
                    .map(String::trim).map(String::toUpperCase).collect(Collectors.toList());
            String studentBranch = student.getBranch() != null ? student.getBranch().trim().toUpperCase() : "";
            if (!branches.contains(studentBranch)) {
                throw new BadRequestException("Your branch is not in eligible branches: " + drive.getEligibleBranches());
            }
        }
        Application app = Application.builder().student(student).drive(drive).status(ApplicationStatus.PENDING).build();
        app = applicationRepository.save(app);
        return toApplicationDto(app);
    }

    public List<ApplicationDto> getMyApplications(Long userId) {
        StudentDetails student = studentDetailsRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));
        return applicationRepository.findByStudentId(student.getId()).stream()
                .map(this::toApplicationDto).collect(Collectors.toList());
    }

    public List<PlacementDto> getPlacementHistory(Long userId) {
        StudentDetails student = studentDetailsRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));
        return placementRepository.findByStudentId(student.getId())
                .map(p -> PlacementDto.builder()
                        .id(p.getId())
                        .studentId(p.getStudent().getId())
                        .studentName(p.getStudent().getUser().getName())
                        .companyName(p.getDrive().getCompany().getCompanyName())
                        .jobTitle(p.getDrive().getJobTitle())
                        .packageAmount(p.getPackageAmount())
                        .placementDate(p.getPlacementDate())
                        .build())
                .map(List::of)
                .orElse(List.of());
    }

    public List<StudentDocumentDto> getMyDocuments(Long userId) {
    StudentDetails student = studentDetailsRepository.findByUserId(userId)
            .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));

    return studentDocumentRepository.findByStudentId(student.getId())
            .stream()
            .map(document -> StudentDocumentDto.builder()
                    .id(document.getId())
                    .documentType(document.getDocumentType())
                    .fileName(document.getFileName())
                    .filePath(document.getFilePath())
                    .status(document.getStatus())
                    .adminRemark(document.getAdminRemark())
                    .uploadedAt(document.getUploadedAt())
                    .build())
            .collect(Collectors.toList());
}



    @Transactional
public void deleteMyDocument(Long userId, Long documentId) {
    StudentDetails student = studentDetailsRepository.findByUserId(userId)
            .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));

    StudentDocument document = studentDocumentRepository.findById(documentId)
            .orElseThrow(() -> new ResourceNotFoundException("Document", documentId));

    if (!document.getStudent().getId().equals(student.getId())) {
        throw new BadRequestException("You can delete only your own document");
    }

    if (document.getStatus() == DocumentStatus.VERIFIED) {
        throw new BadRequestException("Verified document cannot be deleted");
    }

    studentDocumentRepository.delete(document);
}

    private StudentProfileDto toProfileDto(User user, StudentDetails sd) {
    String resumeUrl = sd.getResumePath() != null ? "/uploads/resumes/" + sd.getResumePath() : null;
    return StudentProfileDto.builder()
            .id(sd.getId())
            .userId(user.getId())
            .name(user.getName())
            .email(user.getEmail())
            .branch(sd.getBranch())
            .cgpa(sd.getCgpa())
            .skills(sd.getSkills())
            .backlogs(sd.getBacklogs())
            .resumePath(resumeUrl)
            .approved(user.getApproved())
            .aadhaarNumber(sd.getAadhaarNumber())
            .panNumber(sd.getPanNumber())
            .religion(sd.getReligion())
            .caste(sd.getCaste())
            .country(sd.getCountry())
            .state(sd.getState())
            .city(sd.getCity())
            .addressLine(sd.getAddressLine())
            .pincode(sd.getPincode())
            .batch(sd.getBatch())
            .build();
}

    private DriveDto toDriveDto(Drive d, StudentDetails student) {

    boolean eligible = isEligible(d, student);
    String reason = null;

var placement = placementRepository.findByStudentId(student.getId());

if (placement.isPresent()) {
    double oldPackage = placement.get().getPackageAmount().doubleValue();
    double required = oldPackage * 2;

    if (d.getPackageOffered().doubleValue() < required) {
        reason = "Already placed at ₹" + oldPackage + " LPA. Apply only if ≥ ₹" + required + " LPA";
    }
}
else if (d.getMinCgpa() != null && (student.getCgpa() == null || student.getCgpa() < d.getMinCgpa())) {
    reason = "CGPA below required (" + d.getMinCgpa() + ")";
}
else if (d.getMaxBacklogs() != null && student.getBacklogs() != null && student.getBacklogs() > d.getMaxBacklogs()) {
    reason = "Backlogs exceed limit (" + d.getMaxBacklogs() + ")";
}
else if (d.getEligibleBranches() != null && !d.getEligibleBranches().trim().isEmpty()) {
    List<String> branches = Arrays.stream(d.getEligibleBranches().split(","))
            .map(String::trim)
            .map(String::toUpperCase)
            .collect(Collectors.toList());

    if (student.getBranch() == null || !branches.contains(student.getBranch().trim().toUpperCase())) {
        reason = "Branch not eligible";
    }
}

    boolean applied = applicationRepository
            .existsByStudentIdAndDriveId(student.getId(), d.getId());



    List<String> checks = new ArrayList<>();

// CGPA check
if (d.getMinCgpa() != null) {
    if (student.getCgpa() != null && student.getCgpa() >= d.getMinCgpa()) {
        checks.add("✔ CGPA ≥ " + d.getMinCgpa());
    } else {
        checks.add("❌ CGPA ≥ " + d.getMinCgpa());
    }
}

// Backlog check
if (d.getMaxBacklogs() != null) {
    if (student.getBacklogs() != null && student.getBacklogs() <= d.getMaxBacklogs()) {
        checks.add("✔ Backlogs ≤ " + d.getMaxBacklogs());
    } else {
        checks.add("❌ Backlogs ≤ " + d.getMaxBacklogs());
    }
}

// Branch check
if (d.getEligibleBranches() != null && !d.getEligibleBranches().isEmpty()) {
    List<String> branches = Arrays.stream(d.getEligibleBranches().split(","))
            .map(String::trim)
            .map(String::toUpperCase)
            .toList();

    String studentBranch = student.getBranch() != null ? student.getBranch().toUpperCase() : "";

    if (branches.contains(studentBranch)) {
        checks.add("✔ Branch: " + student.getBranch());
    } else {
        checks.add("❌ Branch not eligible");
    }
}

if (d.getEligibleBatch() != null && student.getBatch() != null) {
    if (!d.getEligibleBatch().contains(student.getBatch().toString())) {
        reason = "Batch not eligible (" + d.getEligibleBatch() + ")";
    }
}
//batch check
boolean batchOk = true;

if (d.getEligibleBatch() != null && student.getBatch() != null) {
    batchOk = d.getEligibleBatch().contains(student.getBatch().toString());
}

if (batchOk) {
    checks.add("✔ Batch eligible");
} else {
    checks.add("❌ Batch not eligible");
}

eligible = eligible && batchOk;


    return DriveDto.builder()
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
            .eligible(eligible)
            .applied(applied)   // 👈 THIS IS IMPORTANT 
            .eligibilityReason(reason)
            .eligibilityChecks(checks)
            .eligibleBatch(d.getEligibleBatch())
            .build();
}

    private boolean isEligible(Drive d, StudentDetails student) {
        var existingPlacement = placementRepository.findByStudentId(student.getId());

if (existingPlacement.isPresent()) {
    double oldPackage = existingPlacement.get().getPackageAmount().doubleValue();
    double newPackage = d.getPackageOffered().doubleValue();

    if (newPackage < oldPackage * 2) {
        return false;
    }
}
        if (d.getMinCgpa() != null && (student.getCgpa() == null || student.getCgpa() < d.getMinCgpa())) return false;
        if (d.getMaxBacklogs() != null && student.getBacklogs() != null && student.getBacklogs() > d.getMaxBacklogs()) return false;
        if (d.getEligibleBranches() != null && !d.getEligibleBranches().trim().isEmpty()) {
            List<String> branches = Arrays.stream(d.getEligibleBranches().split(",")).map(String::trim).map(String::toUpperCase).collect(Collectors.toList());
            if (student.getBranch() == null || !branches.contains(student.getBranch().trim().toUpperCase())) return false;
        }
        return true;
    }

    

    private ApplicationDto toApplicationDto(Application a) {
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
                .status(a.getStatus())
                .appliedAt(a.getAppliedAt())
                .build();
    }



    public EducationDetails addEducation(Long userId, EducationLevel level, String institute, String courseName,ScoreType scoreType, Double scoreValue, Integer year) {

        StudentDetails student = studentDetailsRepository.findByUserId(userId)
            .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));

        EducationDetails edu = EducationDetails.builder()
            .student(student)
            .level(level)
            .instituteName(institute)
            .courseName(courseName)
            .scoreType(scoreType)
            .scoreValue(scoreValue)
            .passingYear(year)
            .build();

    return educationDetailsRepository.save(edu);
    }

    public List<EducationDetails> getMyEducation(Long userId) {

    StudentDetails student = studentDetailsRepository.findByUserId(userId)
            .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));

    return educationDetailsRepository.findByStudentId(student.getId());
}

   public List<EducationDetails> getEducation(Long userId) {

    StudentDetails student = studentDetailsRepository.findByUserId(userId)
            .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));

    return educationDetailsRepository.findByStudentId(student.getId());
}

   @Transactional
public void deleteEducation(Long userId, Long educationId) {
    StudentDetails student = studentDetailsRepository.findByUserId(userId)
            .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));

    EducationDetails education = educationDetailsRepository.findById(educationId)
            .orElseThrow(() -> new ResourceNotFoundException("Education", educationId));

    if (!education.getStudent().getId().equals(student.getId())) {
        throw new BadRequestException("You can delete only your own education record");
    }

    educationDetailsRepository.delete(education);
}


}
