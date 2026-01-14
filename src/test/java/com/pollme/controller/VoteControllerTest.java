package com.pollme.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.pollme.dto.request.CastVoteRequest;
import com.pollme.dto.response.VoteResponse;
import com.pollme.exception.ResourceNotFoundException;
import com.pollme.exception.VotingException;
import com.pollme.service.VoteService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(VoteController.class)
class VoteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private VoteService voteService;

    private ObjectMapper objectMapper;
    private VoteResponse voteResponse;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        voteResponse = new VoteResponse(
                1L,
                1L,
                1L,
                1L,
                "Option 1",
                LocalDateTime.now()
        );
    }

    @Test
    void castVote_Success() throws Exception {
        CastVoteRequest request = new CastVoteRequest(1L, 1L, 1L);

        when(voteService.castVote(any(CastVoteRequest.class))).thenReturn(voteResponse);

        mockMvc.perform(post("/api/votes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.voterId").value(1L))
                .andExpect(jsonPath("$.electionOptionName").value("Option 1"));
    }

    @Test
    void castVote_InvalidRequest_ReturnsBadRequest() throws Exception {
        CastVoteRequest request = new CastVoteRequest(null, null, null);

        mockMvc.perform(post("/api/votes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void castVote_VoterBlocked_ReturnsBadRequest() throws Exception {
        CastVoteRequest request = new CastVoteRequest(1L, 1L, 1L);

        when(voteService.castVote(any(CastVoteRequest.class)))
                .thenThrow(new VotingException("Voter is blocked and cannot vote"));

        mockMvc.perform(post("/api/votes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getVoteById_Success() throws Exception {
        when(voteService.getVoteById(1L)).thenReturn(voteResponse);

        mockMvc.perform(get("/api/votes/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.voterId").value(1L));
    }

    @Test
    void getVoteById_NotFound() throws Exception {
        when(voteService.getVoteById(999L))
                .thenThrow(new ResourceNotFoundException("Vote with ID 999 not found"));

        mockMvc.perform(get("/api/votes/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getVotesByElection_Success() throws Exception {
        when(voteService.getVotesByElection(1L)).thenReturn(List.of(voteResponse));

        mockMvc.perform(get("/api/votes/election/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[0].electionId").value(1L));
    }

    @Test
    void getVoterVoteInElection_Success() throws Exception {
        when(voteService.getVoterVoteInElection(1L, 1L)).thenReturn(voteResponse);

        mockMvc.perform(get("/api/votes/voter/1/election/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.voterId").value(1L))
                .andExpect(jsonPath("$.electionId").value(1L));
    }

    @Test
    void getVoterVoteInElection_NotFound() throws Exception {
        when(voteService.getVoterVoteInElection(1L, 1L))
                .thenThrow(new ResourceNotFoundException("Vote not found for voter 1 in election 1"));

        mockMvc.perform(get("/api/votes/voter/1/election/1"))
                .andExpect(status().isNotFound());
    }
}
