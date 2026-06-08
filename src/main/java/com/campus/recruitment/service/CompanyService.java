package com.campus.recruitment.service;

import com.campus.recruitment.dto.*;
import com.campus.recruitment.entity.*;
import com.campus.recruitment.exception.BadRequestException;
import com.campus.recruitment.exception.ResourceNotFoundException;
import com.campus.recruitment.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CompanyService {

    private final UserRepository userRepository;
    private final CompanyDetailsRepository companyDetailsRepository;
    private final DriveRepository driveRepository;
    private final ApplicationRepository applicationRepository;
    private final PlacementRepository placementRepository;
    private final StudentDetailsRepository studentDetailsRepository;
    public DriveDto createDrive(Long userId, DriveCreateDto dto) {
        CompanyDetails company = companyDetailsRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Company profile not found"));
        if (!company.getUser().getApproved()) {
            throw new BadRequestException("Company account not approved yet");
        }
        Drive drive = Drive.builder()
                .company(company)
                .jobTitle(dto.getJobTitle())
                .jobDescription(dto.getJobDescription())
                .requiredSkills(dto.getRequiredSkills())
                .minCgpa(dto.getMinCgpa())
                .eligibleBranches(dto.getEligibleBranches())
                .maxBacklogs(dto.getMaxBacklogs() != null ? dto.getMaxBacklogs() : 0)
                .packageOffered(dto.getPackageOffered())
                .driveDate(dto.getDriveDate())
                .published(true)
                .build();
        drive = driveRepository.save(drive);
        return toDriveDto(drive);
    }
    public StudentProfileForCompanyDto getStudentProfile(Long studentId) {

    StudentDetails student = studentDetailsRepository.findById(studentId)
            .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

    return StudentProfileForCompanyDto.builder()
            .id(student.getId())
            .fullName(student.getUser().getName())
            .email(student.getUser().getEmail())
            //.phone(null)
            .branch(student.getBranch())
            .cgpa(student.getCgpa())
            .backlogs(student.getBacklogs())
            .resumePath(student.getResumePath())
            .documents(student.getDocuments().stream()
                    .map(doc -> new StudentDocumentDto(
                            doc.getId(),
                            doc.getDocumentType(),
                            doc.getFileName(),
                            doc.getFilePath(),
                            doc.getStatus(),
                            doc.getAdminRemark(),
                            doc.getUploadedAt()
                    ))
                    .collect(Collectors.toList()))
            .build();
}

    public List<DriveDto> getMyDrives(Long userId) {
        CompanyDetails company = companyDetailsRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Company profile not found"));
        return driveRepository.findByCompanyId(company.getId()).stream()
                .map(this::toDriveDto).collect(Collectors.toList());
    }

    public DriveDto getDrive(Long driveId, Long userId) {
        Drive drive = driveRepository.findById(driveId).orElseThrow(() -> new ResourceNotFoundException("Drive", driveId));
        CompanyDetails company = companyDetailsRepository.findByUserId(userId).orElseThrow();
        if (!drive.getCompany().getId().equals(company.getId())) {
            throw new BadRequestException("Not your drive");
        }
        return toDriveDto(drive);
    }

    public List<ApplicationDto> getApplicants(Long driveId, Long userId) {
        Drive drive = driveRepository.findById(driveId).orElseThrow(() -> new ResourceNotFoundException("Drive", driveId));
        CompanyDetails company = companyDetailsRepository.findByUserId(userId).orElseThrow();
        if (!drive.getCompany().getId().equals(company.getId())) {
            throw new BadRequestException("Not your drive");
        }
        return applicationRepository.findByDriveId(driveId).stream()
                .map(this::toApplicationDto).collect(Collectors.toList());
    }

    @Transactional
    public ApplicationDto updateApplicationStatus(Long applicationId, Long userId, ApplicationStatusUpdateDto dto) {
        Application app = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application", applicationId));
        CompanyDetails company = companyDetailsRepository.findByUserId(userId).orElseThrow();
        if (!app.getDrive().getCompany().getId().equals(company.getId())) {
            throw new BadRequestException("Not your drive");
        }
        app.setStatus(dto.getStatus());
        applicationRepository.save(app);
        if (dto.getStatus() == ApplicationStatus.SELECTED) {
    if (!placementRepository.existsByStudentId(app.getStudent().getId())) {
        Placement placement = Placement.builder()
                .student(app.getStudent())
                .drive(app.getDrive())
                .packageAmount(app.getDrive().getPackageOffered())
                .placementDate(LocalDate.now())
                .build();
        placementRepository.save(placement);
    }
} else {
    placementRepository.findByStudentId(app.getStudent().getId())
            .ifPresent(placementRepository::delete);
}
        return toApplicationDto(app);
    }

    private DriveDto toDriveDto(Drive d) {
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
                .build();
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

    
}
