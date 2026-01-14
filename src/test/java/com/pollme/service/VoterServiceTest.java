package com.pollme.service;

import com.pollme.dto.request.CreateVoterRequest;
import com.pollme.dto.response.VoterResponse;
import com.pollme.entity.Voter;
import com.pollme.exception.DuplicateResourceException;
import com.pollme.exception.ResourceNotFoundException;
import com.pollme.mapper.VoterMapper;
import com.pollme.repository.VoterRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VoterServiceTest {

    @Mock
    private VoterRepository voterRepository;

    @Mock
    private VoterMapper voterMapper;

    @Mock
    private EntityFinder entityFinder;

    @InjectMocks
    private VoterService voterService;

    private Voter voter;
    private CreateVoterRequest createRequest;
    private VoterResponse voterResponse;

    @BeforeEach
    void setUp() {
        voter = new Voter();
        voter.setId(1L);
        voter.setPesel("12345678901");
        voter.setFirstName("Jan");
        voter.setLastName("Kowalski");
        voter.setBlocked(false);
        voter.setCreatedAt(LocalDateTime.now());
        voter.setUpdatedAt(LocalDateTime.now());

        createRequest = new CreateVoterRequest("12345678901", "Jan", "Kowalski");

        voterResponse = new VoterResponse(
                1L, "12345678901", "Jan", "Kowalski",
                false, LocalDateTime.now(), LocalDateTime.now()
        );
    }

    @Test
    void createVoter_Success() {
        when(voterRepository.existsByPesel(createRequest.getPesel())).thenReturn(false);
        when(voterMapper.toEntity(createRequest)).thenReturn(voter);
        when(voterRepository.save(any(Voter.class))).thenReturn(voter);
        when(voterMapper.toResponse(voter)).thenReturn(voterResponse);

        VoterResponse result = voterService.createVoter(createRequest);

        assertNotNull(result);
        assertEquals("12345678901", result.getPesel());
        verify(voterRepository).save(any(Voter.class));
    }

    @Test
    void createVoter_DuplicatePesel_ThrowsException() {
        when(voterRepository.existsByPesel(createRequest.getPesel())).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> voterService.createVoter(createRequest));
        verify(voterRepository, never()).save(any(Voter.class));
    }

    @Test
    void getVoterById_Success() {
        when(entityFinder.findVoterById(1L)).thenReturn(voter);
        when(voterMapper.toResponse(voter)).thenReturn(voterResponse);

        VoterResponse result = voterService.getVoterById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
    }

    @Test
    void getVoterById_NotFound_ThrowsException() {
        when(entityFinder.findVoterById(1L)).thenThrow(new ResourceNotFoundException("Voter with ID 1 not found"));

        assertThrows(ResourceNotFoundException.class, () -> voterService.getVoterById(1L));
    }

    @Test
    void blockVoter_Success() {
        when(entityFinder.findVoterById(1L)).thenReturn(voter);
        when(voterRepository.save(any(Voter.class))).thenReturn(voter);
        when(voterMapper.toResponse(voter)).thenReturn(voterResponse);

        VoterResponse result = voterService.blockVoter(1L);

        assertNotNull(result);
        verify(voterRepository).save(voter);
    }

    @Test
    void unblockVoter_Success() {
        voter.setBlocked(true);
        when(entityFinder.findVoterById(1L)).thenReturn(voter);
        when(voterRepository.save(any(Voter.class))).thenReturn(voter);
        when(voterMapper.toResponse(voter)).thenReturn(voterResponse);

        VoterResponse result = voterService.unblockVoter(1L);

        assertNotNull(result);
        verify(voterRepository).save(voter);
    }
}
