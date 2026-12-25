package com.evoting.service;

import com.evoting.dto.AuthResponse;
import com.evoting.dto.LoginRequest;
import com.evoting.dto.RegisterRequest;
import com.evoting.entity.User;
import com.evoting.exception.ApiException;
import com.evoting.repository.MockGovIdRepository;
import com.evoting.repository.UserRepository;
import com.evoting.security.CustomUserDetailsService;
import com.evoting.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.regex.Pattern;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final MockGovIdRepository mockGovIdRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;

    private static final Pattern GOV_ID_PATTERN = Pattern.compile("^GOV\\d{9}$");

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        validateGovId(request.getGovId());

        if (userRepository.existsByEmail(request.getEmail())) {
            throw ApiException.conflict("EMAIL_EXISTS", "Email already registered");
        }

        if (userRepository.existsByGovId(request.getGovId())) {
            throw ApiException.conflict("GOV_ID_EXISTS", "Government ID already registered");
        }

        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .govId(request.getGovId())
                .role(User.Role.ROLE_VOTER)
                .approved(false)
                .faceCheckDone(false)
                .build();

        userRepository.save(user);

        return buildAuthResponse(user);
    }

    public AuthResponse login(LoginRequest request) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        CustomUserDetailsService.CustomUserDetails principal =
                (CustomUserDetailsService.CustomUserDetails) auth.getPrincipal();
        User user = principal.user();
        return buildAuthResponse(user);
    }

    @Transactional
    public void submitFaceCheck(UUID userId, String imageBase64) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> ApiException.notFound("USER_NOT_FOUND", "User not found"));

        if (user.getFaceCheckDone()) {
            throw ApiException.badRequest("FACE_CHECK_DONE", "Face check already completed");
        }

        if (imageBase64 == null || imageBase64.length() < 100) {
            throw ApiException.badRequest("INVALID_IMAGE", "Invalid image data");
        }

        // MOCK: In production, this would verify the face against government ID photo
        // For this mock, we just store a flag indicating the check was "done"
        user.setFaceCheckDone(true);
        userRepository.save(user);
    }

    public boolean validateGovId(String govId) {
        if (!GOV_ID_PATTERN.matcher(govId).matches()) {
            throw ApiException.badRequest("INVALID_GOV_ID_FORMAT", "Government ID must match format GOVXXXXXXXXX (9 digits)");
        }

        if (!mockGovIdRepository.existsByIdNumber(govId)) {
            throw ApiException.badRequest("INVALID_GOV_ID", "Government ID not found in registry");
        }

        return true;
    }

    private AuthResponse buildAuthResponse(User user) {
        String token = jwtUtil.generateToken(user.getId(), user.getEmail(), user.getRole());
        return AuthResponse.builder()
                .accessToken(token)
                .expiresIn(jwtUtil.getExpirationMs() / 1000)
                .user(AuthResponse.UserInfo.from(user))
                .build();
    }
}