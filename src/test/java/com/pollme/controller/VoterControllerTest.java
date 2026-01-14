package com.pollme.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.pollme.dto.request.CreateVoterRequest;
import com.pollme.dto.response.VoterResponse;
import com.pollme.exception.DuplicateResourceException;
import com.pollme.exception.ResourceNotFoundException;
import com.pollme.service.VoterService;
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

@WebMvcTest(VoterController.class)
class VoterControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private VoterService voterService;

    private ObjectMapper objectMapper;
    private VoterResponse voterResponse;
    private VoterResponse blockedVoterResponse;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        voterResponse = new VoterResponse(
                1L,
                "12345678901",
                "Jan",
                "Kowalski",
                false,
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        blockedVoterResponse = new VoterResponse(
                1L,
                "12345678901",
                "Jan",
                "Kowalski",
                true,
                LocalDateTime.now(),
                LocalDateTime.now()
        );
    }

    @Test
    void createVoter_Success() throws Exception {
        CreateVoterRequest request = new CreateVoterRequest("12345678901", "Jan", "Kowalski");

        when(voterService.createVoter(any(CreateVoterRequest.class))).thenReturn(voterResponse);

        mockMvc.perform(post("/api/voters")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.pesel").value("12345678901"))
                .andExpect(jsonPath("$.firstName").value("Jan"));
    }

    @Test
    void createVoter_DuplicatePesel_ReturnsConflict() throws Exception {
        CreateVoterRequest request = new CreateVoterRequest("12345678901", "Jan", "Kowalski");

        when(voterService.createVoter(any(CreateVoterRequest.class)))
                .thenThrow(new DuplicateResourceException("Voter with PESEL 12345678901 already exists"));

        mockMvc.perform(post("/api/voters")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());
    }

    @Test
    void getVoterById_Success() throws Exception {
        when(voterService.getVoterById(1L)).thenReturn(voterResponse);

        mockMvc.perform(get("/api/voters/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.firstName").value("Jan"));
    }

    @Test
    void getVoterById_NotFound() throws Exception {
        when(voterService.getVoterById(999L))
                .thenThrow(new ResourceNotFoundException("Voter with ID 999 not found"));

        mockMvc.perform(get("/api/voters/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getVoterByPesel_Success() throws Exception {
        when(voterService.getVoterByPesel("12345678901")).thenReturn(voterResponse);

        mockMvc.perform(get("/api/voters/pesel/12345678901"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pesel").value("12345678901"));
    }

    @Test
    void getAllVoters_Success() throws Exception {
        when(voterService.getAllVoters()).thenReturn(List.of(voterResponse));

        mockMvc.perform(get("/api/voters"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[0].firstName").value("Jan"));
    }

    @Test
    void blockVoter_Success() throws Exception {
        when(voterService.blockVoter(1L)).thenReturn(blockedVoterResponse);

        mockMvc.perform(patch("/api/voters/1/block"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.blocked").value(true));
    }

    @Test
    void blockVoter_NotFound() throws Exception {
        when(voterService.blockVoter(999L))
                .thenThrow(new ResourceNotFoundException("Voter with ID 999 not found"));

        mockMvc.perform(patch("/api/voters/999/block"))
                .andExpect(status().isNotFound());
    }

    @Test
    void unblockVoter_Success() throws Exception {
        when(voterService.unblockVoter(1L)).thenReturn(voterResponse);

        mockMvc.perform(patch("/api/voters/1/unblock"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.blocked").value(false));
    }

    @Test
    void unblockVoter_NotFound() throws Exception {
        when(voterService.unblockVoter(999L))
                .thenThrow(new ResourceNotFoundException("Voter with ID 999 not found"));

        mockMvc.perform(patch("/api/voters/999/unblock"))
                .andExpect(status().isNotFound());
    }
}
