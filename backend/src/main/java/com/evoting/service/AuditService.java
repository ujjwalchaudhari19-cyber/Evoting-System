package com.evoting.service;

import com.evoting.entity.AuditLog;
import com.evoting.repository.AuditLogRepository;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    @Transactional
    public void log(String actor, String action, HttpServletRequest request) {
        String ip = getClientIp(request);
        AuditLog log = AuditLog.builder()
                .actor(actor)
                .action(action)
                .ip(ip)
                .build();
        auditLogRepository.save(log);
    }

    @Transactional
    public void log(String actor, String action, String ip) {
        AuditLog log = AuditLog.builder()
                .actor(actor)
                .action(action)
                .ip(ip)
                .build();
        auditLogRepository.save(log);
    }

    @Transactional
    public void logVote(UUID electionId, HttpServletRequest request) {
        String ip = getClientIp(request);
        AuditLog log = AuditLog.builder()
                .actor("VOTER")
                .action(String.format("VOTE_CAST election=%s", electionId))
                .ip(ip)
                .build();
        auditLogRepository.save(log);
    }

    private String getClientIp(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty()) {
            return xRealIp;
        }
        return request.getRemoteAddr();
    }
}