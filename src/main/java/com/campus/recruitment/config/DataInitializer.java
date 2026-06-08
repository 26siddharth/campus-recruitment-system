package com.campus.recruitment.config;

import com.campus.recruitment.entity.Role;
import com.campus.recruitment.entity.User;
import com.campus.recruitment.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.findByEmail("admin@campus.com").isEmpty()) {
            User admin = User.builder()
                    .name("Admin")
                    .email("admin@campus.com")
                    .password(passwordEncoder.encode("admin123"))
                    .role(Role.ADMIN)
                    .approved(true)
                    .build();
            userRepository.save(admin);
            System.out.println("Default admin created: admin@campus.com / admin123");
        }
    }
}
