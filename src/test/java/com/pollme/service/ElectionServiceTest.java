package com.pollme.service;

import com.pollme.dto.request.CreateElectionOptionRequest;
import com.pollme.dto.request.CreateElectionRequest;
import com.pollme.dto.response.ElectionOptionResponse;
import com.pollme.dto.response.ElectionResponse;
import com.pollme.dto.response.ElectionResultResponse;
import com.pollme.entity.Election;
import com.pollme.entity.ElectionOption;
import com.pollme.exception.DuplicateResourceException;
import com.pollme.exception.VotingException;
import com.pollme.mapper.ElectionMapper;
import com.pollme.mapper.ElectionOptionMapper;
import com.pollme.repository.ElectionOptionRepository;
import com.pollme.repository.ElectionRepository;
import com.pollme.repository.VoteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ElectionServiceTest {

    @Mock
    private ElectionRepository electionRepository;

    @Mock
    private ElectionOptionRepository electionOptionRepository;

    @Mock
    private VoteRepository voteRepository;

    @Mock
    private ElectionMapper electionMapper;

    @Mock
    private ElectionOptionMapper electionOptionMapper;

    @Mock
    private EntityFinder entityFinder;

    @InjectMocks
    private ElectionService electionService;

    private Election election;
    private ElectionOption electionOption;
    private CreateElectionRequest createElectionRequest;
    private CreateElectionOptionRequest createElectionOptionRequest;
    private ElectionResponse electionResponse;
    private ElectionOptionResponse electionOptionResponse;

    @BeforeEach
    void setUp() {
        election = new Election();
        election.setId(1L);
        election.setName("Test Election");
        election.setDescription("Test Description");
        election.setStartDate(LocalDateTime.now().minusDays(1));
        election.setEndDate(LocalDateTime.now().plusDays(1));
        election.setActive(true);
        election.setOptions(new ArrayList<>());
        election.setCreatedAt(LocalDateTime.now());
        election.setUpdatedAt(LocalDateTime.now());

        electionOption = new ElectionOption();
        electionOption.setId(1L);
        electionOption.setElection(election);
        electionOption.setName("Option 1");
        electionOption.setDescription("Option Description");
        electionOption.setCreatedAt(LocalDateTime.now());

        createElectionRequest = new CreateElectionRequest(
                "Test Election",
                "Test Description",
                LocalDateTime.now().plusHours(1),
                LocalDateTime.now().plusDays(7)
        );

        createElectionOptionRequest = new CreateElectionOptionRequest("Option 1", "Option Description");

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
    void createElection_Success() {
        when(electionRepository.existsByName(createElectionRequest.getName())).thenReturn(false);
        when(electionMapper.toEntity(createElectionRequest)).thenReturn(election);
        when(electionRepository.save(any(Election.class))).thenReturn(election);
        when(electionMapper.toResponse(election)).thenReturn(electionResponse);

        ElectionResponse result = electionService.createElection(createElectionRequest);

        assertNotNull(result);
        assertEquals("Test Election", result.getName());
        verify(electionRepository).save(any(Election.class));
    }

    @Test
    void createElection_DuplicateName_ThrowsException() {
        when(electionRepository.existsByName(createElectionRequest.getName())).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> electionService.createElection(createElectionRequest));
        verify(electionRepository, never()).save(any(Election.class));
    }

    @Test
    void createElection_EndDateBeforeStartDate_ThrowsException() {
        CreateElectionRequest invalidRequest = new CreateElectionRequest(
                "Test Election",
                "Test Description",
                LocalDateTime.now().plusDays(7),
                LocalDateTime.now().plusHours(1)
        );

        when(electionRepository.existsByName(invalidRequest.getName())).thenReturn(false);

        assertThrows(VotingException.class, () -> electionService.createElection(invalidRequest));
        verify(electionRepository, never()).save(any(Election.class));
    }

    @Test
    void getElectionById_Success() {
        when(entityFinder.findElectionById(1L)).thenReturn(election);
        when(electionMapper.toResponse(election)).thenReturn(electionResponse);

        ElectionResponse result = electionService.getElectionById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
    }

    @Test
    void getAllElections_Success() {
        when(electionRepository.findAll()).thenReturn(List.of(election));
        when(electionMapper.toResponse(election)).thenReturn(electionResponse);

        List<ElectionResponse> result = electionService.getAllElections();

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void getActiveElections_Success() {
        when(electionRepository.findByActiveTrue()).thenReturn(List.of(election));
        when(electionMapper.toResponse(election)).thenReturn(electionResponse);

        List<ElectionResponse> result = electionService.getActiveElections();

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void addElectionOption_Success() {
        when(entityFinder.findElectionById(1L)).thenReturn(election);
        when(electionOptionRepository.existsByElectionIdAndName(1L, "Option 1")).thenReturn(false);
        when(electionOptionMapper.toEntity(createElectionOptionRequest, election)).thenReturn(electionOption);
        when(electionOptionRepository.save(any(ElectionOption.class))).thenReturn(electionOption);
        when(electionOptionMapper.toResponse(electionOption)).thenReturn(electionOptionResponse);

        ElectionOptionResponse result = electionService.addElectionOption(1L, createElectionOptionRequest);

        assertNotNull(result);
        assertEquals("Option 1", result.getName());
        verify(electionOptionRepository).save(any(ElectionOption.class));
    }

    @Test
    void addElectionOption_ElectionEnded_ThrowsException() {
        election.setEndDate(LocalDateTime.now().minusDays(1));
        when(entityFinder.findElectionById(1L)).thenReturn(election);

        assertThrows(VotingException.class, () -> electionService.addElectionOption(1L, createElectionOptionRequest));
        verify(electionOptionRepository, never()).save(any(ElectionOption.class));
    }

    @Test
    void addElectionOption_DuplicateName_ThrowsException() {
        when(entityFinder.findElectionById(1L)).thenReturn(election);
        when(electionOptionRepository.existsByElectionIdAndName(1L, "Option 1")).thenReturn(true);

        assertThrows(DuplicateResourceException.class,
                () -> electionService.addElectionOption(1L, createElectionOptionRequest));
        verify(electionOptionRepository, never()).save(any(ElectionOption.class));
    }

    @Test
    void getElectionOptions_Success() {
        election.getOptions().add(electionOption);
        when(entityFinder.findElectionById(1L)).thenReturn(election);
        when(electionOptionMapper.toResponse(electionOption)).thenReturn(electionOptionResponse);

        List<ElectionOptionResponse> result = electionService.getElectionOptions(1L);

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void getElectionResults_Success() {
        election.getOptions().add(electionOption);
        List<Object[]> voteCounts = Collections.singletonList(new Object[]{1L, 10L});

        when(entityFinder.findElectionById(1L)).thenReturn(election);
        when(voteRepository.countVotesByElectionGroupedByOption(1L)).thenReturn(voteCounts);
        when(electionOptionRepository.findByElectionId(1L)).thenReturn(List.of(electionOption));

        ElectionResultResponse result = electionService.getElectionResults(1L);

        assertNotNull(result);
        assertEquals(1L, result.getElectionId());
        assertEquals("Test Election", result.getElectionName());
        assertEquals(10L, result.getTotalVotes());
        assertEquals(1, result.getResults().size());
        assertEquals(100.0, result.getResults().get(0).getPercentage());
    }

    @Test
    void getElectionResults_NoVotes_Success() {
        election.getOptions().add(electionOption);

        when(entityFinder.findElectionById(1L)).thenReturn(election);
        when(voteRepository.countVotesByElectionGroupedByOption(1L)).thenReturn(Collections.emptyList());
        when(electionOptionRepository.findByElectionId(1L)).thenReturn(List.of(electionOption));

        ElectionResultResponse result = electionService.getElectionResults(1L);

        assertNotNull(result);
        assertEquals(0L, result.getTotalVotes());
        assertEquals(0.0, result.getResults().get(0).getPercentage());
    }
}
