package com.evoting.dto;

import com.evoting.entity.AuditLog;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditLogResponse {

    private UUID id;
    private String actor;
    private String action;
    private String ip;
    private OffsetDateTime timestamp;

    public static AuditLogResponse from(AuditLog log) {
        return AuditLogResponse.builder()
                .id(log.getId())
                .actor(log.getActor())
                .action(log.getAction())
                .ip(log.getIp())
                .timestamp(log.getTimestamp())
                .build();
    }
}