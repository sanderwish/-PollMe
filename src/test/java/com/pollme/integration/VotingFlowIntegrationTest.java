package com.pollme.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pollme.dto.request.CastVoteRequest;
import com.pollme.dto.request.CreateElectionOptionRequest;
import com.pollme.dto.request.CreateElectionRequest;
import com.pollme.dto.request.CreateVoterRequest;
import com.pollme.dto.response.ElectionOptionResponse;
import com.pollme.dto.response.ElectionResponse;
import com.pollme.dto.response.VoterResponse;
import com.pollme.repository.ElectionRepository;
import com.pollme.repository.VoteRepository;
import com.pollme.repository.VoterRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class VotingFlowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private VoterRepository voterRepository;

    @Autowired
    private ElectionRepository electionRepository;

    @Autowired
    private VoteRepository voteRepository;

    @BeforeEach
    void setUp() {
        voteRepository.deleteAll();
        electionRepository.deleteAll();
        voterRepository.deleteAll();
    }

    @Test
    void fullVotingFlow_Success() throws Exception {
        // 1. Create a voter
        CreateVoterRequest voterRequest = new CreateVoterRequest("12345678901", "Jan", "Kowalski");
        MvcResult voterResult = mockMvc.perform(post("/api/voters")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(voterRequest)))
                .andExpect(status().isCreated())
                .andReturn();

        VoterResponse voter = objectMapper.readValue(
                voterResult.getResponse().getContentAsString(),
                VoterResponse.class
        );

        // 2. Create an election
        CreateElectionRequest electionRequest = new CreateElectionRequest(
                "Wybory na Wójta 2025",
                "Wybory samorządowe",
                LocalDateTime.now().minusDays(1),
                LocalDateTime.now().plusDays(7)
        );

        MvcResult electionResult = mockMvc.perform(post("/api/elections")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(electionRequest)))
                .andExpect(status().isCreated())
                .andReturn();

        ElectionResponse election = objectMapper.readValue(
                electionResult.getResponse().getContentAsString(),
                ElectionResponse.class
        );

        // 3. Add election options
        CreateElectionOptionRequest option1 = new CreateElectionOptionRequest("Kandydat A", "Pierwszy kandydat");
        MvcResult option1Result = mockMvc.perform(post("/api/elections/" + election.getId() + "/options")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(option1)))
                .andExpect(status().isCreated())
                .andReturn();

        ElectionOptionResponse optionResponse1 = objectMapper.readValue(
                option1Result.getResponse().getContentAsString(),
                ElectionOptionResponse.class
        );

        CreateElectionOptionRequest option2 = new CreateElectionOptionRequest("Kandydat B", "Drugi kandydat");
        mockMvc.perform(post("/api/elections/" + election.getId() + "/options")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(option2)))
                .andExpect(status().isCreated());

        // 4. Cast a vote
        CastVoteRequest voteRequest = new CastVoteRequest(
                voter.getId(),
                election.getId(),
                optionResponse1.getId()
        );

        mockMvc.perform(post("/api/votes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(voteRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.voterId").value(voter.getId()))
                .andExpect(jsonPath("$.electionId").value(election.getId()))
                .andExpect(jsonPath("$.electionOptionId").value(optionResponse1.getId()));

        // 5. Verify voter cannot vote again
        mockMvc.perform(post("/api/votes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(voteRequest)))
                .andExpect(status().isBadRequest());

        // 6. Check election results
        mockMvc.perform(get("/api/elections/" + election.getId() + "/results"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalVotes").value(1))
                .andExpect(jsonPath("$.results[0].voteCount").value(1));
    }

    @Test
    void blockedVoterCannotVote() throws Exception {
        // Create and block voter
        CreateVoterRequest voterRequest = new CreateVoterRequest("12345678901", "Jan", "Kowalski");
        MvcResult voterResult = mockMvc.perform(post("/api/voters")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(voterRequest)))
                .andExpect(status().isCreated())
                .andReturn();

        VoterResponse voter = objectMapper.readValue(
                voterResult.getResponse().getContentAsString(),
                VoterResponse.class
        );

        mockMvc.perform(patch("/api/voters/" + voter.getId() + "/block"))
                .andExpect(status().isOk());

        // Create election
        CreateElectionRequest electionRequest = new CreateElectionRequest(
                "Test Election",
                "Test",
                LocalDateTime.now().minusDays(1),
                LocalDateTime.now().plusDays(7)
        );

        MvcResult electionResult = mockMvc.perform(post("/api/elections")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(electionRequest)))
                .andExpect(status().isCreated())
                .andReturn();

        ElectionResponse election = objectMapper.readValue(
                electionResult.getResponse().getContentAsString(),
                ElectionResponse.class
        );

        // Add option
        CreateElectionOptionRequest option = new CreateElectionOptionRequest("Option", "Test option");
        MvcResult optionResult = mockMvc.perform(post("/api/elections/" + election.getId() + "/options")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(option)))
                .andExpect(status().isCreated())
                .andReturn();

        ElectionOptionResponse optionResponse = objectMapper.readValue(
                optionResult.getResponse().getContentAsString(),
                ElectionOptionResponse.class
        );

        // Try to vote - should fail
        CastVoteRequest voteRequest = new CastVoteRequest(
                voter.getId(),
                election.getId(),
                optionResponse.getId()
        );

        mockMvc.perform(post("/api/votes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(voteRequest)))
                .andExpect(status().isBadRequest());
    }
}
