package com.evoting.service;

import com.evoting.dto.RegisterRequest;
import com.evoting.entity.User;
import com.evoting.exception.ApiException;
import com.evoting.repository.MockGovIdRepository;
import com.evoting.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Testcontainers
@Transactional
@ActiveProfiles("test")
class AuthServiceTest {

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
    private AuthService authService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MockGovIdRepository mockGovIdRepository;

    @Test
    void register_validGovId_createsUnapprovedVoter() {
        RegisterRequest request = new RegisterRequest();
        request.setName("Test User");
        request.setEmail("test@example.com");
        request.setPassword("password123");
        request.setGovId("GOV123456789");

        var response = authService.register(request);

        assertNotNull(response.getAccessToken());
        assertEquals("Test User", response.getUser().getName());
        assertFalse(response.getUser().getApproved());
        assertFalse(response.getUser().getFaceCheckDone());
    }

    @Test
    void register_invalidGovIdFormat_throws() {
        RegisterRequest request = new RegisterRequest();
        request.setName("Test");
        request.setEmail("test2@example.com");
        request.setPassword("password123");
        request.setGovId("INVALID123");

        assertThrows(ApiException.class, () -> authService.register(request));
    }

    @Test
    void register_govIdNotInRegistry_throws() {
        RegisterRequest request = new RegisterRequest();
        request.setName("Test");
        request.setEmail("test3@example.com");
        request.setPassword("password123");
        request.setGovId("GOV999999999");

        assertThrows(ApiException.class, () -> authService.register(request));
    }

    @Test
    void register_duplicateEmail_throws() {
        RegisterRequest request1 = new RegisterRequest();
        request1.setName("User 1");
        request1.setEmail("dup@example.com");
        request1.setPassword("password123");
        request1.setGovId("GOV123456789");
        authService.register(request1);

        RegisterRequest request2 = new RegisterRequest();
        request2.setName("User 2");
        request2.setEmail("dup@example.com");
        request2.setPassword("password123");
        request2.setGovId("GOV987654321");

        assertThrows(ApiException.class, () -> authService.register(request2));
    }

    @Test
    void register_duplicateGovId_throws() {
        RegisterRequest request1 = new RegisterRequest();
        request1.setName("User 1");
        request1.setEmail("user1@example.com");
        request1.setPassword("password123");
        request1.setGovId("GOV123456789");
        authService.register(request1);

        RegisterRequest request2 = new RegisterRequest();
        request2.setName("User 2");
        request2.setEmail("user2@example.com");
        request2.setPassword("password123");
        request2.setGovId("GOV123456789");

        assertThrows(ApiException.class, () -> authService.register(request2));
    }
}