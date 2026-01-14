package com.pollme.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pollme.dto.request.CreateVoterRequest;
import com.pollme.entity.Voter;
import com.pollme.repository.VoterRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class VoterIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private VoterRepository voterRepository;

    @BeforeEach
    void setUp() {
        voterRepository.deleteAll();
    }

    @Test
    void createVoter_Success() throws Exception {
        CreateVoterRequest request = new CreateVoterRequest("12345678901", "Jan", "Kowalski");

        mockMvc.perform(post("/api/voters")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.pesel").value("12345678901"))
                .andExpect(jsonPath("$.firstName").value("Jan"))
                .andExpect(jsonPath("$.lastName").value("Kowalski"))
                .andExpect(jsonPath("$.blocked").value(false));
    }

    @Test
    void createVoter_DuplicatePesel_ReturnsConflict() throws Exception {
        Voter existingVoter = new Voter();
        existingVoter.setPesel("12345678901");
        existingVoter.setFirstName("Jan");
        existingVoter.setLastName("Kowalski");
        existingVoter.setBlocked(false);
        voterRepository.save(existingVoter);

        CreateVoterRequest request = new CreateVoterRequest("12345678901", "Anna", "Nowak");

        mockMvc.perform(post("/api/voters")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());
    }

    @Test
    void createVoter_InvalidPesel_ReturnsBadRequest() throws Exception {
        CreateVoterRequest request = new CreateVoterRequest("123", "Jan", "Kowalski");

        mockMvc.perform(post("/api/voters")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getVoterById_Success() throws Exception {
        Voter voter = new Voter();
        voter.setPesel("12345678901");
        voter.setFirstName("Jan");
        voter.setLastName("Kowalski");
        voter.setBlocked(false);
        Voter savedVoter = voterRepository.save(voter);

        mockMvc.perform(get("/api/voters/" + savedVoter.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(savedVoter.getId()))
                .andExpect(jsonPath("$.pesel").value("12345678901"));
    }

    @Test
    void getVoterById_NotFound() throws Exception {
        mockMvc.perform(get("/api/voters/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getAllVoters_Success() throws Exception {
        Voter voter1 = new Voter();
        voter1.setPesel("12345678901");
        voter1.setFirstName("Jan");
        voter1.setLastName("Kowalski");
        voter1.setBlocked(false);
        voterRepository.save(voter1);

        Voter voter2 = new Voter();
        voter2.setPesel("98765432109");
        voter2.setFirstName("Anna");
        voter2.setLastName("Nowak");
        voter2.setBlocked(false);
        voterRepository.save(voter2);

        mockMvc.perform(get("/api/voters"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void blockVoter_Success() throws Exception {
        Voter voter = new Voter();
        voter.setPesel("12345678901");
        voter.setFirstName("Jan");
        voter.setLastName("Kowalski");
        voter.setBlocked(false);
        Voter savedVoter = voterRepository.save(voter);

        mockMvc.perform(put("/api/voters/" + savedVoter.getId() + "/block"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.blocked").value(true));
    }

    @Test
    void unblockVoter_Success() throws Exception {
        Voter voter = new Voter();
        voter.setPesel("12345678901");
        voter.setFirstName("Jan");
        voter.setLastName("Kowalski");
        voter.setBlocked(true);
        Voter savedVoter = voterRepository.save(voter);

        mockMvc.perform(put("/api/voters/" + savedVoter.getId() + "/unblock"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.blocked").value(false));
    }
}
