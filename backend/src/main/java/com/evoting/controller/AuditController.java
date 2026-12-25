package com.evoting.controller;

import com.evoting.dto.AuditLogResponse;
import com.evoting.entity.AuditLog;
import com.evoting.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.stream.Collectors;

@RestController
@RequestMapping("/admin/audit")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AuditController {

    private final AuditLogRepository auditLogRepository;

    @GetMapping
    public ResponseEntity<Page<AuditLogResponse>> getAuditLogs(
            @PageableDefault(size = 50) Pageable pageable
    ) {
        Page<AuditLogResponse> response = auditLogRepository.findAllByOrderByTimestampDesc(pageable)
                .map(this::toResponse);
        return ResponseEntity.ok(response);
    }

    private AuditLogResponse toResponse(AuditLog log) {
        return AuditLogResponse.builder()
                .id(log.getId())
                .actor(log.getActor())
                .action(log.getAction())
                .ip(log.getIp())
                .timestamp(log.getTimestamp())
                .build();
    }
}