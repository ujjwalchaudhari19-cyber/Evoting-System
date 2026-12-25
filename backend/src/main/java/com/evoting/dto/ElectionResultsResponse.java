package com.evoting.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ElectionResultsResponse {

    private UUID electionId;
    private String electionTitle;
    private com.evoting.entity.Election.State state;
    private long totalVotes;
    private long eligibleVoters;
    private double turnoutPercentage;
    private List<CandidateResult> candidates;
    private boolean talliesVisible;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CandidateResult {
        private UUID candidateId;
        private String candidateName;
        private long votes;
        private double percentage;
    }
}