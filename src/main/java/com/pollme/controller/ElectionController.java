package com.pollme.controller;

import com.pollme.dto.request.CreateElectionRequest;
import com.pollme.dto.request.CreateElectionOptionRequest;
import com.pollme.dto.response.ElectionOptionResponse;
import com.pollme.dto.response.ElectionResponse;
import com.pollme.dto.response.ElectionResultResponse;
import com.pollme.service.ElectionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/elections")
@RequiredArgsConstructor
@Tag(name = "Elections", description = "Election management endpoints")
public class ElectionController {

    private final ElectionService electionService;

    @PostMapping
    @Operation(summary = "Create a new election")
    public ResponseEntity<ElectionResponse> createElection(@Valid @RequestBody CreateElectionRequest request) {
        ElectionResponse response = electionService.createElection(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get election by ID")
    public ResponseEntity<ElectionResponse> getElectionById(@PathVariable Long id) {
        ElectionResponse response = electionService.getElectionById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "Get all elections")
    public ResponseEntity<List<ElectionResponse>> getAllElections() {
        List<ElectionResponse> response = electionService.getAllElections();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/active")
    @Operation(summary = "Get all active elections")
    public ResponseEntity<List<ElectionResponse>> getActiveElections() {
        List<ElectionResponse> response = electionService.getActiveElections();
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/options")
    @Operation(summary = "Add an option to an election")
    public ResponseEntity<ElectionOptionResponse> addElectionOption(
            @PathVariable Long id,
            @Valid @RequestBody CreateElectionOptionRequest request) {
        ElectionOptionResponse response = electionService.addElectionOption(id, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}/options")
    @Operation(summary = "Get all options for an election")
    public ResponseEntity<List<ElectionOptionResponse>> getElectionOptions(@PathVariable Long id) {
        List<ElectionOptionResponse> response = electionService.getElectionOptions(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}/results")
    @Operation(summary = "Get election results")
    public ResponseEntity<ElectionResultResponse> getElectionResults(@PathVariable Long id) {
        ElectionResultResponse response = electionService.getElectionResults(id);
        return ResponseEntity.ok(response);
    }
}
