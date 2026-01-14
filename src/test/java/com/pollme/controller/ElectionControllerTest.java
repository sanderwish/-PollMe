package com.pollme.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.pollme.dto.request.CreateElectionOptionRequest;
import com.pollme.dto.request.CreateElectionRequest;
import com.pollme.dto.response.ElectionOptionResponse;
import com.pollme.dto.response.ElectionResponse;
import com.pollme.dto.response.ElectionResultResponse;
import com.pollme.exception.ResourceNotFoundException;
import com.pollme.service.ElectionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ElectionController.class)
class ElectionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ElectionService electionService;

    private ObjectMapper objectMapper;
    private ElectionResponse electionResponse;
    private ElectionOptionResponse electionOptionResponse;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        electionResponse = new ElectionResponse(
                1L,
                "Test Election",
                "Test Description",
                LocalDateTime.now().plusHours(1),
                LocalDateTime.now().plusDays(7),
                true,
                Collections.emptyList(),
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        electionOptionResponse = new ElectionOptionResponse(
                1L,
                "Option 1",
                "Option Description",
                LocalDateTime.now()
        );
    }

    @Test
    void createElection_Success() throws Exception {
        CreateElectionRequest request = new CreateElectionRequest(
                "Test Election",
                "Test Description",
                LocalDateTime.now().plusHours(1),
                LocalDateTime.now().plusDays(7)
        );

        when(electionService.createElection(any(CreateElectionRequest.class))).thenReturn(electionResponse);

        mockMvc.perform(post("/api/elections")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Test Election"));
    }

    @Test
    void createElection_InvalidRequest_ReturnsBadRequest() throws Exception {
        CreateElectionRequest request = new CreateElectionRequest(
                "",
                "Test Description",
                null,
                null
        );

        mockMvc.perform(post("/api/elections")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getElectionById_Success() throws Exception {
        when(electionService.getElectionById(1L)).thenReturn(electionResponse);

        mockMvc.perform(get("/api/elections/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Test Election"));
    }

    @Test
    void getElectionById_NotFound() throws Exception {
        when(electionService.getElectionById(999L))
                .thenThrow(new ResourceNotFoundException("Election with ID 999 not found"));

        mockMvc.perform(get("/api/elections/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getAllElections_Success() throws Exception {
        when(electionService.getAllElections()).thenReturn(List.of(electionResponse));

        mockMvc.perform(get("/api/elections"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[0].name").value("Test Election"));
    }

    @Test
    void getActiveElections_Success() throws Exception {
        when(electionService.getActiveElections()).thenReturn(List.of(electionResponse));

        mockMvc.perform(get("/api/elections/active"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1L));
    }

    @Test
    void addElectionOption_Success() throws Exception {
        CreateElectionOptionRequest request = new CreateElectionOptionRequest("Option 1", "Option Description");

        when(electionService.addElectionOption(eq(1L), any(CreateElectionOptionRequest.class)))
                .thenReturn(electionOptionResponse);

        mockMvc.perform(post("/api/elections/1/options")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Option 1"));
    }

    @Test
    void getElectionOptions_Success() throws Exception {
        when(electionService.getElectionOptions(1L)).thenReturn(List.of(electionOptionResponse));

        mockMvc.perform(get("/api/elections/1/options"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[0].name").value("Option 1"));
    }

    @Test
    void getElectionResults_Success() throws Exception {
        ElectionResultResponse resultResponse = new ElectionResultResponse(
                1L,
                "Test Election",
                100L,
                List.of(new ElectionResultResponse.OptionResult(1L, "Option 1", 60L, 60.0),
                        new ElectionResultResponse.OptionResult(2L, "Option 2", 40L, 40.0))
        );

        when(electionService.getElectionResults(1L)).thenReturn(resultResponse);

        mockMvc.perform(get("/api/elections/1/results"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.electionId").value(1L))
                .andExpect(jsonPath("$.totalVotes").value(100L))
                .andExpect(jsonPath("$.results[0].voteCount").value(60L));
    }
}
