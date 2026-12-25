package com.evoting.dto;

import com.evoting.entity.Candidate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CandidateResponse {

    private UUID id;
    private UUID electionId;
    private String name;
    private long voteCount;

    public static CandidateResponse from(Candidate candidate, long voteCount) {
        return CandidateResponse.builder()
                .id(candidate.getId())
                .electionId(candidate.getElection().getId())
                .name(candidate.getName())
                .voteCount(voteCount)
                .build();
    }
}