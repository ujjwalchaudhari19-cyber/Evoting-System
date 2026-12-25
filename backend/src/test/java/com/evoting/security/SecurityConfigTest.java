package com.evoting.security;

import com.evoting.entity.User;
import com.evoting.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
@ActiveProfiles("test")
class SecurityConfigTest {

    @Container
    static MySQLContainer<?> mysql = new MySQLContainer<>("mysql:8.0")
            .withDatabaseName("evoting")
            .withUsername("test")
            .withPassword("test");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", mysql::getJdbcUrl);
        registry.add("spring.datasource.username", mysql::getUsername);
        registry.add("spring.datasource.password", mysql::getPassword);
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    private String createVoterToken() {
        User voter = User.builder()
                .id(UUID.randomUUID())
                .name("Test Voter")
                .email("voter@test.com")
                .passwordHash(passwordEncoder.encode("password123"))
                .govId("GOV111222333")
                .role(User.Role.ROLE_VOTER)
                .approved(true)
                .faceCheckDone(true)
                .build();
        userRepository.save(voter);
        return jwtUtil.generateToken(voter.getId(), voter.getEmail(), voter.getRole());
    }

    private String createAdminToken() {
        User admin = User.builder()
                .id(UUID.randomUUID())
                .name("Test Admin")
                .email("admin@test.com")
                .passwordHash(passwordEncoder.encode("password123"))
                .govId("ADMIN002")
                .role(User.Role.ROLE_ADMIN)
                .approved(true)
                .faceCheckDone(true)
                .build();
        userRepository.save(admin);
        return jwtUtil.generateToken(admin.getId(), admin.getEmail(), admin.getRole());
    }

    @Test
    void adminRoute_withoutToken_returns403() throws Exception {
        mockMvc.perform(get("/api/v1/admin/voters/pending"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));
    }

    @Test
    void adminRoute_withVoterToken_returns403() throws Exception {
        String voterToken = createVoterToken();

        mockMvc.perform(get("/api/v1/admin/voters/pending")
                        .header("Authorization", "Bearer " + voterToken))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));
    }

    @Test
    void adminRoute_withAdminToken_returns200() throws Exception {
        String adminToken = createAdminToken();

        mockMvc.perform(get("/api/v1/admin/voters/pending")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());
    }

    @Test
    void publicRoute_withoutToken_returns200() throws Exception {
        mockMvc.perform(get("/api/v1/auth/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void voterRoute_withVoterToken_returns200() throws Exception {
        String voterToken = createVoterToken();

        mockMvc.perform(get("/api/v1/elections")
                        .header("Authorization", "Bearer " + voterToken))
                .andExpect(status().isOk());
    }
}