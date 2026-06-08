package com.campus.recruitment.service;

import com.campus.recruitment.dto.AuthResponse;
import com.campus.recruitment.dto.LoginRequest;
import com.campus.recruitment.dto.RegisterRequest;
import com.campus.recruitment.entity.*;
import com.campus.recruitment.exception.AccountNotApprovedException;
import com.campus.recruitment.exception.BadRequestException;
import com.campus.recruitment.repository.CompanyDetailsRepository;
import com.campus.recruitment.repository.StudentDetailsRepository;
import com.campus.recruitment.repository.UserRepository;
import com.campus.recruitment.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final StudentDetailsRepository studentDetailsRepository;
    private final CompanyDetailsRepository companyDetailsRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email already registered");
        }
        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(request.getRole())
                .approved(request.getRole() == Role.ADMIN) // auto-approve admin
                .build();
        user = userRepository.save(user);

        if (request.getRole() == Role.STUDENT) {
            StudentDetails sd = StudentDetails.builder()
                    .user(user)
                    .branch(request.getBranch())
                    .cgpa(request.getCgpa())
                    .skills(request.getSkills())
                    .backlogs(request.getBacklogs() != null ? request.getBacklogs() : 0)
                    .build();
            studentDetailsRepository.save(sd);
        } else if (request.getRole() == Role.COMPANY) {
            CompanyDetails cd = CompanyDetails.builder()
                    .user(user)
                    .companyName(request.getCompanyName() != null ? request.getCompanyName() : request.getName())
                    .website(request.getWebsite())
                    .description(request.getDescription())
                    .build();
            companyDetailsRepository.save(cd);
        }

        String token = jwtUtil.generateToken(user.getEmail(), user.getRole().name(), user.getId());
        return AuthResponse.builder()
                .token(token)
                .email(user.getEmail())
                .name(user.getName())
                .role(user.getRole())
                .userId(user.getId())
                .approved(user.getApproved())
                .build();
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadRequestException("User not found"));
        if (Boolean.FALSE.equals(user.getApproved())) {
            throw new AccountNotApprovedException("Your account is pending admin approval.");
        }
        String token = jwtUtil.generateToken(user.getEmail(), user.getRole().name(), user.getId());
        return AuthResponse.builder()
                .token(token)
                .email(user.getEmail())
                .name(user.getName())
                .role(user.getRole())
                .userId(user.getId())
                .approved(user.getApproved())
                .build();
    }
}
