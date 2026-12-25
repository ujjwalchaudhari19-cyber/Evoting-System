package com.evoting.dto;

import com.evoting.entity.Election;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ElectionResponse {

    private UUID id;
    private String title;
    private Election.State state;
    private OffsetDateTime createdAt;
    private long candidateCount;
    private long voteCount;
    private List<CandidateResponse> candidates;

    public static ElectionResponse from(Election election, long candidateCount, long voteCount, List<CandidateResponse> candidates) {
        return ElectionResponse.builder()
                .id(election.getId())
                .title(election.getTitle())
                .state(election.getState())
                .createdAt(election.getCreatedAt())
                .candidateCount(candidateCount)
                .voteCount(voteCount)
                .candidates(candidates)
                .build();
    }

    public static ElectionResponse from(Election election, long candidateCount, long voteCount) {
        return from(election, candidateCount, voteCount, null);
    }
}