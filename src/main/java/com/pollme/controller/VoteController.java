package com.pollme.controller;

import com.pollme.dto.request.CastVoteRequest;
import com.pollme.dto.response.VoteResponse;
import com.pollme.service.VoteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/votes")
@RequiredArgsConstructor
@Tag(name = "Votes", description = "Voting endpoints")
public class VoteController {

    private final VoteService voteService;

    @PostMapping
    @Operation(summary = "Cast a vote")
    public ResponseEntity<VoteResponse> castVote(@Valid @RequestBody CastVoteRequest request) {
        VoteResponse response = voteService.castVote(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get vote by ID")
    public ResponseEntity<VoteResponse> getVoteById(@PathVariable Long id) {
        VoteResponse response = voteService.getVoteById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/election/{electionId}")
    @Operation(summary = "Get all votes for an election")
    public ResponseEntity<List<VoteResponse>> getVotesByElection(@PathVariable Long electionId) {
        List<VoteResponse> response = voteService.getVotesByElection(electionId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/voter/{voterId}/election/{electionId}")
    @Operation(summary = "Get voter's vote in a specific election")
    public ResponseEntity<VoteResponse> getVoterVoteInElection(
            @PathVariable Long voterId,
            @PathVariable Long electionId) {
        VoteResponse response = voteService.getVoterVoteInElection(voterId, electionId);
        return ResponseEntity.ok(response);
    }
}
