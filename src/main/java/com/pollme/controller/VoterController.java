package com.pollme.controller;

import com.pollme.dto.request.CreateVoterRequest;
import com.pollme.dto.response.VoterResponse;
import com.pollme.service.VoterService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/voters")
@RequiredArgsConstructor
@Tag(name = "Voters", description = "Voter management endpoints")
public class VoterController {

    private final VoterService voterService;

    @PostMapping
    @Operation(summary = "Create a new voter")
    public ResponseEntity<VoterResponse> createVoter(@Valid @RequestBody CreateVoterRequest request) {
        VoterResponse response = voterService.createVoter(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get voter by ID")
    public ResponseEntity<VoterResponse> getVoterById(@PathVariable Long id) {
        VoterResponse response = voterService.getVoterById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/pesel/{pesel}")
    @Operation(summary = "Get voter by PESEL")
    public ResponseEntity<VoterResponse> getVoterByPesel(@PathVariable String pesel) {
        VoterResponse response = voterService.getVoterByPesel(pesel);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "Get all voters")
    public ResponseEntity<List<VoterResponse>> getAllVoters() {
        List<VoterResponse> response = voterService.getAllVoters();
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/block")
    @Operation(summary = "Block a voter")
    public ResponseEntity<VoterResponse> blockVoter(@PathVariable Long id) {
        VoterResponse response = voterService.blockVoter(id);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/unblock")
    @Operation(summary = "Unblock a voter")
    public ResponseEntity<VoterResponse> unblockVoter(@PathVariable Long id) {
        VoterResponse response = voterService.unblockVoter(id);
        return ResponseEntity.ok(response);
    }
}
