package com.pollme.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CastVoteRequest {

    @NotNull(message = "Voter ID is required")
    private Long voterId;

    @NotNull(message = "Election ID is required")
    private Long electionId;

    @NotNull(message = "Election option ID is required")
    private Long electionOptionId;
}
