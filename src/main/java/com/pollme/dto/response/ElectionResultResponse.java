package com.pollme.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ElectionResultResponse {

    private Long electionId;
    private String electionName;
    private Long totalVotes;
    private List<OptionResult> results;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OptionResult {
        private Long optionId;
        private String optionName;
        private Long voteCount;
        private Double percentage;
    }
}
