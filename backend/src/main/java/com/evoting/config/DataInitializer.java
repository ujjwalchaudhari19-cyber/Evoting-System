package com.evoting.config;

import com.evoting.entity.User;
import com.evoting.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.email}")
    private String adminEmail;

    @Value("${app.admin.password}")
    private String adminPassword;

    @Override
    public void run(String... args) {
        if (!userRepository.existsByEmail(adminEmail)) {
            User admin = User.builder()
                    .id(UUID.fromString("00000000-0000-0000-0000-000000000001"))
                    .name("System Admin")
                    .email(adminEmail)
                    .passwordHash(passwordEncoder.encode(adminPassword))
                    .govId("ADMIN001")
                    .role(User.Role.ROLE_ADMIN)
                    .approved(true)
                    .faceCheckDone(true)
                    .build();
            userRepository.save(admin);
            log.info("Created default admin user: {}", adminEmail);
        }
    }
}