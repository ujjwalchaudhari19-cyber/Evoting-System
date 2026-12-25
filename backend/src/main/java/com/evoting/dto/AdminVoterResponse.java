package com.evoting.dto;

import com.evoting.entity.User;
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
public class AdminVoterResponse {

    private UUID id;
    private String name;
    private String email;
    private String govId;
    private Boolean approved;
    private Boolean faceCheckDone;
    private OffsetDateTime createdAt;

    public static AdminVoterResponse from(User user) {
        return AdminVoterResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .govId(user.getGovId())
                .approved(user.getApproved())
                .faceCheckDone(user.getFaceCheckDone())
                .createdAt(user.getCreatedAt())
                .build();
    }
}
