package com.evoting.controller;

import com.evoting.dto.AuthResponse;
import com.evoting.dto.FaceCheckRequest;
import com.evoting.dto.LoginRequest;
import com.evoting.dto.RegisterRequest;
import com.evoting.entity.User;
import com.evoting.security.CustomUserDetailsService;
import com.evoting.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.ok(authService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/face-check")
    public ResponseEntity<Void> submitFaceCheck(
            @Valid @RequestBody FaceCheckRequest request,
            @AuthenticationPrincipal CustomUserDetailsService.CustomUserDetails userDetails
    ) {
        authService.submitFaceCheck(userDetails.getId(), request.getImageBase64());
        return ResponseEntity.ok().build();
    }

    @GetMapping("/me")
    public ResponseEntity<AuthResponse.UserInfo> getCurrentUser(
            @AuthenticationPrincipal CustomUserDetailsService.CustomUserDetails userDetails
    ) {
        if (userDetails == null) {
            throw com.evoting.exception.ApiException.unauthorized("UNAUTHORIZED", "Authentication required");
        }
        return ResponseEntity.ok(AuthResponse.UserInfo.builder()
                .id(userDetails.getId())
                .name(userDetails.getName())
                .email(userDetails.getUsername())
                .role(userDetails.getRole())
                .approved(userDetails.getApproved())
                .faceCheckDone(userDetails.getFaceCheckDone())
                .build());
    }
}