package com.pollme.service;

import com.pollme.dto.request.CastVoteRequest;
import com.pollme.dto.response.VoteResponse;
import com.pollme.entity.Election;
import com.pollme.entity.ElectionOption;
import com.pollme.entity.Vote;
import com.pollme.entity.Voter;
import com.pollme.exception.VotingException;
import com.pollme.mapper.VoteMapper;
import com.pollme.repository.ElectionRepository;
import com.pollme.repository.VoteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VoteServiceTest {

    @Mock
    private VoteRepository voteRepository;

    @Mock
    private ElectionRepository electionRepository;

    @Mock
    private VoteMapper voteMapper;

    @Mock
    private EntityFinder entityFinder;

    @InjectMocks
    private VoteService voteService;

    private Voter voter;
    private Election election;
    private ElectionOption electionOption;
    private CastVoteRequest castVoteRequest;
    private Vote vote;
    private VoteResponse voteResponse;

    @BeforeEach
    void setUp() {
        voter = new Voter();
        voter.setId(1L);
        voter.setBlocked(false);

        election = new Election();
        election.setId(1L);
        election.setActive(true);
        election.setStartDate(LocalDateTime.now().minusDays(1));
        election.setEndDate(LocalDateTime.now().plusDays(1));

        electionOption = new ElectionOption();
        electionOption.setId(1L);
        electionOption.setElection(election);
        electionOption.setName("Option 1");

        castVoteRequest = new CastVoteRequest(1L, 1L, 1L);

        vote = new Vote();
        vote.setId(1L);
        vote.setVoter(voter);
        vote.setElection(election);
        vote.setElectionOption(electionOption);
        vote.setVotedAt(LocalDateTime.now());

        voteResponse = new VoteResponse(
                1L, 1L, 1L, 1L, "Option 1", LocalDateTime.now()
        );
    }

    @Test
    void castVote_Success() {
        when(entityFinder.findVoterById(1L)).thenReturn(voter);
        when(entityFinder.findElectionById(1L)).thenReturn(election);
        when(entityFinder.findElectionOptionById(1L)).thenReturn(electionOption);
        when(voteRepository.existsByVoterIdAndElectionId(1L, 1L)).thenReturn(false);
        when(voteRepository.save(any(Vote.class))).thenReturn(vote);
        when(voteMapper.toResponse(vote)).thenReturn(voteResponse);

        VoteResponse result = voteService.castVote(castVoteRequest);

        assertNotNull(result);
        verify(voteRepository).save(any(Vote.class));
    }

    @Test
    void castVote_VoterBlocked_ThrowsException() {
        voter.setBlocked(true);
        when(entityFinder.findVoterById(1L)).thenReturn(voter);

        assertThrows(VotingException.class, () -> voteService.castVote(castVoteRequest));
        verify(voteRepository, never()).save(any(Vote.class));
    }

    @Test
    void castVote_ElectionNotActive_ThrowsException() {
        election.setActive(false);
        when(entityFinder.findVoterById(1L)).thenReturn(voter);
        when(entityFinder.findElectionById(1L)).thenReturn(election);

        assertThrows(VotingException.class, () -> voteService.castVote(castVoteRequest));
        verify(voteRepository, never()).save(any(Vote.class));
    }

    @Test
    void castVote_ElectionNotStarted_ThrowsException() {
        election.setStartDate(LocalDateTime.now().plusDays(1));
        when(entityFinder.findVoterById(1L)).thenReturn(voter);
        when(entityFinder.findElectionById(1L)).thenReturn(election);

        assertThrows(VotingException.class, () -> voteService.castVote(castVoteRequest));
        verify(voteRepository, never()).save(any(Vote.class));
    }

    @Test
    void castVote_ElectionEnded_ThrowsException() {
        election.setEndDate(LocalDateTime.now().minusDays(1));
        when(entityFinder.findVoterById(1L)).thenReturn(voter);
        when(entityFinder.findElectionById(1L)).thenReturn(election);

        assertThrows(VotingException.class, () -> voteService.castVote(castVoteRequest));
        verify(voteRepository, never()).save(any(Vote.class));
    }

    @Test
    void castVote_AlreadyVoted_ThrowsException() {
        when(entityFinder.findVoterById(1L)).thenReturn(voter);
        when(entityFinder.findElectionById(1L)).thenReturn(election);
        when(voteRepository.existsByVoterIdAndElectionId(1L, 1L)).thenReturn(true);

        assertThrows(VotingException.class, () -> voteService.castVote(castVoteRequest));
        verify(voteRepository, never()).save(any(Vote.class));
    }

    @Test
    void castVote_OptionNotInElection_ThrowsException() {
        Election differentElection = new Election();
        differentElection.setId(2L);
        electionOption.setElection(differentElection);

        when(entityFinder.findVoterById(1L)).thenReturn(voter);
        when(entityFinder.findElectionById(1L)).thenReturn(election);
        when(voteRepository.existsByVoterIdAndElectionId(1L, 1L)).thenReturn(false);
        when(entityFinder.findElectionOptionById(1L)).thenReturn(electionOption);

        assertThrows(VotingException.class, () -> voteService.castVote(castVoteRequest));
        verify(voteRepository, never()).save(any(Vote.class));
    }
}
