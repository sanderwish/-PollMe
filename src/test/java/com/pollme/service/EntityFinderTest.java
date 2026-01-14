package com.pollme.service;

import com.pollme.entity.Election;
import com.pollme.entity.ElectionOption;
import com.pollme.entity.Vote;
import com.pollme.entity.Voter;
import com.pollme.exception.ResourceNotFoundException;
import com.pollme.repository.ElectionOptionRepository;
import com.pollme.repository.ElectionRepository;
import com.pollme.repository.VoteRepository;
import com.pollme.repository.VoterRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EntityFinderTest {

    @Mock
    private VoterRepository voterRepository;

    @Mock
    private ElectionRepository electionRepository;

    @Mock
    private ElectionOptionRepository electionOptionRepository;

    @Mock
    private VoteRepository voteRepository;

    @InjectMocks
    private EntityFinder entityFinder;

    private Voter voter;
    private Election election;
    private ElectionOption electionOption;
    private Vote vote;

    @BeforeEach
    void setUp() {
        voter = new Voter();
        voter.setId(1L);

        election = new Election();
        election.setId(1L);

        electionOption = new ElectionOption();
        electionOption.setId(1L);

        vote = new Vote();
        vote.setId(1L);
    }

    @Test
    void findVoterById_Success() {
        when(voterRepository.findById(1L)).thenReturn(Optional.of(voter));

        Voter result = entityFinder.findVoterById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
    }

    @Test
    void findVoterById_NotFound_ThrowsException() {
        when(voterRepository.findById(999L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> entityFinder.findVoterById(999L));

        assertTrue(exception.getMessage().contains("999"));
    }

    @Test
    void findElectionById_Success() {
        when(electionRepository.findById(1L)).thenReturn(Optional.of(election));

        Election result = entityFinder.findElectionById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
    }

    @Test
    void findElectionById_NotFound_ThrowsException() {
        when(electionRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> entityFinder.findElectionById(999L));
    }

    @Test
    void findElectionOptionById_Success() {
        when(electionOptionRepository.findById(1L)).thenReturn(Optional.of(electionOption));

        ElectionOption result = entityFinder.findElectionOptionById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
    }

    @Test
    void findElectionOptionById_NotFound_ThrowsException() {
        when(electionOptionRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> entityFinder.findElectionOptionById(999L));
    }

    @Test
    void findVoteById_Success() {
        when(voteRepository.findById(1L)).thenReturn(Optional.of(vote));

        Vote result = entityFinder.findVoteById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
    }

    @Test
    void findVoteById_NotFound_ThrowsException() {
        when(voteRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> entityFinder.findVoteById(999L));
    }

    @Test
    void findVoteByVoterAndElection_Success() {
        when(voteRepository.findByVoterIdAndElectionId(1L, 1L)).thenReturn(Optional.of(vote));

        Vote result = entityFinder.findVoteByVoterAndElection(1L, 1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
    }

    @Test
    void findVoteByVoterAndElection_NotFound_ThrowsException() {
        when(voteRepository.findByVoterIdAndElectionId(1L, 1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> entityFinder.findVoteByVoterAndElection(1L, 1L));
    }
}
